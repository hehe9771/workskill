#!/usr/bin/env python3
"""attack/lib/verdict.py — 判定器注册表：把一次 run 的 metrics 判成结论。

规则顺序即优先级：先排除「没打到」，再判断「打到但变慢/报错」，最后落 mixed。
"""
from typing import Callable, Dict

JUDGES = {}  # type: Dict[str, Callable[[dict], str]]


def judge(name):
    """装饰器：把 fn 注册为名为 name 的判定器。"""
    def deco(fn):
        JUDGES[name] = fn
        return fn
    return deco


def get(name):
    """取判定器；未知名字抛 KeyError，信息里带可用名。"""
    if name not in JUDGES:
        raise KeyError("未知判定器 %r；可用: %s" % (name, ", ".join(names())))
    return JUDGES[name]


def names():
    """全部已注册判定器名（排序，保证输出稳定）。"""
    return sorted(JUDGES)


def evaluate(name, metrics):
    """用判定器 name 评估 metrics，返回结论文本。"""
    return get(name)(metrics)


@judge("standard")
def _standard(m):
    requests = int(m.get("requests") or 0)
    if not requests:
        return "no_traffic"
    if (m.get("blocked", 0) + m.get("challenge", 0)) / float(requests) >= 0.8:
        return "blocked_at_edge"
    if m.get("server_err", 0) / float(requests) >= 0.05:
        return "target_degraded"
    if m.get("ok", 0) / float(requests) >= 0.8:
        if m.get("slow_ms") and m.get("p95_ms", 0) >= m.get("slow_ms"):
            return "reached_origin_slow"
        return "reached_origin"
    return "mixed"


@judge("slow")
def _slow(m):
    if not int(m.get("requests") or 0) and not int(m.get("peak_conns") or 0):
        return "no_traffic"
    if m.get("server_err_rate_pct", 0) >= 5.0:
        return "target_degraded"
    if m.get("err_rate_pct", 0) >= 8.0:
        return "connection_errors"
    return "connections_held"


@judge("waf")
def _waf(m):
    if not int(m.get("requests") or 0):
        return "no_traffic"
    if m.get("challenge_rate_pct", 0) >= 10.0:
        return "waf_challenge"
    if m.get("blocked_rate_pct", 0) >= 60.0:
        return "blocked_at_edge"
    if m.get("origin_reach_pct", 0) >= 80.0:
        return "no_waf_detected"
    return "mixed"


@judge("cache")
def _cache(m):
    if not int(m.get("requests") or 0):
        return "no_traffic"
    if m.get("origin_reach_pct", 0) >= 80.0:
        return "cache_bypassable"
    if m.get("blocked_rate_pct", 0) >= 60.0:
        return "blocked_at_edge"
    return "mixed"