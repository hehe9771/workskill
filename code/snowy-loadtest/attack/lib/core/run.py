#!/usr/bin/env python3
"""attack/lib/core/run.py — 一次 run 的核心编排（原 controller.main 流程整体迁入）。

路径：INIT → PLAN → STAGE_RUNNING → STAGE_EVAL → (下一级 | DONE | ABORTED)

停止有四条路，都在秒级生效：
  1) 预算越线（lib/budget.py 判定 + agent 兜底裁剪）
  2) 健康闸门（错误率越线 / 并发翻倍但聚合 RPS 掉头）
  3) killswitch（本地哨兵文件 / 远端哨兵 / SSH EOF）
  4) 操作者 Ctrl-C（stop_reason=interrupted，走同一收尾路径）

对外契约：
  * 校验失败抛 Refused（20 目标未授权 / 21 配置错 / 22 窗口外），
    消息文本与 v1 终端输出逐字一致，供 CLI 原样打印；
  * agent 启动失败抛 AgentStartError（24）；续跑目标非法抛 ResumeError（25）；
  * 正常收尾返回 RunResult（exit_code=0；收尾有残留进程 =4）。
"""
import json
import os
import time

from lib import audit, budget as budget_mod, mocknet, plan as plan_mod, safety, verdict
from lib import schema as schema_mod
from lib import wal as wal_mod
from lib.core import (AgentStartError, NullReporter, Refused, ResumeError,
                      RunResult)
from lib.core import outcome, pool, stage as stage_mod

ATTACK_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
LOCAL_SENTINEL = ("/var/run/snowy-attack.stop" if os.name == "posix"
                  else os.path.join(os.environ.get("TEMP", "."), "snowy-attack.stop"))

SCHEMA_PREFIX = "REFUSE(schema): "


# --------------------------------------------------------------------------- #
# 预检：plan / 时间窗 / 目标闸门
# --------------------------------------------------------------------------- #
def _plan_overrides(options):
    """从 options 里挑出 plan.build_plan 认的键（与 v1 controller.overrides 同构）。"""
    return {
        "target": options.get("target"), "mode": options.get("mode"),
        "method": options.get("method"), "conns": options.get("conns"),
        "rps": options.get("rps"), "duration": options.get("duration"),
        "paths": options.get("paths"), "out": options.get("out"),
        "profile": options.get("profile"), "workers": options.get("workers"),
        "scenario": options.get("scenario"), "consent": options.get("consent"),
        "tls_profile": options.get("tls_profile"), "h2_streams": options.get("h2_streams"),
        "pipeline": options.get("pipeline"),
        "spoof_xff": options.get("spoof_xff") or None,
        "read_mode": options.get("read_mode"),
        "connect_timeout": options.get("connect_timeout"),
        "read_timeout": options.get("read_timeout"),
        "error_backoff": options.get("error_backoff"),
    }


def _build_plan(config, options):
    """构建 plan；schema 错误 → Refused(21)，plan 构建的 SystemExit → Refused(21)。"""
    try:
        plan = plan_mod.build_plan(config, options.get("profile"),
                                   _plan_overrides(options))
    except schema_mod.SchemaError as exc:
        raise Refused([SCHEMA_PREFIX + f for f in exc.fields], 21)
    except SystemExit as exc:
        raise Refused([str(exc)], 21)
    for key in ("body_size", "payload_size", "range_count"):
        if options.get(key):
            plan["runtime"][key] = options[key]
    if options.get("gzip_bomb"):
        plan["runtime"]["gzip_bomb"] = True
    return plan


def _check_window(plan, options):
    """不在允许时间窗 → Refused(22)，除非 --force-window 且 --i-own-target。"""
    if plan_mod.within_window(plan.get("window")):
        return
    if options.get("force_window") and options.get("ack"):
        return
    raise Refused(["REFUSE: 当前不在允许的时间窗 %s（需要 --force-window 且 --i-own-target 才可越过）"
                   % plan.get("window")], 22)


def _check_target(config, plan, options):
    """目标白名单/确认令牌闸门 → Refused(20)。"""
    policy = safety.Policy(config.get("allow_targets"), plan["limits"])
    for extra in (options.get("allow") or []):
        policy.allow.add(str(extra).strip().lower())
    ack = safety.ACK_TOKEN if options.get("ack") else ""
    try:
        policy.check_target(plan["target"]["host"], plan["target"]["port"], ack)
    except SystemExit as exc:
        raise Refused([str(exc)], 20)


def _run_dir_for(plan, options):
    """显式 out 就当 run 目录本身（v1 习惯），否则 out/<run_id>；resume 时 run_id 即目标。"""
    resume = options.get("resume")
    if resume:
        plan["run_id"] = resume
    if options.get("out"):
        return options["out"]
    return os.path.join(ATTACK_ROOT, "out", resume or plan["run_id"])


def _prepare(config, options):
    """公共预检：装 mock → 建 plan → 时间窗 → 目标闸门。"""
    mocknet.maybe_install_from_env()   # ATTACK_MOCK=1 时全程零出网（测试用）
    plan = _build_plan(config, options)
    _check_window(plan, options)
    _check_target(config, plan, options)
    return plan


def preview_plan(config, options):
    """dry-run：只出计划不发包；校验失败抛 Refused（20/21/22）。"""
    plan = _prepare(config, options)
    _run_dir_for(plan, options)
    return plan


# --------------------------------------------------------------------------- #
# 执行
# --------------------------------------------------------------------------- #
def _open_wal(plan, run_dir, options):
    """建 WAL/预算/审计；resume 时校验并返回 (wal, budget, audit, start_index)。"""
    os.makedirs(run_dir, exist_ok=True)
    w = wal_mod.Wal(run_dir)
    b = budget_mod.Budget(plan["budget"])
    aud = audit.Audit(os.path.join(run_dir, "audit.jsonl"), plan["run_id"])
    start_index = 0
    resume = options.get("resume")
    if resume:
        try:
            state = w.load()
        except IOError:
            raise ResumeError("REFUSE: 找不到可续跑的 WAL: %s" % run_dir)
        if state.get("phase") in ("DONE", "ABORTED"):
            raise ResumeError("REFUSE: run %s 已结束（phase=%s），续跑没有意义"
                              % (resume, state["phase"]))
        start_index = len(state.get("stages") or [])
        b.commit_resume(state.get("budget_spent"))
        w.event("resume", from_stage=start_index + 1,
                plan_hash=plan["plan_hash"], state_phase=state.get("phase"))
    else:
        w.init(plan)
        aud.run_start(plan)
    return w, b, aud, start_index


def _launch_agents(plan, reporter):
    """拉起全部 agent；任一失败先关掉已开的通道，再抛 AgentStartError。"""
    channels = []
    try:
        for spec in plan["agents"]:
            ch, hello = pool.launch(spec, plan, LOCAL_SENTINEL)
            channels.append((spec["id"], ch))
            reporter.event("agent_ready", {
                "id": spec["id"], "v": hello.get("v"), "cpu": hello.get("cpu"),
                "has_proc": hello.get("has_proc")})
    except Exception as exc:  # noqa: BLE001 - agent 起不来就别打了
        for _aid, ch in channels:
            ch.close()
        raise AgentStartError("REFUSE: agent 启动失败 -> %s: %s"
                              % (type(exc).__name__, exc))
    return channels


def _run_stages(plan, channels, b, sentinel, run_dir, start_index, options, reporter,
                w, aud):
    """分级循环；返回 (results, stop_reason, residue)。Ctrl-C 转 interrupted。"""
    results, stop_reason, prev = [], None, None
    hp = plan["health"]
    try:
        for stage in plan["stages"][start_index:]:
            w.set_phase("STAGE_RUNNING", stage_index=stage["index"])
            attempt = w.bump_attempt(stage["index"]) if options.get("resume") else 1
            stage_dir = os.path.join(run_dir, "stage-%02d-conns%d"
                                     % (stage["index"], stage["conns"]))
            reporter.event("stage_started", {
                "index": stage["index"], "total": len(plan["stages"]),
                "conns": stage["conns"], "rps": stage["rps"],
                "duration": stage["duration"], "mode": stage["mode"],
                "attempt": attempt})
            summary = stage_mod.run_stage(plan, channels, stage, b, sentinel,
                                          stage_dir, attempt)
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
            reporter.event("stage_finished", {"summary": summary})

            if summary.get("stop_reason") in ("budget", "killswitch:file", "stop",
                                              "sentinel", "fd", "rss", "timeout"):
                stop_reason = summary["stop_reason"]
                if stop_reason in ("fd", "rss"):
                    stop_reason = "resource:%s" % stop_reason
                reporter.event("stage_stopped", {"stop_reason": stop_reason})
                break

            cont, reason = outcome.evaluate_health(summary, prev, hp)
            prev = summary
            if not cont:
                stop_reason = reason
                reporter.event("health_stop", {"reason": reason})
                break
            if reason != "ok":
                reporter.event("health_continue", {"reason": reason})
            if not options.get("no_cooldown") and hp["cooldown_s"] > 0 and \
                    stage["index"] < len(plan["stages"]):
                reporter.event("cooldown", {"seconds": hp["cooldown_s"]})
                end = time.time() + hp["cooldown_s"]
                while time.time() < end:
                    time.sleep(0.2)
    except KeyboardInterrupt:
        stop_reason = "interrupted"
        reporter.event("interrupted", {})
    finally:
        residue = pool.stop_all(channels)
    return results, stop_reason, residue


def _build_summary(plan, results, stop_reason, residue, b, audit_path, hp):
    """把 stage 结果聚合成最终 summary（键与 v1 summary.json 完全一致）。"""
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
        "status_counts": outcome.merge_status(results),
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
    if plan.get("scenario"):
        summary["scenario"] = plan["scenario"]
    summary["verdict"] = verdict.evaluate("standard", {
        "requests": sum(r.get("requests_total", 0) for r in results),
        "ok": summary.get("ok_total", 0),
        "server_err": summary.get("server_err_total", 0),
        "blocked": summary.get("blocked_total", 0),
        "challenge": summary.get("challenge_total", 0),
        "p95_ms": summary.get("p95_ms", 0),
        "slow_ms": hp.get("slow_p95_ms", 1000),
    })
    return summary, totals


def execute_run(config, options, reporter=None):
    """执行一次 run；正常收尾返回 RunResult（exit_code=0/4）。"""
    reporter = reporter or NullReporter()
    plan = _prepare(config, options)
    reporter.event("plan_ready", {"plan": plan})
    run_dir = _run_dir_for(plan, options)
    sentinel = {"local": os.path.join(run_dir, "STOP"), "agent": LOCAL_SENTINEL,
                "cum": {"ok": 0, "err": 0, "bytes": 0}, "run_started": time.time()}
    w, b, aud, start_index = _open_wal(plan, run_dir, options)
    reporter.event("run_started", {"run_id": plan["run_id"], "run_dir": run_dir})
    resume = options.get("resume")
    if resume:
        reporter.event("resumed", {"run_id": resume, "start_index": start_index})
    channels = _launch_agents(plan, reporter)
    results, stop_reason, residue = _run_stages(
        plan, channels, b, sentinel, run_dir, start_index, options, reporter, w, aud)

    audit_path = os.path.join(run_dir, "audit.jsonl")
    summary, totals = _build_summary(plan, results, stop_reason, residue, b,
                                     audit_path, plan["health"])
    with open(os.path.join(run_dir, "summary.json"), "w", encoding="utf-8") as fh:
        json.dump(summary, fh, ensure_ascii=False, indent=2)
    w.state["budget_spent"] = b.spent
    w.finish(stop_reason or "done", summary=summary)
    aud.run_end(stop_reason or "done", totals,
                extra={"stages_run": len(results), "budget": b.spent,
                       "residue": bool(residue)})

    reporter.event("run_finished", {
        "stages_run": len(results), "stages_planned": len(plan["stages"]),
        "ok_total": totals["ok"], "err_total": totals["err"],
        "err_rate_pct": summary["err_rate_pct"], "peak_rps": summary["peak_rps"],
        "verdict": summary["verdict"],
        "origin_reach_pct": summary.get("origin_reach_pct", 0.0),
        "challenge_rate_pct": summary.get("challenge_rate_pct", 0.0),
        "budget_spent": summary["budget"]["spent"],
        "stop_reason": stop_reason, "run_dir": run_dir, "residue": residue,
    })
    return RunResult(plan["run_id"], run_dir, summary, 4 if residue else 0, stop_reason)