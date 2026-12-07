#!/usr/bin/env python3
"""mock 套件：场景 CLI 入口与身份入账。

覆盖：
  * --scenario tiny --intensity quick 端到端：summary/plan/audit 都带场景身份
  * 不带 --scenario 的 run：plan/summary 无 scenario 键，plan_hash 等于无场景基线
  * --intensity 无 --scenario → 退出码 21
  * --scenario 与 --profile 同用 → 退出码 21
  * --scenario + --conns 压成单级（stages_run == 1，conns 以 CLI 为准）
  * 未知场景 → 退出码 21，信息含场景名

ATTACK_SCENARIO_DIR 指向 tests/fixtures/scenarios（tiny 1 秒场景）；
所有夹具在运行时生成到 out/mock-scenario-cli/，不依赖未跟踪文件。
"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
TMP = os.path.join(ATTACK, "out", "mock-scenario-cli")
SCENARIO_DIR = os.path.join(ATTACK, "tests", "fixtures", "scenarios")
HOST, PORT = mocknet.MOCK_HOST, 8443
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1",
           ATTACK_SCENARIO_DIR=SCENARIO_DIR)

TINY_IDENTITY = {"name": "tiny", "intensity": "quick", "judge": "standard"}


def write_init(name, stages):
    """把 init 配置写到 out/mock-scenario-cli/（运行时生成，不进仓库）。"""
    cfg = {
        "target": {"scheme": "http", "host": HOST, "port": PORT, "method": "GET"},
        "paths": ["/a", "/b"],
        "profiles": {"test": {"stages": stages}},
        "health": {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                   "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"procs": 1, "workers": 1, "read_mode": "header", "pipeline": 1,
                    "spoof_xff": True, "output_dir": "out"},
        "allow_targets": [HOST, "%s:%d" % (HOST, PORT)],
        "agents": [{"id": "local", "kind": "local"}],
    }
    os.makedirs(TMP, exist_ok=True)
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh, ensure_ascii=False)
    return path


def ctl(args, timeout=120):
    return subprocess.run([PY, RUNNER] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=ENV, timeout=timeout)


def outdir(name):
    return os.path.join(TMP, name)


def rj(path):
    with open(path, "r", encoding="utf-8") as fh:
        return json.load(fh)


# --------------------------------------------------------------------------- #
def test_scenario_run_end_to_end():
    init = write_init("tiny", [{"conns": 5, "rps": 100, "duration": 2}])
    out = outdir("run-tiny")
    proc = ctl(["--init", init, "--scenario", "tiny", "--intensity", "quick",
                "--html-report",
                "--i-own-target", "--out", out, "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    assert os.path.exists(os.path.join(out, "report.html")), proc.stdout + proc.stderr
    summary = rj(os.path.join(out, "summary.json"))
    assert summary.get("scenario") == TINY_IDENTITY, summary.get("scenario")
    assert summary["plan"].get("scenario") == TINY_IDENTITY, summary["plan"].get("scenario")
    assert summary["plan"]["plan_hash"].startswith("sha256:")
    with open(os.path.join(out, "audit.jsonl"), encoding="utf-8") as fh:
        rows = [json.loads(line) for line in fh]
    starts = [r for r in rows if r["event"] == "run_start"]
    assert starts, rows
    latest = starts[-1]   # audit 是 append-only，固定 out 目录跨轮次复用时取本次 run
    assert latest.get("scenario") == TINY_IDENTITY, latest
    assert "consent" in latest, "run_start 应追加 consent 字段"
    assert latest.get("plan_hash") == summary["plan"]["plan_hash"]


# 基线：无场景 plan 指纹，改动 plan 结构时需显式评审
NO_SCENARIO_PLAN_HASH = "sha256:a070d3b6cab06ac54ea812c4920d768f47bb5b1b48ca9ab36e0cbb73e3f84e63"


def test_no_scenario_plan_unchanged():
    """兼容门禁：不带 --scenario 的 run 不得出现 scenario 键，指纹保持基线。"""
    init = write_init("noscenario", [{"conns": 5, "rps": 100, "duration": 2}])
    out = outdir("run-noscenario")
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", out, "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    summary = rj(os.path.join(out, "summary.json"))
    assert "scenario" not in summary, summary.get("scenario")
    plan = summary["plan"]
    assert "scenario" not in plan, plan.get("scenario")
    assert plan["plan_hash"] == NO_SCENARIO_PLAN_HASH, plan["plan_hash"]


def test_intensity_without_scenario_is_refused():
    init = write_init("intensity", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = ctl(["--init", init, "--intensity", "quick", "--i-own-target",
                "--out", outdir("run-intensity")])
    assert proc.returncode == 21, (proc.returncode, proc.stdout + proc.stderr)
    assert "intensity" in proc.stderr, proc.stderr


def test_scenario_with_profile_is_refused():
    init = write_init("withprofile", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = ctl(["--init", init, "--scenario", "tiny", "--profile", "test",
                "--i-own-target", "--out", outdir("run-withprofile")])
    assert proc.returncode == 21, (proc.returncode, proc.stdout + proc.stderr)
    assert "profile" in proc.stderr or "scenario" in proc.stderr, proc.stderr


def test_scenario_with_conns_collapses_to_one_stage():
    init = write_init("conns", [{"conns": 5, "rps": 100, "duration": 2},
                                {"conns": 10, "rps": 200, "duration": 2}])
    out = outdir("run-conns")
    proc = ctl(["--init", init, "--scenario", "tiny", "--conns", "4",
                "--duration", "1", "--i-own-target", "--out", out, "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    summary = rj(os.path.join(out, "summary.json"))
    assert summary["stages_run"] == 1, summary["stages_run"]
    stages = summary["plan"]["stages"]
    assert len(stages) == 1, stages
    assert stages[0]["conns"] == 4, stages[0]
    assert summary["scenario"] == TINY_IDENTITY, summary.get("scenario")


def test_unknown_scenario_is_refused():
    init = write_init("unknown", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = ctl(["--init", init, "--scenario", "no-such-scenario",
                "--i-own-target", "--out", outdir("run-unknown")])
    assert proc.returncode == 21, (proc.returncode, proc.stdout + proc.stderr)
    assert "no-such-scenario" in proc.stderr, proc.stderr


if __name__ == "__main__":
    mocknet.install()
    sys.exit(run([
        ("scenario run end to end", test_scenario_run_end_to_end),
        ("no scenario plan unchanged", test_no_scenario_plan_unchanged),
        ("intensity without scenario refused", test_intensity_without_scenario_is_refused),
        ("scenario with profile refused", test_scenario_with_profile_is_refused),
        ("scenario with conns collapses", test_scenario_with_conns_collapses_to_one_stage),
        ("unknown scenario refused", test_unknown_scenario_is_refused),
    ]))
