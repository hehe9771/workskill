#!/usr/bin/env python3
"""attack/lib/core/outcome.py — 健康闸门与 metrics 归一化。

evaluate_health / merge_status 从 controller.py 原样搬迁，语义不变；
metrics_from_summary 把 stage summary 映射成判定器与健康闸门共用的 metrics。
"""


def merge_status(results):
    """把多个 stage 的 status_counts 按状态码累加合并。"""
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


def metrics_from_summary(summary, slow_ms=1000):
    """把 stage summary 归一化成判定器 metrics（缺失字段按 0 处理）。"""
    s = summary or {}
    return {
        "requests": s.get("requests_total") or 0,
        "ok": s.get("ok_total") or 0,
        "server_err": s.get("server_err_total") or 0,
        "blocked": s.get("blocked_total") or 0,
        "challenge": s.get("challenge_total") or 0,
        "client_err": s.get("client_err_total") or 0,
        "challenge_rate_pct": s.get("challenge_rate_pct") or 0.0,
        "blocked_rate_pct": s.get("blocked_rate_pct") or 0.0,
        "origin_reach_pct": s.get("origin_reach_pct") or 0.0,
        "err_rate_pct": s.get("err_rate_pct") or 0.0,
        "server_err_rate_pct": s.get("server_err_rate_pct") or 0.0,
        "p95_ms": s.get("p95_ms") or 0,
        "peak_conns": s.get("peak_conns") or 0,
        "slow_ms": slow_ms,
    }