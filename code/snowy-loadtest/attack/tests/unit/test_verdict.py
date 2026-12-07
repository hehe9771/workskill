#!/usr/bin/env python3
"""unit：判定器注册表与四种判定。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import verdict  # noqa: E402


def m(**kw):
    base = {"requests": 100, "ok": 0, "server_err": 0, "blocked": 0, "challenge": 0,
            "challenge_rate_pct": 0.0, "blocked_rate_pct": 0.0, "origin_reach_pct": 0.0,
            "err_rate_pct": 0.0, "server_err_rate_pct": 0.0, "p95_ms": 5, "peak_conns": 10,
            "slow_ms": 1000}
    base.update(kw)
    return base


def test_standard_paths():
    assert verdict.evaluate("standard", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("standard", m(blocked=90, challenge=10)) == "blocked_at_edge"
    assert verdict.evaluate("standard", m(server_err=10)) == "target_degraded"
    assert verdict.evaluate("standard", m(ok=90)) == "reached_origin"
    assert verdict.evaluate("standard", m(ok=100, p95_ms=1500)) == "reached_origin_slow"
    assert verdict.evaluate("standard", m(ok=50, blocked=50)) == "mixed"


def test_slow_paths():
    assert verdict.evaluate("slow", m(requests=0, peak_conns=0)) == "no_traffic"
    assert verdict.evaluate("slow", m(requests=0, peak_conns=500)) == "connections_held"
    assert verdict.evaluate("slow", m(server_err_rate_pct=6)) == "target_degraded"
    assert verdict.evaluate("slow", m(err_rate_pct=9)) == "connection_errors"


def test_waf_paths():
    assert verdict.evaluate("waf", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("waf", m(challenge_rate_pct=20)) == "waf_challenge"
    assert verdict.evaluate("waf", m(blocked_rate_pct=70)) == "blocked_at_edge"
    assert verdict.evaluate("waf", m(origin_reach_pct=90)) == "no_waf_detected"
    assert verdict.evaluate("waf", m(origin_reach_pct=50)) == "mixed"


def test_cache_paths():
    assert verdict.evaluate("cache", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("cache", m(origin_reach_pct=85)) == "cache_bypassable"
    assert verdict.evaluate("cache", m(blocked_rate_pct=80)) == "blocked_at_edge"
    assert verdict.evaluate("cache", m(origin_reach_pct=50)) == "mixed"


def test_unknown_judge():
    expect_raises(KeyError, lambda: verdict.evaluate("nope", m()), must_contain="nope")
    assert verdict.names() == ["cache", "slow", "standard", "waf"]


if __name__ == "__main__":
    sys.exit(run([
        ("standard paths", test_standard_paths),
        ("slow paths", test_slow_paths),
        ("waf paths", test_waf_paths),
        ("cache paths", test_cache_paths),
        ("unknown judge", test_unknown_judge),
    ]))