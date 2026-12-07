#!/usr/bin/env python3
"""本轮改进项的验证：正文读取、精确 p95、延迟闸门、慢响应结论、多进程 workers。"""
import asyncio
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import engine, mocknet  # noqa: E402

mocknet.install()

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
AGENT = os.path.join(ATTACK, "agent.py")
TMP = os.path.join(ATTACK, "out", "mock-improve")
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


# --------------------------------------------------------------------------- #
# 1) read_mode=body 把正文读干（烧出向流量 / 测大响应）
# --------------------------------------------------------------------------- #
def drive(seconds=0.6, conns=3, read_mode="header", body_size=8192):
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
    ctx = engine.Ctx(t, "http", {"paths": ["/big"], "read_mode": read_mode,
                                 "body_limit": 65536})
    mocknet.reset()
    mocknet.response_for("/big", status=200, body=b"x" * body_size)
    loop = asyncio.new_event_loop()
    try:
        loop.run_until_complete(engine.run_modes(ctx, "http", conns, stop_after=seconds))
    finally:
        loop.close()
    return ctx, ctx.stats.snap(), mocknet.requests()


def test_header_mode_reads_less_than_body():
    """header 模式最多被 TCP 合并多读一两个 chunk，body 模式必须明显更多。"""
    _, head_snap, _ = drive(read_mode="header", body_size=8192)
    head_per = head_snap["bytes"] / max(1, head_snap["ok"])
    _, body_snap, _ = drive(read_mode="body", body_size=8192)
    body_per = body_snap["bytes"] / max(1, body_snap["ok"])
    assert body_per >= head_per + 4000, "body 模式应比 header 多读约 8KB: %.0f vs %.0f" % (
        body_per, head_per)


def test_body_mode_reads_body():
    _, snap, _ = drive(read_mode="body", body_size=8192)
    per_req = snap["bytes"] / max(1, snap["ok"])
    assert per_req >= 8192, "body 模式应把正文读进来: %.0f" % per_req


# --------------------------------------------------------------------------- #
# 2) p95 精确化：直方图合并
# --------------------------------------------------------------------------- #
def test_histogram_merged_percentile():
    from lib import aggregate
    tl = aggregate.Timeline()
    # 三秒：10 个快请求 + 10 个 300ms 慢请求 → p95 应落在 300ms 桶
    tl.add("a", 1, ok=10, lat=[10, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0], p95=5)
    tl.add("a", 2, ok=10, lat=[0, 0, 0, 0, 0, 10, 0, 0, 0, 0, 0, 0], p95=200)
    assert tl.percentile(95) == 200, tl.percentile(95)
    assert sum(tl.lat_hist()) == 20, tl.lat_hist()


def test_agent_sends_histogram():
    from lib import transport
    argv = [PY, AGENT, "--stdio", "--i-own-target", "--allow",
            "%s:8443" % mocknet.MOCK_HOST,
            "--sentinel", os.path.join(TMP, "s.stop")]
    ch = transport.LocalChannel(argv, cwd=ATTACK, env=ENV)
    try:
        assert ch.read_line(timeout=10)["type"] == "hello"
        ch.write_line({
            "v": 1, "type": "lease", "stage_id": 1,
            "target": {"host": mocknet.MOCK_HOST, "port": 8443, "tls": False,
                       "path": "/", "method": "GET", "sni": ""},
            "conns": 4, "rps": 100, "duration": 3, "mode": "http",
            "paths": ["/h"], "opts": {}, "budget_share": {},
            "ack": "I_OWN_THIS_TARGET", "sentinel": os.path.join(TMP, "s.stop"),
        })
        assert ch.read_line(timeout=10)["accepted"] is True
        sample = None
        deadline = 12
        import time as _t
        end = _t.time() + deadline
        while _t.time() < end:
            msg = ch.read_line(timeout=1.0)
            if msg and msg.get("type") == "sample":
                sample = msg
                break
        assert sample is not None
        assert isinstance(sample.get("lat"), list) and len(sample["lat"]) == 12, sample.get("lat")
    finally:
        ch.close()


# --------------------------------------------------------------------------- #
# 3) controller：延迟闸门 + 慢响应结论
# --------------------------------------------------------------------------- #
def write_init(name, health):
    cfg = {
        "target": {"scheme": "http", "host": mocknet.MOCK_HOST, "port": 8443},
        "paths": ["/slow"],
        "profiles": {"test": {"stages": [{"conns": 4, "rps": 50, "duration": 3}]}},
        "health": health,
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 100, "max_rps": 1000, "max_duration": 60,
                   "max_procs": 4, "max_body_size": 1048576, "max_pipeline": 4},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1},
        "allow_targets": [mocknet.MOCK_HOST, "%s:8443" % mocknet.MOCK_HOST],
        "agents": [{"id": "local", "kind": "local"}],
    }
    os.makedirs(TMP, exist_ok=True)
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh)
    return path


def ctl(init, out_name, extra_env=None):
    out = os.path.join(TMP, out_name)
    env = dict(ENV)
    env.update(extra_env or {})
    proc = subprocess.run([PY, RUNNER, "--init", init, "--profile", "test",
                           "--i-own-target", "--out", out],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=env, timeout=120)
    sp = os.path.join(out, "summary.json")
    data = json.load(open(sp, encoding="utf-8")) if os.path.exists(sp) else {}
    return proc, data, out


BASE_HEALTH = {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99, "cooldown_s": 0,
               "warmup_s": 0, "min_stage_seconds": 1, "abort_server_err_rate_pct": 90.0,
               "abort_block_rate_pct": 90.0, "abort_challenge_rate_pct": 90.0}


def test_latency_gate_stops():
    h = dict(BASE_HEALTH)
    h["abort_p95_ms"] = 30           # 目标被人为加了 60ms 延迟
    init = write_init("slowgate", h)
    proc, data, out = ctl(init, "run-slowgate", {"ATTACK_MOCK_DELAY": "0.06"})
    assert proc.returncode == 0, proc.stderr[-400:]
    assert (data.get("stopped_reason") or "").startswith("p95"), data.get("stopped_reason")
    assert data["p95_ms"] >= 30, data["p95_ms"]


def test_slow_verdict():
    h = dict(BASE_HEALTH)
    h["slow_p95_ms"] = 30            # 不启用延迟闸门，只看结论
    init = write_init("slowv", h)
    proc, data, out = ctl(init, "run-slowv", {"ATTACK_MOCK_DELAY": "0.06"})
    assert data["verdict"] == "reached_origin_slow", data["verdict"]
    assert data["p95_ms"] >= 30


# --------------------------------------------------------------------------- #
# 4) agent --workers 多进程分片
# --------------------------------------------------------------------------- #
def test_agent_workers_multiprocess():
    from lib import transport
    argv = [PY, AGENT, "--stdio", "--i-own-target", "--workers", "2",
            "--allow", "%s:8443" % mocknet.MOCK_HOST,
            "--sentinel", os.path.join(TMP, "w.stop")]
    ch = transport.LocalChannel(argv, cwd=ATTACK, env=ENV)
    try:
        assert ch.read_line(timeout=10)["type"] == "hello"
        ch.write_line({
            "v": 1, "type": "lease", "stage_id": 7,
            "target": {"host": mocknet.MOCK_HOST, "port": 8443, "tls": False,
                       "path": "/", "method": "GET", "sni": ""},
            "conns": 8, "rps": 200, "duration": 3, "mode": "http",
            "paths": ["/w"], "opts": {}, "budget_share": {},
            "ack": "I_OWN_THIS_TARGET", "sentinel": os.path.join(TMP, "w.stop"),
        })
        assert ch.read_line(timeout=10)["accepted"] is True
        import time as _t
        done, end = None, _t.time() + 20
        while _t.time() < end:
            msg = ch.read_line(timeout=1.0)
            if msg and msg.get("type") == "stage_done":
                done = msg
                break
        assert done is not None, "没有收到 stage_done"
        assert done["shards"] == 2, done
        assert done["ok"] > 0, done
        assert done["workers"] == 2
    finally:
        ch.close()


if __name__ == "__main__":
    sys.exit(run([
        ("header vs body bytes", test_header_mode_reads_less_than_body),
        ("body reads body", test_body_mode_reads_body),
        ("histogram percentile", test_histogram_merged_percentile),
        ("agent sends histogram", test_agent_sends_histogram),
        ("latency gate", test_latency_gate_stops),
        ("slow verdict", test_slow_verdict),
        ("agent workers=2", test_agent_workers_multiprocess),
    ]))