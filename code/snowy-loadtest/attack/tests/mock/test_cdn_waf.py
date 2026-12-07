#!/usr/bin/env python3
"""CDN/WAF 场景：挑战页识别、源站到达率、有效性判定、直连源站（vhost）。

要回答的问题是「这次打到底有没有价值」：
  * 挑战页（200 但内容是验证页）→ challenge，不进 ok
  * 403/429 → blocked
  * 只有 2xx/3xx/5xx 才算「打到源站」，据此算 origin_reach_pct
  * summary 给出 verdict：reached_origin / target_degraded / blocked_at_edge / mixed
  * 直连源站时用 host_header 保证 vhost 正确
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
from lib import engine, mocknet  # noqa: E402

mocknet.install()

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
TMP = os.path.join(ATTACK, "out", "mock-cdn")
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def drive(seconds=0.8, conns=4, paths=("/ok",), host_header=None):
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/", host_header=host_header)
    ctx = engine.Ctx(t, "http", {"paths": list(paths), "read_mode": "header"})
    mocknet.reset()
    import asyncio
    loop = asyncio.new_event_loop()
    try:
        loop.run_until_complete(engine.run_modes(ctx, "http", conns, stop_after=seconds))
    finally:
        loop.close()
    return ctx, ctx.stats.snap(), mocknet.requests()


# --------------------------------------------------------------------------- #
# 1) 挑战页识别
# --------------------------------------------------------------------------- #
def test_challenge_header_detected():
    mocknet.response_for("/cf", status=200, body=b"<html>blocked</html>",
                         headers={"cf-mitigated": "challenge"})
    _, snap, _ = drive(paths=("/cf",))
    assert snap["challenge"] > 0, snap
    assert snap["ok"] == 0, "挑战页不能算成功: %s" % snap


def test_challenge_body_detected():
    mocknet.response_for("/jm", status=200,
                         body=b"<html><title>Just a moment...</title></html>")
    _, snap, _ = drive(paths=("/jm",))
    assert snap["challenge"] > 0, snap


def test_challenge_amazon_header():
    mocknet.response_for("/aws", status=405, body=b"",
                         headers={"x-amzn-waf-action": "captcha"})
    _, snap, _ = drive(paths=("/aws",))
    assert snap["challenge"] > 0, snap


def test_normal_200_not_challenge():
    mocknet.response_for("/ok", status=200, body=b'{"code":200}')
    _, snap, _ = drive(paths=("/ok",))
    assert snap["challenge"] == 0 and snap["ok"] > 0, snap


# --------------------------------------------------------------------------- #
# 2) 直连源站：Host 覆盖
# --------------------------------------------------------------------------- #
def test_host_header_override():
    mocknet.response_for("/v", status=200)
    _, snap, reqs = drive(paths=("/v",), host_header="app.example.com")
    assert reqs, "没有发出请求"
    assert reqs[0]["headers"].get("host") == "app.example.com", reqs[0]["headers"]
    assert snap["ok"] > 0


def test_host_header_default_is_sni():
    mocknet.response_for("/d", status=200)
    _, _, reqs = drive(paths=("/d",))
    assert reqs[0]["headers"]["host"].split(":")[0] == mocknet.MOCK_HOST


# --------------------------------------------------------------------------- #
# 3) controller：挑战闸门 + verdict
# --------------------------------------------------------------------------- #
def write_init(name, health=None, profile="test", stages=None):
    cfg = {
        "target": {"scheme": "http", "host": mocknet.MOCK_HOST, "port": 8443,
                   "host_header": "app.example.com"},
        "paths": ["/x"],
        "profiles": {profile: {"stages": stages or [
            {"conns": 6, "rps": 200, "duration": 4}]}},
        "health": health or {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                             "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1,
                             "abort_server_err_rate_pct": 5.0,
                             "abort_block_rate_pct": 60.0,
                             "abort_challenge_rate_pct": 50.0},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 1000, "max_rps": 5000, "max_duration": 600,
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


def ctl(init, out_name, extra_env=None, profile="test"):
    out = os.path.join(TMP, out_name)
    env = dict(ENV)
    env.update(extra_env or {})
    proc = subprocess.run([PY, RUNNER, "--init", init, "--profile", profile,
                           "--i-own-target", "--out", out],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=env, timeout=120)
    sp = os.path.join(out, "summary.json")
    data = json.load(open(sp, encoding="utf-8")) if os.path.exists(sp) else {}
    return proc, data, out


def test_challenge_gate_stops():
    init = write_init("chal")
    proc, data, out = ctl(init, "run-chal", {"ATTACK_MOCK_CHALLENGE": "1"})
    assert proc.returncode == 0, proc.stderr[-500:]
    assert (data.get("stopped_reason") or "").startswith("challenge"), data.get("stopped_reason")
    assert data["challenge_total"] > 0 and data["ok_total"] == 0, data
    assert data["verdict"] == "blocked_at_edge", data["verdict"]


def test_verdict_reached_origin():
    init = write_init("ok")
    proc, data, out = ctl(init, "run-ok")
    assert data["verdict"] == "reached_origin", data["verdict"]
    assert data["origin_reach_pct"] >= 95, data["origin_reach_pct"]
    assert data["effective_rps"] > 0, data["effective_rps"]


def test_verdict_target_degraded():
    init = write_init("deg")
    proc, data, out = ctl(init, "run-deg", {"ATTACK_MOCK_STATUS": "503"})
    assert data["verdict"] == "target_degraded", data["verdict"]
    assert data["origin_reach_pct"] >= 95, "503 也算打到源站"


def test_summary_effectiveness_keys():
    init = write_init("keys")
    proc, data, out = ctl(init, "run-keys")
    for key in ("verdict", "origin_reach_pct", "effective_rps", "challenge_total",
                "challenge_rate_pct"):
        assert key in data, (key, sorted(data))
    assert "challenge" in json.dumps(data["status_counts"]) or data["challenge_total"] >= 0


def test_stealth_profile_builds():
    """低速率 profile：并发小、RPS 低，贴着 WAF 阈值走。"""
    init = write_init("stealth", profile="stealth", stages=[
        {"conns": 20, "rps": 30, "duration": 300},
        {"conns": 40, "rps": 60, "duration": 300},
    ])
    proc = subprocess.run([PY, RUNNER, "--init", init, "--profile", "stealth",
                           "--i-own-target", "--dry-run"],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=ENV, timeout=60)
    assert proc.returncode == 0, proc.stderr[-400:]
    assert "20连接/30RPS" in proc.stdout and "40连接/60RPS" in proc.stdout, proc.stdout[-300:]


if __name__ == "__main__":
    sys.exit(run([
        ("challenge: header", test_challenge_header_detected),
        ("challenge: body", test_challenge_body_detected),
        ("challenge: aws header", test_challenge_amazon_header),
        ("normal 200 not challenge", test_normal_200_not_challenge),
        ("host_header override", test_host_header_override),
        ("host_header default", test_host_header_default_is_sni),
        ("gate: challenge", test_challenge_gate_stops),
        ("verdict: reached origin", test_verdict_reached_origin),
        ("verdict: target degraded", test_verdict_target_degraded),
        ("effectiveness keys", test_summary_effectiveness_keys),
        ("stealth profile", test_stealth_profile_builds),
    ]))