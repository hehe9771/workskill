#!/usr/bin/env python3
"""mock：向导端到端（start.py 子进程、管道喂答案、ATTACK_MOCK=1 零出网）。"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402

PY = sys.executable
START = os.path.join(ATTACK, "start.py")
CONTROLLER = os.path.join(ATTACK, "controller.py")
FIXTURES = os.path.join(ATTACK, "tests", "fixtures", "scenarios")
TMP = os.path.join(ATTACK, "out", "mock-e2e-wizard")

ANSWERS = "http://mock-target.invalid:8443\nmock-target.invalid\n1\n1\nyes\n"


def _env(encoding="utf-8"):
    return dict(os.environ, ATTACK_MOCK="1", PYTHONIOENCODING=encoding,
                ATTACK_SCENARIO_DIR=FIXTURES)


def _report_path(stdout):
    lines = [line for line in stdout.splitlines() if line.startswith("[report] ")]
    assert lines, stdout
    return lines[-1].split(" ", 1)[1].strip()


def test_wizard_end_to_end():
    proc = subprocess.run([PY, START, "--no-open"], input=ANSWERS,
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=_env(), timeout=180)
    assert proc.returncode == 0, proc.stdout + proc.stderr
    path = _report_path(proc.stdout)
    assert os.path.isabs(path) and os.path.exists(path), path
    with open(path, "r", encoding="utf-8") as fh:
        html = fh.read()
    assert "测试场景" in html
    run_dir = os.path.dirname(path)
    with open(os.path.join(run_dir, "summary.json"), "r", encoding="utf-8") as fh:
        summary = json.load(fh)
    assert summary["scenario"] == {"name": "tiny", "intensity": "quick",
                                   "judge": "standard"}
    starts = []
    with open(os.path.join(run_dir, "audit.jsonl"), "r", encoding="utf-8") as fh:
        for line in fh:
            row = json.loads(line)
            if row.get("event") == "run_start":
                starts.append(row)
    assert starts and starts[-1]["consent"] == "mock-target.invalid"


def test_gbk_console_does_not_crash():
    proc = subprocess.run([PY, START, "--no-open"], input=ANSWERS.encode("ascii"),
                          capture_output=True, env=_env("gbk"), timeout=180)
    assert proc.returncode == 0, proc.stderr
    blob = (proc.stdout or b"") + (proc.stderr or b"")
    assert b"UnicodeEncodeError" not in blob
    assert b"Traceback" not in blob


def _write_init(name):
    os.makedirs(TMP, exist_ok=True)
    cfg = {
        "target": {"scheme": "http", "host": "mock-target.invalid", "port": 8443,
                   "method": "GET"},
        "paths": ["/"],
        "profiles": {"test": {"stages": [{"conns": 2, "rps": 10, "duration": 1}]}},
        "health": {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                   "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1,
                    "spoof_xff": True, "output_dir": "out"},
        "allow_targets": ["mock-target.invalid", "mock-target.invalid:8443"],
        "agents": [{"id": "local", "kind": "local"}],
    }
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh, ensure_ascii=False)
    return path


def test_controller_generic_report_without_scenario():
    init = _write_init("generic")
    out = os.path.join(TMP, "generic-run")
    proc = subprocess.run([PY, CONTROLLER, "--init", init, "--profile", "test",
                           "--i-own-target", "--out", out, "--html-report",
                           "--no-cooldown"],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace",
                          env=dict(os.environ, ATTACK_MOCK="1",
                                   PYTHONIOENCODING="utf-8"), timeout=120)
    assert proc.returncode == 0, proc.stdout + proc.stderr
    assert "[report] " in proc.stdout, proc.stdout + proc.stderr
    path = os.path.join(out, "report.html")
    assert os.path.exists(path), proc.stdout + proc.stderr
    with open(path, "r", encoding="utf-8") as fh:
        html = fh.read()
    assert 'id="conclusion"' in html
    assert 'id="metrics"' in html


if __name__ == "__main__":
    sys.exit(run([
        ("向导端到端", test_wizard_end_to_end),
        ("GBK 控制台不崩", test_gbk_console_does_not_crash),
        ("无场景通用报告", test_controller_generic_report_without_scenario),
    ]))
