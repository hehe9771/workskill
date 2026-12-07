#!/usr/bin/env python3
"""Task 9/10 单测：controller 端到端（本地靶场 + 真 agent 子进程）。

覆盖：正常多级、预算停、killswitch、续跑拒绝、schema 拒、窗口拒、agent 起不来、审计落盘。
"""
import json
import os
import socket
import subprocess
import sys
import tempfile
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
TMP = tempfile.mkdtemp(prefix="attack-ctl-")
HOST, PORT = mocknet.MOCK_HOST, 8443


def write_init(name, stages, budget=None, window=None, agents=None, extra=None):
    cfg = {
        "target": {"scheme": "http", "host": HOST, "port": PORT, "method": "GET"},
        "paths": ["/", "/api/x"],
        "profiles": {"test": {"stages": stages}},
        "health": {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                   "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 60,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": budget or {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1, "spoof_xff": True,
                    "output_dir": os.path.join(TMP, "out")},
        "allow_targets": [HOST, "%s:%d" % (HOST, PORT)],
        "agents": agents if agents is not None else [{"id": "local", "kind": "local"}],
    }
    if window:
        cfg["window"] = window
    if extra:
        cfg.update(extra)
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh)
    return path


def run_ctl(args, timeout=90):
    proc = subprocess.run([PY, RUNNER] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace",
                          env=dict(os.environ, PYTHONIOENCODING="utf-8",
                                   ATTACK_MOCK="1"), timeout=timeout)
    return proc


def make_out(name):
    return os.path.join(TMP, "out", name)


# --------------------------------------------------------------------------- #
def test_two_stages_done():
    init = write_init("ok", [{"conns": 10, "rps": 300, "duration": 3},
                             {"conns": 20, "rps": 600, "duration": 3}])
    out = make_out("run-ok")
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target",
                    "--out", out, "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    summary_path = os.path.join(out, "summary.json")
    assert os.path.exists(summary_path), os.listdir(out)
    data = json.load(open(summary_path, encoding="utf-8"))
    assert data["stages_run"] == 2, data["stages_run"]
    assert data["ok_total"] > 0
    assert data["stopped_reason"] in (None, "done"), data["stopped_reason"]
    state = json.load(open(os.path.join(out, "state.json"), encoding="utf-8"))
    assert state["phase"] == "DONE", state["phase"]
    # 每级产物
    stage_dirs = [d for d in os.listdir(out) if d.startswith("stage-")]
    assert len(stage_dirs) == 2, stage_dirs
    assert os.path.exists(os.path.join(out, stage_dirs[0], "samples.jsonl"))


def test_budget_stop():
    init = write_init("budget", [{"conns": 20, "rps": 0, "duration": 20}],
                      budget={"max_requests": 300, "max_bytes": 0, "max_total_seconds": 0})
    out = make_out("run-budget")
    t0 = time.time()
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    assert proc.returncode == 0, proc.stdout + proc.stderr
    data = json.load(open(os.path.join(out, "summary.json"), encoding="utf-8"))
    assert (data["stopped_reason"] or "").startswith("budget"), data["stopped_reason"]
    assert elapsed < 18, "预算应该在 20 秒前就停住，实际 %.1fs" % elapsed
    spent = data["budget"]["spent"]["requests"]
    assert 300 <= spent <= 300 * 1.15, spent


def test_killswitch_file():
    init = write_init("ks", [{"conns": 20, "rps": 0, "duration": 30}])
    out = make_out("run-ks")
    os.makedirs(out, exist_ok=True)
    sentinel = os.path.join(out, "STOP")

    def poke():
        time.sleep(2.0)
        open(sentinel, "w").close()

    threading.Thread(target=poke, daemon=True).start()
    t0 = time.time()
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    assert proc.returncode == 0, proc.stdout + proc.stderr
    data = json.load(open(os.path.join(out, "summary.json"), encoding="utf-8"))
    assert (data["stopped_reason"] or "").startswith("killswitch"), data["stopped_reason"]
    assert elapsed < 12, "哨兵应在 2 秒内生效，实际 %.1fs" % elapsed


def test_resume_refused_for_finished_run():
    init = write_init("resume", [{"conns": 5, "rps": 100, "duration": 2}])
    out = make_out("run-resume")
    first = run_ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    assert first.returncode == 0, first.stderr
    run_id = json.load(open(os.path.join(out, "summary.json"), encoding="utf-8"))["run_id"]
    again = run_ctl(["--init", init, "--profile", "test", "--i-own-target",
                     "--out", out, "--resume", run_id])
    assert again.returncode == 25, (again.returncode, again.stdout, again.stderr)


def test_schema_reject():
    init = write_init("schema", [{"conns": "abc", "duration": 2}])
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target",
                    "--out", make_out("run-schema")])
    assert proc.returncode == 21, (proc.returncode, proc.stdout, proc.stderr)
    assert "conns" in proc.stderr


def test_window_refuse():
    init = write_init("window", [{"conns": 5, "rps": 100, "duration": 2}],
                      window={"start": "00:01", "end": "00:02"})
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target",
                    "--out", make_out("run-window")])
    assert proc.returncode == 22, (proc.returncode, proc.stdout, proc.stderr)


def test_agent_launch_failure():
    init = write_init("badagent", [{"conns": 5, "rps": 100, "duration": 2}],
                      agents=[{"id": "ghost", "kind": "local",
                               "python": os.path.join(TMP, "no-such-python")}])
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target",
                    "--out", make_out("run-badagent")])
    assert proc.returncode == 24, (proc.returncode, proc.stdout, proc.stderr)


def test_audit_written():
    init = write_init("audit", [{"conns": 5, "rps": 100, "duration": 2}])
    out = make_out("run-audit")
    proc = run_ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    assert proc.returncode == 0, proc.stderr
    path = os.path.join(out, "audit.jsonl")
    rows = [json.loads(l) for l in open(path, encoding="utf-8")]
    events = [r["event"] for r in rows]
    assert events[0] == "run_start" and events[-1] == "run_end", events
    assert "stage_done" in events
    assert rows[0]["plan_hash"].startswith("sha256:")
    summary = json.load(open(os.path.join(out, "summary.json"), encoding="utf-8"))
    assert summary["audit_path"].endswith("audit.jsonl")


def test_no_allow_target_still_blocked():
    """controller 侧闸门：目标不在 allow_targets 且没有 ack → 退出码 20。"""
    init = write_init("gate", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = run_ctl(["--init", init, "--profile", "test", "--out", make_out("run-gate")])
    assert proc.returncode == 20, (proc.returncode, proc.stdout, proc.stderr)


if __name__ == "__main__":
    mocknet.install()
    rc = run([
        ("two stages done", test_two_stages_done),
        ("budget stop", test_budget_stop),
        ("killswitch file", test_killswitch_file),
        ("resume refused", test_resume_refused_for_finished_run),
        ("schema reject", test_schema_reject),
        ("window refuse", test_window_refuse),
        ("agent launch failure", test_agent_launch_failure),
        ("audit written", test_audit_written),
        ("allow gate", test_no_allow_target_still_blocked),
    ])
    sys.exit(rc)