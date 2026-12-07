#!/usr/bin/env python3
"""attack/controller.py — 控制面：状态机 / WAL / 预算 / 审计 / 健康闸门。

一次 run 的路径：
  INIT → PLAN → STAGE_RUNNING → STAGE_EVAL → (下一级 | DONE | ABORTED)

停止有四条路，都在秒级生效：
  1) 预算越线（lib/budget.py 判定 + agent 兜底裁剪）
  2) 健康闸门（错误率越线 / 并发翻倍但聚合 RPS 掉头）
  3) killswitch（本地哨兵文件 / 远端哨兵 / SSH EOF）
  4) 操作者 Ctrl-C（走同一收尾路径，stop_reason=interrupted）

退出码：0 成功 / 4 收尾有残留 / 21 schema 错 / 22 窗口外 / 23 协议版本不符 /
        24 agent 起不来 / 25 续跑目标已完成或不存在 / 20 目标未授权
"""
import argparse
import json
import os
import time

import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from lib import aggregate, audit, budget as budget_mod, plan as plan_mod, safety  # noqa: E402
from lib import transport, wal as wal_mod  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
AGENT_PATH = os.path.join(HERE, "agent.py")
PROTOCOL_VERSION = 1
DEFAULT_INIT = os.path.join(HERE, "conf", "init.json")
LOCAL_SENTINEL = ("/var/run/snowy-attack.stop" if os.name == "posix"
                  else os.path.join(os.environ.get("TEMP", "."), "snowy-attack.stop"))


def _out(msg):
    print(msg, flush=True)


def _err(msg):
    sys.stderr.write(msg + "\n")
    sys.stderr.flush()


# --------------------------------------------------------------------------- #
# agent 拉起与握手
# --------------------------------------------------------------------------- #
def agent_argv(plan, spec, sentinel):
    allow = ["%s:%d" % (plan["target"]["host"], plan["target"]["port"])]
    argv = ["--stdio", "--i-own-target", "--sentinel", sentinel]
    workers = int((plan.get("runtime") or {}).get("workers") or 1)
    if workers > 1:
        # 多进程分片：必须显式下发给 agent，否则 init.json 里的配置等于没写
        argv += ["--workers", str(workers)]
    for a in allow:
        argv += ["--allow", a]
    return argv


def launch(spec, plan, sentinel, python=None):
    argv = [python or spec.get("python") or sys.executable, AGENT_PATH]
    argv += agent_argv(plan, spec, sentinel)
    ch = transport.open_channel(spec, argv, cwd=HERE)
    hello = ch.read_line(timeout=10.0)
    if not hello or hello.get("type") != "hello":
        ch.close()
        raise RuntimeError("agent %s 未回 hello: %r" % (spec.get("id"), hello))
    if int(hello.get("v") or 0) != PROTOCOL_VERSION:
        ch.close()
        raise RuntimeError("协议版本不符: agent=%s controller=%s"
                           % (hello.get("v"), PROTOCOL_VERSION))
    return ch, hello


# --------------------------------------------------------------------------- #
# 单个 stage
# --------------------------------------------------------------------------- #
def run_stage(plan, channels, stage, budget, sentinel_set, stage_dir, attempt=1,
              poll=0.5):
    """下发一个 stage 并收样本，返回阶段汇总（兼容 v1 summary 键）。"""
    import uuid
    stage_id = stage["index"]
    parts = plan_mod.split_for_agents(plan, stage)
    share = budget.share_for_agent(len(channels))
    timeline = aggregate.Timeline()
    started = time.time()
    duration = float(stage["duration"])
    deadline = started + duration + 15  # 留收尾余量
    done = {}
    stop_reason = None
    dropped = 0

    for (aid, ch), part in zip(channels, parts):
        try:
            ch.write_line({
                "v": PROTOCOL_VERSION, "type": "lease", "stage_id": stage_id,
                "target": plan["target"], "conns": part["conns"], "rps": part["rps"],
                "duration": duration, "mode": part["mode"], "paths": plan["paths"],
                "opts": dict(plan["runtime"], **{"paths": plan["paths"]}),
                "budget_share": share, "ack": safety.ACK_TOKEN,
                "sentinel": sentinel_set["agent"],
                "lease_id": uuid.uuid4().hex[:12],
            })
        except Exception as exc:  # noqa: BLE001 - agent 掉线要立即中止
            raise RuntimeError("agent %s 通道已断，无法下发 lease: %s" % (aid, exc))

    # 握手 ack
    for aid, ch in channels:
        msg = ch.read_line(timeout=10.0)
        if not msg or msg.get("type") != "ack" or not msg.get("accepted"):
            raise RuntimeError("agent %s 拒绝 lease: %r" % (aid, msg))

    last_budget = 0.0
    while True:
        now = time.time()
        alive = [aid for aid, ch in channels if aid not in done]
        if not alive:
            break
        if now > deadline:
            stop_reason = stop_reason or "timeout"
            break
        if sentinel_set["local"] and os.path.exists(sentinel_set["local"]):
            stop_reason = "killswitch:file"
            break

        progressed = False
        for aid, ch in channels:
            if aid in done:
                continue
            msg = ch.read_line(timeout=poll / max(1, len(channels)))
            if msg is None:
                progressed = True
                continue
            progressed = True
            mtype = msg.get("type")
            if mtype == "sample":
                timeline.add(aid, msg.get("t") or now, msg.get("ok"), msg.get("err"),
                             msg.get("bytes"), msg.get("conns_open"), msg.get("shed"),
                             server_err=msg.get("server_err"), blocked=msg.get("blocked"),
                             client_err=msg.get("client_err"),
                             challenge=msg.get("challenge"),
                             p95=msg.get("p95_ms"), status=msg.get("status"),
                             lat=msg.get("lat"), out_bytes=msg.get("out_bytes"))
            elif mtype == "stage_done":
                done[aid] = msg
            elif mtype == "bye":
                done[aid] = {"ok": 0, "err": 0, "bytes": 0, "elapsed": 0,
                             "reason": "agent_bye"}
            elif mtype == "ack":
                pass

        # 预算（1 秒一次）：
        #   本次 run 的累计 = 之前已完成级的合计 + 本阶段到目前为止的采样合计
        if now - last_budget >= 1.0:
            last_budget = now
            tot = timeline.totals()
            prev = sentinel_set.get("cum", {"requests": 0, "bytes": 0})
            budget.set_absolute(requests=prev.get("requests", 0) + tot.get("requests", 0),
                                bytes_=prev.get("out_bytes", 0) + tot.get("out_bytes", 0),
                                seconds=now - sentinel_set["run_started"])
            reason = budget.check()
            if reason:
                stop_reason = reason
                break

        if not progressed:
            time.sleep(0.05)

    # 让所有 agent 收尾
    for aid, ch in channels:
        try:
            ch.write_line({"v": PROTOCOL_VERSION, "type": "stop",
                           "reason": stop_reason or "done"})
        except Exception:  # noqa: BLE001 - agent 已退出属正常
            pass
    # 收尾样本 + stage_done
    tail_deadline = time.time() + 5
    while time.time() < tail_deadline and len(done) < len(channels):
        for aid, ch in channels:
            if aid in done:
                continue
            msg = ch.read_line(timeout=0.2)
            if not msg:
                continue
            if msg.get("type") == "sample":
                timeline.add(aid, msg.get("t") or time.time(), msg.get("ok"), msg.get("err"),
                             msg.get("bytes"), msg.get("conns_open"), msg.get("shed"),
                             server_err=msg.get("server_err"), blocked=msg.get("blocked"),
                             client_err=msg.get("client_err"),
                             challenge=msg.get("challenge"),
                             p95=msg.get("p95_ms"), status=msg.get("status"),
                             lat=msg.get("lat"), out_bytes=msg.get("out_bytes"))
            elif msg.get("type") in ("stage_done", "bye"):
                done[aid] = msg

    elapsed = max(0.001, time.time() - started)
    tot = timeline.totals()

    # agent 的 stage_done 是精确累计值；阶段短于一秒时采样可能一条都没有，
    # 这时以 stage_done 为准，否则会出现「打了 300 条但 summary 记 0」的假账。
    done_rows = [i for i in done.values() if (i or {}).get("type") == "stage_done"]
    if done_rows:
        tot = {
            "ok": sum(int(i.get("ok") or 0) for i in done_rows),
            "err": sum(int(i.get("err") or 0) for i in done_rows),
            "bytes": sum(int(i.get("bytes") or 0) for i in done_rows),
            "shed": sum(int(i.get("shed") or 0) for i in done_rows),
            "server_err": sum(int(i.get("server_err") or 0) for i in done_rows),
            "blocked": sum(int(i.get("blocked") or 0) for i in done_rows),
            "client_err": sum(int(i.get("client_err") or 0) for i in done_rows),
            "challenge": sum(int(i.get("challenge") or 0) for i in done_rows),
            "out_bytes": sum(int(i.get("out_bytes") or 0) for i in done_rows),
        }
        tot["requests"] = (tot["ok"] + tot["err"] + tot["server_err"] + tot["blocked"]
                           + tot["client_err"] + tot["challenge"])
        if not timeline.buckets:
            timeline.add(",".join(sorted(done)), started + elapsed / 2.0,
                         ok=tot["ok"], err=tot["err"], nbytes=tot["bytes"],
                         shed=tot["shed"])

    # agent 自己先触发预算/资源看护时，把它当成这一级的停止原因（否则会漏账）
    if stop_reason is None:
        for _aid, info in done.items():
            reason = (info or {}).get("reason")
            if reason in ("budget", "fd", "rss"):
                stop_reason = reason
                break
    timeline.append_jsonl(os.path.join(stage_dir, "samples.jsonl"), stage_id, attempt)

    summary = {
        "stage": stage_id,
        "attempt": attempt,
        "plan": {"conns": stage["conns"], "rps": stage["rps"],
                 "duration": stage["duration"], "modes": [m for m in
                                                          [p["mode"] for p in parts]],
                 "per_agent": [{"agent": p["agent"]["id"], "conns": p["conns"],
                                "rps": p["rps"]} for p in parts]},
        "elapsed_s": round(elapsed, 2),
        "ok_total": tot["ok"],
        "err_total": tot["err"],
        "bytes_total": tot["bytes"],
        "out_bytes_total": tot.get("out_bytes", 0),
        "avg_rps": round(timeline.avg_rps(elapsed), 1),
        "peak_rps": timeline.peak_rps(),
        "peak_conns": timeline.peak_conns(),
        "err_rate_pct": round(100.0 * tot["err"] / max(1, tot["ok"] + tot["err"]), 2),
        "requests_total": tot.get("requests", 0),
        "challenge_total": tot.get("challenge", 0),
        "challenge_rate_pct": round(100.0 * tot.get("challenge", 0)
                                    / max(1, tot.get("requests", 1)), 2),
        "origin_reach_pct": round(100.0 * (tot.get("ok", 0) + tot.get("server_err", 0)
                                           + tot.get("client_err", 0))
                                  / max(1, tot.get("requests", 1)), 2),
        "server_err_total": tot.get("server_err", 0),
        "blocked_total": tot.get("blocked", 0),
        "client_err_total": tot.get("client_err", 0),
        "server_err_rate_pct": round(100.0 * tot.get("server_err", 0)
                                     / max(1, tot.get("requests", 1)), 2),
        "blocked_rate_pct": round(100.0 * tot.get("blocked", 0)
                                  / max(1, tot.get("requests", 1)), 2),
        "status_counts": timeline.status_counts(),
        "p95_ms": timeline.percentile(70),
        "shed_total": tot["shed"],
        "restarts": 0,
        "dropped_samples": dropped,
        "workers": len(channels),          # agent 台数
        "shards": sum(int((i or {}).get("shards") or 0) for i in done.values()),
        "agents_done": {k: v.get("reason") for k, v in done.items()},
        "interrupted": bool(stop_reason),
        "stop_reason": stop_reason,
    }
    with open(os.path.join(stage_dir, "summary.json"), "w", encoding="utf-8") as fh:
        json.dump(summary, fh, ensure_ascii=False, indent=2)
    return summary

# --------------------------------------------------------------------------- #
# 健康闸门（语义与 v1 一致，但聚合 RPS 用「有样本的秒」算，缺失秒不补 0）
# --------------------------------------------------------------------------- #
def _verdict(requests, ok, server_err, blocked, challenge, p95_ms=0, slow_ms=1000):
    """这次 run 到底有没有价值：打到了源站，还是停在边缘。"""
    if not requests:
        return "no_traffic"
    if (blocked + challenge) / float(requests) >= 0.8:
        return "blocked_at_edge"      # 全是 403/429/挑战页：流量没进源站
    if server_err / float(requests) >= 0.05:
        return "target_degraded"      # 源站自己在报 5xx：有影响
    if ok / float(requests) >= 0.8:
        if slow_ms and p95_ms >= slow_ms:
            return "reached_origin_slow"   # 打到了，但打得它很慢
        return "reached_origin"       # 正常响应为主：确实打到了业务
    return "mixed"


def _merge_status(results):
    out = {}
    for row in results:
        for code, count in (row.get("status_counts") or {}).items():
            out[code] = out.get(code, 0) + int(count)
    return out


def evaluate_health(cur, prev, hp):
    """三道闸门：传输层错误、目标 5xx、被 WAF/限流挡（403/429）。"""
    if cur.get("server_err_rate_pct", 0.0) > hp.get("abort_server_err_rate_pct", 5.0):
        return False, ("server_err %.2f%% > %.2f%%（目标已在 5xx，继续加压只会扩大故障）"
                       % (cur["server_err_rate_pct"], hp.get("abort_server_err_rate_pct", 5.0)))
    p95_limit = hp.get("abort_p95_ms", 0) or 0
    if p95_limit and cur.get("p95_ms", 0) > p95_limit:
        return False, ("p95 %sms > %sms（响应已经慢到业务不可用，继续加压没有意义）"
                       % (cur["p95_ms"], p95_limit))
    if cur.get("challenge_rate_pct", 0.0) > hp.get("abort_challenge_rate_pct", 50.0):
        return False, ("challenge %.2f%% > %.2f%%（命中 WAF 挑战页：流量停在边缘，没有打到源站）"
                       % (cur["challenge_rate_pct"], hp.get("abort_challenge_rate_pct", 50.0)))
    if cur.get("blocked_rate_pct", 0.0) > hp.get("abort_block_rate_pct", 60.0):
        return False, ("blocked %.2f%% > %.2f%%（403/429 为主：流量被 WAF/限流挡住，打了也没用）"
                       % (cur["blocked_rate_pct"], hp.get("abort_block_rate_pct", 60.0)))
    if cur["err_rate_pct"] > hp["abort_error_rate_pct"]:
        return False, "error_rate %.2f%% > %.2f%%" % (cur["err_rate_pct"],
                                                      hp["abort_error_rate_pct"])
    if cur["elapsed_s"] < hp["min_stage_seconds"]:
        return True, "stage 太短，跳过掉速判定"
    if prev and prev["plan"]["conns"] < cur["plan"]["conns"]:
        if cur["avg_rps"] < prev["avg_rps"] * (1.0 - hp["degrade_tolerance"]):
            return False, ("saturated: conns %d->%d 但聚合 rps %.0f->%.0f（跌 %.0f%%，阈值 %.0f%%）"
                           % (prev["plan"]["conns"], cur["plan"]["conns"],
                              prev["avg_rps"], cur["avg_rps"],
                              100.0 * (1 - cur["avg_rps"] / max(1.0, prev["avg_rps"])),
                              hp["degrade_tolerance"] * 100))
    return True, "ok"


# --------------------------------------------------------------------------- #
# main
# --------------------------------------------------------------------------- #
def parse_args(argv=None):
    ap = argparse.ArgumentParser(description="attack controller：控制面")
    ap.add_argument("--init", default=DEFAULT_INIT)
    ap.add_argument("--profile", default=None)
    ap.add_argument("--target", default=None)
    ap.add_argument("--mode", default=None)
    ap.add_argument("--method", default=None)
    ap.add_argument("--conns", type=int, default=None)
    ap.add_argument("--rps", type=float, default=None)
    ap.add_argument("--duration", type=float, default=None)
    ap.add_argument("--paths", nargs="*", default=None)
    ap.add_argument("--out", default=None)
    ap.add_argument("--resume", default=None, help="续跑某个 run_id")
    ap.add_argument("--allow", action="append", default=None)
    ap.add_argument("--i-own-target", dest="ack", action="store_true")
    ap.add_argument("--force-window", action="store_true")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--no-cooldown", action="store_true")
    ap.add_argument("--workers", type=int, default=None)
    ap.add_argument("--pipeline", type=int, default=None)
    ap.add_argument("--spoof-xff", action="store_true")
    ap.add_argument("--read-mode", choices=("none", "header", "body"), default=None)
    ap.add_argument("--tls-profile", default=None,
                    help="TLS 指纹档位: python/chrome/firefox/safari")
    ap.add_argument("--h2-streams", type=int, default=None, help="http2 每连接并发流数")
    ap.add_argument("--connect-timeout", type=float, default=None)
    ap.add_argument("--read-timeout", type=float, default=None)
    ap.add_argument("--error-backoff", type=float, default=None)
    ap.add_argument("--conns-div", type=int, default=1, help="已退役，收到只 WARN")
    ap.add_argument("--procs", type=int, default=None, help="v1 兼容：等价 --workers")
    ap.add_argument("--body-size", type=int, default=None)
    ap.add_argument("--payload-size", type=int, default=None)
    ap.add_argument("--range-count", type=int, default=None)
    ap.add_argument("--gzip-bomb", action="store_true")
    return ap.parse_args(argv)


def main(argv=None):
    from lib import mocknet
    mocknet.maybe_install_from_env()   # ATTACK_MOCK=1 时全程零出网（测试用）

    args = parse_args(argv)
    from lib import config as cfg_mod
    from lib import schema as schema_mod

    if args.conns_div and args.conns_div != 1:
        _err("WARN: --conns-div 已退役（controller 按 agent 数自动均分），本次忽略")

    cfg = cfg_mod.load(args.init)
    overrides = {
        "target": args.target, "mode": args.mode, "method": args.method,
        "conns": args.conns, "rps": args.rps, "duration": args.duration,
        "paths": args.paths, "out": args.out, "profile": args.profile,
        "workers": args.workers if args.workers is not None else args.procs,
        "tls_profile": args.tls_profile, "h2_streams": args.h2_streams,
        "pipeline": args.pipeline,
        "spoof_xff": args.spoof_xff or None, "read_mode": args.read_mode,
        "connect_timeout": args.connect_timeout, "read_timeout": args.read_timeout,
        "error_backoff": args.error_backoff,
    }
    try:
        plan = plan_mod.build_plan(cfg, args.profile, overrides)
    except schema_mod.SchemaError as exc:
        for f in exc.fields:
            _err("REFUSE(schema): %s" % f)
        return 21
    except SystemExit as exc:
        _err(str(exc))
        return 21

    for key in ("body_size", "payload_size", "range_count"):
        if getattr(args, key, None):
            plan["runtime"][key] = getattr(args, key)
    if args.gzip_bomb:
        plan["runtime"]["gzip_bomb"] = True

    # 时间窗
    if not plan_mod.within_window(plan.get("window")):
        if not (args.force_window and args.ack):
            _err("REFUSE: 当前不在允许的时间窗 %s（需要 --force-window 且 --i-own-target 才可越过）"
                 % plan.get("window"))
            return 22

    # 目标闸门
    policy = safety.Policy(cfg.get("allow_targets"), plan["limits"])
    for extra in (args.allow or []):
        policy.allow.add(str(extra).strip().lower())
    ack = safety.ACK_TOKEN if args.ack else ""
    try:
        policy.check_target(plan["target"]["host"], plan["target"]["port"], ack)
    except SystemExit as exc:
        _err(str(exc))
        return 20

    # 产物目录：显式 --out 就当 run 目录本身（v1 习惯），否则 out/<run_id>
    if args.out:
        run_dir = args.out
    else:
        run_dir = os.path.join(HERE, "out", args.resume or plan["run_id"])
    if args.resume:
        plan["run_id"] = args.resume
    sentinel = {"local": os.path.join(run_dir, "STOP"), "agent": LOCAL_SENTINEL,
                "cum": {"ok": 0, "err": 0, "bytes": 0}, "run_started": time.time()}

    if args.dry_run:
        _out("[plan] " + json.dumps({
            "run_id": plan["run_id"], "target": plan["target"], "paths": plan["paths"],
            "agents": [a["id"] for a in plan["agents"]],
            "stages": plan["stages"], "budget": plan["budget"],
            "window": plan["window"], "plan_hash": plan["plan_hash"],
            "warnings": plan.get("schema_warnings"),
        }, ensure_ascii=False))
        _out("[dry-run] %d 级：%s" % (len(plan["stages"]), " → ".join(
            "%d连接/%sRPS/%ss" % (s["conns"], int(s["rps"]) or "不限", int(s["duration"]))
            for s in plan["stages"])))
        return 0

    os.makedirs(run_dir, exist_ok=True)
    w = wal_mod.Wal(run_dir)
    b = budget_mod.Budget(plan["budget"])
    aud = audit.Audit(os.path.join(run_dir, "audit.jsonl"), plan["run_id"])
    start_index = 0

    if args.resume:
        try:
            state = w.load()
        except IOError:
            _err("REFUSE: 找不到可续跑的 WAL: %s" % run_dir)
            return 25
        if state.get("phase") in ("DONE", "ABORTED"):
            _err("REFUSE: run %s 已结束（phase=%s），续跑没有意义" % (args.resume, state["phase"]))
            return 25
        start_index = len(state.get("stages") or [])
        b.commit_resume(state.get("budget_spent"))
        w.event("resume", from_stage=start_index + 1,
                plan_hash=plan["plan_hash"], state_phase=state.get("phase"))
        _out("[resume] %s 从第 %d 级继续（已完成 %d 级）"
             % (args.resume, start_index + 1, start_index))
    else:
        w.init(plan)
        aud.run_start(plan)

    # 拉起 agent
    channels = []
    try:
        for spec in plan["agents"]:
            ch, hello = launch(spec, plan, LOCAL_SENTINEL)
            channels.append((spec["id"], ch))
            _out("[agent] %s 就绪 v=%s cpu=%s has_proc=%s"
                 % (spec["id"], hello.get("v"), hello.get("cpu"),
                    hello.get("has_proc")))
    except Exception as exc:  # noqa: BLE001 - agent 起不来就别打了
        _err("REFUSE: agent 启动失败 -> %s: %s" % (type(exc).__name__, exc))
        for _aid, ch in channels:
            ch.close()
        return 24

    results, stop_reason, prev = [], None, None
    hp = plan["health"]
    audit_path = os.path.join(run_dir, "audit.jsonl")
    try:
        for stage in plan["stages"][start_index:]:
            w.set_phase("STAGE_RUNNING", stage_index=stage["index"])
            attempt = w.bump_attempt(stage["index"]) if args.resume else 1
            stage_dir = os.path.join(run_dir, "stage-%02d-conns%d"
                                     % (stage["index"], stage["conns"]))
            _out("\n=== stage %d/%d conns=%d rps=%s duration=%ss mode=%s attempt=%d ==="
                 % (stage["index"], len(plan["stages"]), stage["conns"],
                    int(stage["rps"]) or "unlimited", int(stage["duration"]),
                    stage["mode"], attempt))
            summary = run_stage(plan, channels, stage, b, sentinel, stage_dir, attempt)
            results.append(summary)
            w.record_stage(summary)
            aud.stage_done(stage["index"], summary)
            sentinel["cum"]["ok"] = sentinel["cum"].get("ok", 0) + summary["ok_total"]
            sentinel["cum"]["err"] = sentinel["cum"].get("err", 0) + summary["err_total"]
            sentinel["cum"]["bytes"] = sentinel["cum"].get("bytes", 0) + summary["bytes_total"]
            sentinel["cum"]["out_bytes"] = sentinel["cum"].get("out_bytes", 0) + summary.get(
                "out_bytes_total", 0)
            sentinel["cum"]["requests"] = sentinel["cum"].get("requests", 0) + summary.get(
                "ok_total", 0) + summary.get("err_total", 0) + summary.get(
                "server_err_total", 0) + summary.get("blocked_total", 0) + summary.get(
                "client_err_total", 0)
            # 每级结束都把「基准 + 累计」写回预算，保证 summary/审计里的账是最终值
            b.set_absolute(requests=sentinel["cum"]["ok"] + sentinel["cum"]["err"],
                           bytes_=sentinel["cum"]["bytes"],
                           seconds=time.time() - sentinel["run_started"])
            w.event("stage_summary", stage=stage["index"], ok=summary["ok_total"],
                    err=summary["err_total"], bytes=summary["bytes_total"],
                    stop=summary.get("stop_reason"))
            _out("[stage %d] ok=%d err=%d(%.2f%%) avg_rps=%.0f peak_rps=%d shed=%d"
                 % (stage["index"], summary["ok_total"], summary["err_total"],
                    summary["err_rate_pct"], summary["avg_rps"], summary["peak_rps"],
                    summary.get("shed_total", 0)))

            if summary.get("stop_reason") in ("budget", "killswitch:file", "stop",
                                              "sentinel", "fd", "rss", "timeout"):
                stop_reason = summary["stop_reason"]
                if stop_reason in ("fd", "rss"):
                    stop_reason = "resource:%s" % stop_reason
                _err("[stop] %s" % stop_reason)
                break

            cont, reason = evaluate_health(summary, prev, hp)
            prev = summary
            if not cont:
                stop_reason = reason
                _err("[health] 停止后续阶段 → %s" % reason)
                break
            if reason != "ok":
                _out("[health] %s（继续）" % reason)
            if not args.no_cooldown and hp["cooldown_s"] > 0 and stage["index"] < len(plan["stages"]):
                _out("[cooldown] %.0fs" % hp["cooldown_s"])
                end = time.time() + hp["cooldown_s"]
                while time.time() < end:
                    time.sleep(0.2)
    except KeyboardInterrupt:
        stop_reason = "interrupted"
        _err("\n[stop] 操作者中断")
    finally:
        for _aid, ch in channels:
            try:
                ch.write_line({"v": PROTOCOL_VERSION, "type": "stop", "reason": "teardown"})
            except Exception:  # noqa: BLE001
                pass
            ch.close()
    residue = [aid for aid, ch in channels
               if getattr(ch, "proc", None) is not None and ch.proc.poll() is None]

    totals = {"ok": sum(r["ok_total"] for r in results),
              "err": sum(r["err_total"] for r in results),
              "bytes": sum(r["bytes_total"] for r in results)}
    summary = {
        "run_id": plan["run_id"],
        "plan": plan,
        "stages": results,
        "stages_run": len(results),
        "stages_planned": len(plan["stages"]),
        "ok_total": totals["ok"], "err_total": totals["err"], "bytes_total": totals["bytes"],
        "out_bytes_total": sum(r.get("out_bytes_total", 0) for r in results),
        "server_err_total": sum(r.get("server_err_total", 0) for r in results),
        "blocked_total": sum(r.get("blocked_total", 0) for r in results),
        "client_err_total": sum(r.get("client_err_total", 0) for r in results),
        "status_counts": _merge_status(results),
        "challenge_total": sum(r.get("challenge_total", 0) for r in results),
        "challenge_rate_pct": round(100.0 * sum(r.get("challenge_total", 0) for r in results)
                                    / max(1, sum(r.get("requests_total", 0) for r in results)), 2),
        "origin_reach_pct": round(100.0 * sum(
            (r.get("ok_total", 0) + r.get("server_err_total", 0) + r.get("client_err_total", 0))
            for r in results) / max(1, sum(r.get("requests_total", 0) for r in results)), 2),
        "effective_rps": round(sum(r.get("ok_total", 0) for r in results)
                               / max(1.0, sum(r.get("elapsed_s", 0) for r in results)), 1),
        "p95_ms": max([r.get("p95_ms", 0) for r in results] or [0]),
        "err_rate_pct": round(100.0 * totals["err"] / max(1, totals["ok"] + totals["err"]), 2),
        "peak_rps": max([r["peak_rps"] for r in results] or [0]),
        "peak_conns": max([r["peak_conns"] for r in results] or [0]),
        "max_clean_rps": max([r["avg_rps"] for r in results
                              if r["err_rate_pct"] <= hp["abort_error_rate_pct"]] or [0]),
        "stopped_reason": stop_reason,
        "budget": b.snapshot(),
        "agents": [a["id"] for a in plan["agents"]],
        "shards": sum(r.get("shards", 0) for r in results),
        "audit_path": audit_path,
        "teardown_residue": bool(residue),
        "dropped_samples": sum(r.get("dropped_samples", 0) for r in results),
        "degraded": False,
    }
    summary["verdict"] = _verdict(
        sum(r.get("requests_total", 0) for r in results),
        summary.get("ok_total", 0), summary.get("server_err_total", 0),
        summary.get("blocked_total", 0), summary.get("challenge_total", 0),
        summary.get("p95_ms", 0), hp.get("slow_p95_ms", 1000))

    with open(os.path.join(run_dir, "summary.json"), "w", encoding="utf-8") as fh:
        json.dump(summary, fh, ensure_ascii=False, indent=2)
    w.state["budget_spent"] = b.spent
    w.finish(stop_reason or "done", summary=summary)
    aud.run_end(stop_reason or "done", totals,
                extra={"stages_run": len(results), "budget": b.spent,
                       "residue": bool(residue)})

    _out("\n[summary] stages=%d/%d ok=%d err=%d(%.2f%%) peak_rps=%d verdict=%s "
         "origin_reach=%.1f%% challenge=%.1f%% budget=%s%s"
         % (len(results), len(plan["stages"]), totals["ok"], totals["err"],
            summary["err_rate_pct"], summary["peak_rps"], summary["verdict"],
            summary.get("origin_reach_pct", 0.0), summary.get("challenge_rate_pct", 0.0),
            b.spent, "\n[stopped] " + stop_reason if stop_reason else ""))
    _out("[out] %s" % os.path.abspath(run_dir))
    if residue:
        _err("[teardown] 残留进程: %s" % ", ".join(residue))
        return 4
    return 0


if __name__ == "__main__":
    sys.exit(main())
