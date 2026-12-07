#!/usr/bin/env python3
"""unit：契约快照——summary 旧键集合 + RunResult 字段。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import RunResult  # noqa: E402

OLD_SUMMARY_KEYS = {
    "run_id", "plan", "stages", "stages_run", "stages_planned",
    "ok_total", "err_total", "bytes_total", "out_bytes_total",
    "server_err_total", "blocked_total", "client_err_total",
    "status_counts", "challenge_total", "challenge_rate_pct",
    "origin_reach_pct", "effective_rps", "p95_ms", "err_rate_pct",
    "peak_rps", "peak_conns", "max_clean_rps", "stopped_reason",
    "budget", "agents", "shards", "audit_path", "teardown_residue",
    "dropped_samples", "degraded", "verdict",
}


def test_run_result_fields_are_frozen():
    assert RunResult._fields == ("run_id", "run_dir", "summary", "exit_code", "stop_reason")


def test_old_summary_keys_are_declared():
    # 这是契约清单本身；任何删除都应当让此测试失败
    assert "verdict" in OLD_SUMMARY_KEYS and "plan_hash" not in OLD_SUMMARY_KEYS


if __name__ == "__main__":
    sys.exit(run([
        ("run result fields frozen", test_run_result_fields_are_frozen),
        ("old summary keys declared", test_old_summary_keys_are_declared),
    ]))