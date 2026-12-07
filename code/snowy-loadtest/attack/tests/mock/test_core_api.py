#!/usr/bin/env python3
"""mock：execute_run 契约（进程内调用，agent 子进程走 mock）。"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import config as cfg_mod, mocknet  # noqa: E402
from lib.core import RunResult, execute_run, preview_plan  # noqa: E402

os.environ["ATTACK_MOCK"] = "1"
mocknet.install()

OUT = os.path.join(ATTACK, "out", "core-api-run")
INIT = os.path.join(OUT, "init.json")

# 与 Task 4 简报 Step 1 的基线配置逐值一致；测试自己落盘，不依赖 out/ 下未跟踪的临时文件。
INIT_CONFIG = {
    "target": {"scheme": "http", "host": "mock-target.invalid", "port": 8443,
               "method": "GET"},
    "paths": ["/", "/a"],
    "profiles": {"test": {"stages": [{"conns": 10, "rps": 300, "duration": 3}]}},
    "health": {"abort_error_rate_pct": 90, "degrade_tolerance": 0.99,
               "cooldown_s": 0, "min_stage_seconds": 1},
    "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
               "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
    "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
    "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1,
                "spoof_xff": True},
    "allow_targets": ["mock-target.invalid", "mock-target.invalid:8443"],
    "agents": [{"id": "local", "kind": "local"}],
}


def _write_init():
    """在 OUT 下生成 init 夹具（干净检出/CI 无 out/_baseline_init.json 也能跑）。"""
    os.makedirs(OUT, exist_ok=True)
    with open(INIT, "w", encoding="utf-8") as fh:
        json.dump(INIT_CONFIG, fh, ensure_ascii=False)


_write_init()


def options(**extra):
    opts = {"profile": "test", "ack": True, "out": OUT, "no_cooldown": True}
    opts.update(extra)
    return opts


def test_preview_plan_returns_plan():
    plan = preview_plan(cfg_mod.load(INIT), options())
    assert plan["stages"][0]["conns"] == 10
    assert plan["plan_hash"].startswith("sha256:")


def test_execute_run_contract():
    result = execute_run(cfg_mod.load(INIT), options())
    assert isinstance(result, RunResult)
    assert result.exit_code == 0, result.exit_code
    assert os.path.exists(os.path.join(result.run_dir, "summary.json"))
    data = json.load(open(os.path.join(result.run_dir, "summary.json"), encoding="utf-8"))
    assert data["run_id"] == result.run_id
    assert data["stages_run"] == 1
    assert "verdict" in data and result.stop_reason is None


if __name__ == "__main__":
    sys.exit(run([
        ("preview plan", test_preview_plan_returns_plan),
        ("execute run contract", test_execute_run_contract),
    ]))