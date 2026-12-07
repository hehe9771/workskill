#!/usr/bin/env python3
"""unit：健康闸门与 metrics 归一化。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import outcome  # noqa: E402

HP = {"abort_error_rate_pct": 8.0, "abort_server_err_rate_pct": 5.0,
      "abort_block_rate_pct": 60.0, "abort_challenge_rate_pct": 50.0,
      "abort_p95_ms": 0, "degrade_tolerance": 0.35, "min_stage_seconds": 20}


def cur(**kw):
    base = {"server_err_rate_pct": 0.0, "p95_ms": 5, "challenge_rate_pct": 0.0,
            "blocked_rate_pct": 0.0, "err_rate_pct": 0.0, "elapsed_s": 60,
            "plan": {"conns": 100}, "avg_rps": 1000.0}
    base.update(kw)
    return base


def test_each_gate():
    assert outcome.evaluate_health(cur(server_err_rate_pct=6), None, HP)[0] is False
    assert outcome.evaluate_health(cur(p95_ms=200), None, dict(HP, abort_p95_ms=100))[0] is False
    assert outcome.evaluate_health(cur(challenge_rate_pct=60), None, HP)[0] is False
    assert outcome.evaluate_health(cur(blocked_rate_pct=70), None, HP)[0] is False
    assert outcome.evaluate_health(cur(err_rate_pct=10), None, HP)[0] is False
    prev = cur(plan={"conns": 100}, avg_rps=1000.0)
    assert outcome.evaluate_health(cur(plan={"conns": 200}, avg_rps=500.0), prev, HP)[0] is False
    assert outcome.evaluate_health(cur(), None, HP) == (True, "ok")


def test_short_stage_skips_degrade():
    prev = cur(plan={"conns": 100}, avg_rps=1000.0)
    ok, why = outcome.evaluate_health(cur(plan={"conns": 200}, avg_rps=1, elapsed_s=5), prev, HP)
    assert ok is True and "太短" in why


def test_metrics_from_summary():
    m = outcome.metrics_from_summary({"requests_total": 10, "ok_total": 8, "p95_ms": 3})
    assert m["requests"] == 10 and m["ok"] == 8 and m["p95_ms"] == 3 and m["slow_ms"] == 1000


if __name__ == "__main__":
    sys.exit(run([
        ("health gates", test_each_gate),
        ("short stage", test_short_stage_skips_degrade),
        ("metrics mapping", test_metrics_from_summary),
    ]))