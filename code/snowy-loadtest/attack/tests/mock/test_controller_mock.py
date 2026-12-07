#!/usr/bin/env python3
"""mock 套件 4：controller 端到端（ATTACK_MOCK=1，目标 mock-target.invalid，零出网）。"""
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
TMP = os.path.join(ATTACK, "out", "mock-ctl")
HOST, PORT = mocknet.MOCK_HOST, 8443
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def write_init(name, stages, budget=None, window=None, agents=None, allow=None):
    cfg = {
        "target": {"scheme": "http", "host": HOST, "port": PORT, "method": "GET"},
        "paths": ["/a", "/b"],
        "profiles": {"test": {"stages": stages}},
        "health": {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                   "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": budget or {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1, "spoof_xff": True,
                    "output_dir": TMP},
        "allow_targets": allow or [HOST, "%s:%d" % (HOST, PORT)],
        "agents": agents if agents is not None else [{"id": "local", "kind": "local"}],
    }
    if window:
        cfg["window"] = window
    os.makedirs(TMP, exist_ok=True)
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh, ensure_ascii=False)
    return path


def ctl(args, timeout=120):
    return subprocess.run([PY, RUNNER] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=ENV, timeout=timeout)


def outdir(name):
    p = os.path.join(TMP, name)
    return p


def rj(path):
    with open(path, "r", encoding="utf-8") as fh:
        return json.load(fh)


# --------------------------------------------------------------------------- #
def test_two_stages_done():
    init = write_init("ok", [{"conns": 10, "rps": 300, "duration": 3},
                             {"conns": 20, "rps": 600, "duration": 3}])
    out = outdir("run-ok")
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out,
                "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    data = rj(os.path.join(out, "summary.json"))
    assert data["stages_run"] == 2, data["stages_run"]
    assert data["ok_total"] > 0
    assert rj(os.path.join(out, "state.json"))["phase"] == "DONE"
    stage_dirs = sorted(d for d in os.listdir(out) if d.startswith("stage-"))
    assert len(stage_dirs) == 2, stage_dirs
    rows = [json.loads(l) for l in open(os.path.join(out, stage_dirs[0], "samples.jsonl"),
                                        encoding="utf-8")]
    assert rows and all(r["ok"] >= 0 for r in rows)
    assert any(r["agent"] for r in rows)


def test_multi_agent_split():
    agents = [{"id": "l1", "kind": "local"}, {"id": "l2", "kind": "local"}]
    init = write_init("multi", [{"conns": 20, "rps": 400, "duration": 3}], agents=agents)
    out = outdir("run-multi")
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    data = rj(os.path.join(out, "summary.json"))
    per = data["stages"][0]["plan"]["per_agent"]
    assert [p["conns"] for p in per] == [10, 10], per


def test_budget_stop():
    init = write_init("budget", [{"conns": 20, "rps": 0, "duration": 20}],
                      budget={"max_requests": 300, "max_bytes": 0, "max_total_seconds": 0})
    out = outdir("run-budget")
    t0 = time.time()
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    data = rj(os.path.join(out, "summary.json"))
    spent = data["budget"]["spent"]["requests"]
    assert proc.returncode == 0
    assert (data["stopped_reason"] or "").startswith("budget"), data["stopped_reason"]
    assert elapsed < 18, elapsed
    assert 300 <= spent <= 345, spent


def test_killswitch():
    init = write_init("ks", [{"conns": 20, "rps": 0, "duration": 30}])
    out = outdir("run-ks")
    os.makedirs(out, exist_ok=True)
    sentinel = os.path.join(out, "STOP")
    if os.path.exists(sentinel):
        os.unlink(sentinel)
    import threading

    def poke():
        time.sleep(2.0)
        open(sentinel, "w").close()

    threading.Thread(target=poke, daemon=True).start()
    t0 = time.time()
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    data = rj(os.path.join(out, "summary.json"))
    assert (data["stopped_reason"] or "").startswith("killswitch"), data["stopped_reason"]
    assert elapsed < 12, elapsed


def test_resume_refused_when_done():
    init = write_init("resume", [{"conns": 5, "rps": 100, "duration": 2}])
    out = outdir("run-resume")
    assert ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out]).returncode == 0
    run_id = rj(os.path.join(out, "summary.json"))["run_id"]
    again = ctl(["--init", init, "--profile", "test", "--i-own-target",
                 "--out", out, "--resume", run_id])
    assert again.returncode == 25, again.returncode


def test_resume_after_interrupt():
    init = write_init("resume2", [{"conns": 10, "rps": 200, "duration": 10}])
    out = outdir("run-resume2")
    proc = subprocess.Popen([PY, RUNNER, "--init", init, "--profile", "test",
                             "--i-own-target", "--out", out],
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, env=ENV)
    time.sleep(2.5)
    proc.terminate()
    try:
        proc.wait(timeout=10)
    except subprocess.TimeoutExpired:
        proc.kill()
    time.sleep(1.0)
    state = rj(os.path.join(out, "state.json"))
    assert state["phase"] == "STAGE_RUNNING", state["phase"]
    resumed = ctl(["--init", init, "--profile", "test", "--i-own-target",
                   "--out", out, "--resume", state["run_id"]])
    final = rj(os.path.join(out, "state.json"))
    assert resumed.returncode == 0, resumed.stderr
    assert final["phase"] == "DONE", final["phase"]
    events = [json.loads(l)["event"] for l in
              open(os.path.join(out, "events.jsonl"), encoding="utf-8")]
    assert "resume" in events, events


def test_schema_reject():
    init = write_init("schema", [{"conns": "abc", "duration": 2}])
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-schema")])
    assert proc.returncode == 21 and "conns" in proc.stderr, (proc.returncode, proc.stderr)


def test_window_refuse():
    init = write_init("window", [{"conns": 5, "rps": 100, "duration": 2}],
                      window={"start": "00:01", "end": "00:02"})
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-window")])
    assert proc.returncode == 22, proc.returncode


def test_allow_gate():
    init = write_init("gate", [{"conns": 5, "rps": 100, "duration": 2}],
                      allow=["other.invalid"])
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-gate")])
    assert proc.returncode == 20, proc.returncode


def test_agent_launch_failure():
    init = write_init("badagent", [{"conns": 5, "rps": 100, "duration": 2}],
                      agents=[{"id": "ghost", "kind": "local",
                               "python": os.path.join(TMP, "no-such-python")}])
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-badagent")])
    assert proc.returncode == 24, proc.returncode


def test_audit_written():
    init = write_init("audit", [{"conns": 5, "rps": 100, "duration": 2}])
    out = outdir("run-audit")
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    rows = [json.loads(l) for l in open(os.path.join(out, "audit.jsonl"), encoding="utf-8")]
    events = [r["event"] for r in rows][-3:]
    assert events == ["run_start", "stage_done", "run_end"], events
    starts = [r for r in rows if r["event"] == "run_start"]
    assert starts and all(r["plan_hash"].startswith("sha256:") for r in starts)
    assert all("password" not in json.dumps(r) for r in rows)
    assert rows[-1]["stop_reason"] in (None, "done")


def test_resource_guard_stop():
    init = write_init("guard", [{"conns": 20, "rps": 0, "duration": 20},
                                {"conns": 40, "rps": 0, "duration": 5}])
    out = outdir("run-guard")
    env = dict(ENV, ATTACK_FAKE_FD="960", ATTACK_FAKE_FD_LIMIT="1000")
    proc = subprocess.run([PY, RUNNER, "--init", init, "--profile", "test",
                           "--i-own-target", "--out", out],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=env, timeout=120)
    data = rj(os.path.join(out, "summary.json"))
    assert (data["stopped_reason"] or "").startswith("resource:fd"), data["stopped_reason"]
    assert data["stages_run"] == 1


if __name__ == "__main__":
    mocknet.install()
    sys.exit(run([
        ("two stages done", test_two_stages_done),
        ("multi agent split", test_multi_agent_split),
        ("budget stop", test_budget_stop),
        ("killswitch", test_killswitch),
        ("resume refused", test_resume_refused_when_done),
        ("resume after interrupt", test_resume_after_interrupt),
        ("schema reject", test_schema_reject),
        ("window refuse", test_window_refuse),
        ("allow gate", test_allow_gate),
        ("agent launch failure", test_agent_launch_failure),
        ("audit written", test_audit_written),
        ("resource guard", test_resource_guard_stop),
    ]))