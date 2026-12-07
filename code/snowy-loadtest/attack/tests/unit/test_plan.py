#!/usr/bin/env python3
"""Task 2 单测：plan 构建、均分、时间窗、指纹。"""
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import plan as plan_mod  # noqa: E402


def base_cfg(**extra):
    cfg = {
        "target": {"scheme": "http", "host": "127.0.0.1", "port": 8080, "method": "GET"},
        "paths": ["/", "/api/x"],
        "profiles": {"p": {"stages": [
            {"conns": 10, "rps": 100, "duration": 5},
            {"conns": 20, "rps": 0, "duration": 5},
        ]}},
        "health": {"abort_error_rate_pct": 8},
        "limits": {"max_conns": 20000, "max_rps": 200000, "max_duration": 600,
                   "max_procs": 32, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": {"max_requests": 1000, "max_bytes": 0},
        "runtime": {"workers": 1},
        "allow_targets": ["127.0.0.1"],
        "agents": [{"id": "a1", "kind": "local"}, {"id": "a2", "kind": "local"},
                   {"id": "a3", "kind": "local"}],
    }
    cfg.update(extra)
    return cfg


def test_split_remainder_to_first():
    parts = plan_mod.split_for_agents({"stages": [{"conns": 10, "rps": 0, "duration": 5,
                                                   "mode": "http"}],
                                       "agents": [{"id": str(i)} for i in range(3)]})
    assert [p["conns"] for p in parts] == [4, 3, 3], parts


def test_split_rps_zero_stays_zero():
    plan = plan_mod.build_plan(base_cfg())
    parts = plan_mod.split_for_agents(plan, plan["stages"][1])
    assert [p["rps"] for p in parts] == [0, 0, 0]


def test_split_rps_sum_matches_total():
    plan = plan_mod.build_plan(base_cfg())
    parts = plan_mod.split_for_agents(plan, plan["stages"][0])
    assert abs(sum(p["rps"] for p in parts) - 100) < 0.01
    assert sum(p["conns"] for p in parts) == 10


def test_window_cross_midnight():
    w = {"start": "22:00", "end": "06:00"}
    mk = lambda h, m=0: time.struct_time((2026, 12, 6, h, m, 0, 6, 340, 0))
    assert plan_mod.within_window(w, mk(1)) is True
    assert plan_mod.within_window(w, mk(12)) is False
    assert plan_mod.within_window(w, mk(23)) is True


def test_window_daytime():
    w = {"start": "09:00", "end": "18:00"}
    mk = lambda h: time.struct_time((2026, 12, 6, h, 30, 0, 6, 340, 0))
    assert plan_mod.within_window(w, mk(10)) is True
    assert plan_mod.within_window(w, mk(19)) is False


def test_empty_window_is_open():
    assert plan_mod.within_window({}) is True
    assert plan_mod.within_window({"start": None, "end": None}) is True


def test_hash_stable_and_sensitive_scrubbed():
    cfg = base_cfg()
    p1 = plan_mod.build_plan(cfg, overrides={"run_id": "r1"})
    p2 = plan_mod.build_plan(cfg, overrides={"run_id": "r2"})
    assert p1["plan_hash"] == p2["plan_hash"], "run_id 不应影响指纹"

    cfg2 = base_cfg()
    cfg2["agents"][0]["user"] = "root"
    cfg2["agents"][0]["python"] = "/usr/bin/python3"
    p3 = plan_mod.build_plan(cfg2)
    assert p3["plan_hash"] == p1["plan_hash"], "agent 凭据字段不应进指纹"

    cfg3 = base_cfg()
    cfg3["paths"] = ["/other"]
    p4 = plan_mod.build_plan(cfg3)
    assert p4["plan_hash"] != p1["plan_hash"], "改 path 必须变指纹"


def test_stages_monotonic_enforced():
    cfg = base_cfg()
    cfg["profiles"]["p"]["stages"] = [{"conns": 20, "duration": 5},
                                      {"conns": 10, "duration": 5}]
    try:
        plan_mod.build_plan(cfg)
    except SystemExit as exc:
        assert "逐级提升" in str(exc) or "小于" in str(exc), exc
    else:
        raise AssertionError("应当拒绝递减分级")


def test_plan_shape():
    plan = plan_mod.build_plan(base_cfg())
    for key in ("run_id", "target", "paths", "stages", "budget", "window", "limits",
                "agents", "health", "runtime", "plan_hash"):
        assert key in plan, key
    assert plan["stages"][0]["index"] == 1
    assert plan["plan_hash"].startswith("sha256:")


if __name__ == "__main__":
    sys.exit(run([
        ("split remainder", test_split_remainder_to_first),
        ("split rps zero", test_split_rps_zero_stays_zero),
        ("split rps sum", test_split_rps_sum_matches_total),
        ("window cross midnight", test_window_cross_midnight),
        ("window daytime", test_window_daytime),
        ("window empty", test_empty_window_is_open),
        ("plan hash", test_hash_stable_and_sensitive_scrubbed),
        ("stages monotonic", test_stages_monotonic_enforced),
        ("plan shape", test_plan_shape),
    ]))