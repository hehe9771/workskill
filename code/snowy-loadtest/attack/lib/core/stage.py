#!/usr/bin/env python3
"""attack/lib/core/stage.py — 单个 stage 下发与样本收集。

run_stage 自 controller.py 原样搬迁（v1 行为不变），
返回的 stage summary 键与 v1 完全一致。
"""
import json
import os
import time
import uuid

from lib import aggregate, plan as plan_mod, safety
from lib.core.pool import PROTOCOL_VERSION


def run_stage(plan, channels, stage, budget, sentinel_set, stage_dir, attempt=1,
              poll=0.5):
    """下发一个 stage 并收样本，返回阶段汇总（兼容 v1 summary 键）。"""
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