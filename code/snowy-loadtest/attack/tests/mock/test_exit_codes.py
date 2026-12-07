#!/usr/bin/env python3
"""mock 套件：controller 退出码矩阵（0/20/21/22/24/25）+ summary 旧键集合。

所有夹具在运行时自行生成到 out/mock-exit/，不依赖任何未跟踪文件。
"""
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
TMP = os.path.join(ATTACK, "out", "mock-exit")
HOST, PORT = mocknet.MOCK_HOST, 8443
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")

# v1 summary.json 旧键集合（与 tests/unit/test_contract.py 同步维护）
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


def write_init(name, stages, window=None, agents=None):
    cfg = {
        "target": {"scheme": "http", "host": HOST, "port": PORT, "method": "GET"},
        "paths": ["/a", "/b"],
        "profiles": {"test": {"stages": stages}},
        "health": {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                   "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1, "spoof_xff": True,
                    "output_dir": TMP},
        "allow_targets": [HOST, "%s:%d" % (HOST, PORT)],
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
    return os.path.join(TMP, name)


def rj(path):
    with open(path, "r", encoding="utf-8") as fh:
        return json.load(fh)


# --------------------------------------------------------------------------- #
def test_exit_0_normal():
    init = write_init("exit0", [{"conns": 5, "rps": 100, "duration": 2}])
    out = outdir("run-exit0")
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", out, "--no-cooldown"])
    assert proc.returncode == 0, proc.stdout + proc.stderr
    summary = rj(os.path.join(out, "summary.json"))
    missing = OLD_SUMMARY_KEYS - set(summary)
    assert not missing, sorted(missing)


def test_exit_20_missing_ack():
    init = write_init("exit20", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = ctl(["--init", init, "--profile", "test", "--out", outdir("run-exit20")])
    assert proc.returncode == 20, (proc.returncode, proc.stdout + proc.stderr)


def test_exit_21_bad_schema():
    init = write_init("exit21", [{"conns": "abc", "duration": 2}])
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-exit21")])
    assert proc.returncode == 21, (proc.returncode, proc.stdout + proc.stderr)


def test_exit_22_outside_window():
    # 当前时刻 +2 小时后的一分钟窗口：运行时计算，避免时区/零点冲突
    begin = time.localtime(time.time() + 2 * 3600)
    end = time.localtime(time.time() + 2 * 3600 + 60)
    window = {"start": "%02d:%02d" % (begin.tm_hour, begin.tm_min),
              "end": "%02d:%02d" % (end.tm_hour, end.tm_min)}
    init = write_init("exit22", [{"conns": 5, "rps": 100, "duration": 2}],
                      window=window)
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-exit22")])
    assert proc.returncode == 22, (proc.returncode, proc.stdout + proc.stderr)


def test_exit_24_agent_start_fail():
    agents = [{"id": "ghost", "kind": "local",
               "python": os.path.join(TMP, "no-such-python")}]
    init = write_init("exit24", [{"conns": 5, "rps": 100, "duration": 2}],
                      agents=agents)
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-exit24")])
    assert proc.returncode == 24, (proc.returncode, proc.stdout + proc.stderr)


def test_exit_25_resume_missing():
    init = write_init("exit25", [{"conns": 5, "rps": 100, "duration": 2}])
    proc = ctl(["--init", init, "--profile", "test", "--i-own-target",
                "--out", outdir("run-exit25"), "--resume", "no-such-run"])
    assert proc.returncode == 25, (proc.returncode, proc.stdout + proc.stderr)


if __name__ == "__main__":
    mocknet.install()
    sys.exit(run([
        ("exit 0 normal + summary keys", test_exit_0_normal),
        ("exit 20 missing ack", test_exit_20_missing_ack),
        ("exit 21 bad schema", test_exit_21_bad_schema),
        ("exit 22 outside window", test_exit_22_outside_window),
        ("exit 24 agent start fail", test_exit_24_agent_start_fail),
        ("exit 25 resume missing", test_exit_25_resume_missing),
    ]))