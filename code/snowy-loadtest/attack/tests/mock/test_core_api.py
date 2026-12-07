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

INIT = os.path.join(ATTACK, "out", "_baseline_init.json")
OUT = os.path.join(ATTACK, "out", "core-api-run")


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