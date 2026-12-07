#!/usr/bin/env python3
"""状态码 / 延迟 / WAF 拦截 的分类与闸门（先写测试，再改实现）。

背景（Phase 1 根因）：engine 读到任意字节就 inc_ok()，不解析状态行；
健康闸门只看连接异常率与聚合 RPS。于是目标返回 403/429/503 时，
报告会是「ok=几百万、err=0、gate 不触发」——假成功。

本套件把正确行为固定下来：
  * 2xx/3xx → ok；4xx(403/429) → blocked；5xx → server_err；其它 4xx → client_err
  * 每次请求记录耗时，能算 p50/p95
  * controller 的闸门要能因为 server_err 或 blocked 越线而停
  * summary / audit 暴露这些新指标，且旧键不消失
"""
import asyncio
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
from lib import engine, mocknet  # noqa: E402

mocknet.install()

PY = sys.executable
TMP = os.path.join(ATTACK, "out", "mock-status")
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def drive(seconds=0.8, conns=4, paths=("/ok",), method="GET"):
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/", method=method)
    ctx = engine.Ctx(t, "http", {"paths": list(paths), "read_mode": "header"})
    mocknet.reset()
    loop = asyncio.new_event_loop()
    try:
        loop.run_until_complete(engine.run_modes(ctx, "http", conns, stop_after=seconds))
    finally:
        loop.close()
    return ctx, ctx.stats.snap()


# --------------------------------------------------------------------------- #
def test_2xx_counts_ok():
    mocknet.response_for("/ok", status=200)
    _, snap = drive(paths=("/ok",))
    assert snap["ok"] > 0, snap
    assert snap["server_err"] == 0 and snap["blocked"] == 0, snap


def test_5xx_counts_server_error():
    mocknet.response_for("/boom", status=503)
    _, snap = drive(paths=("/boom",))
    assert snap["server_err"] > 0, "5xx 必须单独计数: %s" % snap
    assert snap["ok"] == 0, "503 不应算成功: %s" % snap


def test_403_counts_blocked():
    mocknet.response_for("/waf", status=403)
    _, snap = drive(paths=("/waf",))
    assert snap["blocked"] > 0, "403 应计入 blocked: %s" % snap
    assert snap["ok"] == 0, snap


def test_429_counts_blocked():
    mocknet.response_for("/rate", status=429)
    _, snap = drive(paths=("/rate",))
    assert snap["blocked"] > 0, snap


def test_3xx_counts_as_ok():
    mocknet.response_for("/go", status=301)
    _, snap = drive(paths=("/go",))
    assert snap["ok"] > 0 and snap["blocked"] == 0, snap


def test_other_4xx_counts_client_error():
    mocknet.response_for("/nf", status=404)
    _, snap = drive(paths=("/nf",))
    assert snap["client_err"] > 0, snap
    assert snap["blocked"] == 0, snap


def test_latency_percentiles():
    mocknet.response_for("/slow", status=200, delay=0.02)
    _, snap = drive(paths=("/slow",), seconds=1.2, conns=3)
    assert snap["p50_ms"] >= 15, snap
    assert snap["p95_ms"] >= 15, snap


# ---- controller 闸门 ------------------------------------------------------- #
def write_init(name, status, health=None, paths=("/x",)):
    cfg = {
        "target": {"scheme": "http", "host": mocknet.MOCK_HOST, "port": 8443},
        "paths": list(paths),
        "profiles": {"test": {"stages": [{"conns": 6, "rps": 200, "duration": 4}]}},
        "health": health or {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                             "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1,
                             "abort_server_err_rate_pct": 5.0,
                             "abort_block_rate_pct": 60.0},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 1000, "max_rps": 5000, "max_duration": 60,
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
    proc = subprocess.run([PY, os.path.join(ATTACK, "runner.py"), "--init", init,
                           "--profile", "test", "--i-own-target", "--out", out],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=env, timeout=120)
    data = {}
    sp = os.path.join(out, "summary.json")
    if os.path.exists(sp):
        data = json.load(open(sp, encoding="utf-8"))
    return proc, data, out


def test_controller_aborts_on_server_error():
    mocknet.response_for("/s", status=503)
    init = write_init("srv_err", 503, paths=("/s",))
    proc, data, out = ctl(init, "run-srv-err", {"ATTACK_MOCK_STATUS": "503"})
    assert proc.returncode == 0, proc.stderr[-600:]
    assert (data.get("stopped_reason") or "").startswith("server_err"), data.get("stopped_reason")
    assert data["stages_run"] == 1
    assert data["server_err_total"] > 0, data
    assert data["ok_total"] == 0, data


def test_controller_aborts_on_block():
    mocknet.response_for("/b", status=403)
    init = write_init("blocked", 403, paths=("/b",))
    proc, data, out = ctl(init, "run-blocked", {"ATTACK_MOCK_STATUS": "403"})
    assert proc.returncode == 0, proc.stderr[-600:]
    assert (data.get("stopped_reason") or "").startswith("blocked"), data.get("stopped_reason")
    assert data["blocked_total"] > 0, data


def test_summary_and_audit_expose_status():
    init = write_init("keys", 200)
    proc, data, out = ctl(init, "run-keys")
    for key in ("server_err_total", "blocked_total", "status_counts", "p95_ms"):
        assert key in data, (key, list(data))
    stage = data["stages"][0]
    assert "status_counts" in stage and "p95_ms" in stage, stage.keys()
    audit = [json.loads(l) for l in open(os.path.join(out, "audit.jsonl"), encoding="utf-8")]
    done = [r for r in audit if r["event"] == "stage_done"][-1]
    assert "server_err" in json.dumps(done, ensure_ascii=False), done


if __name__ == "__main__":
    sys.exit(run([
        ("2xx ok", test_2xx_counts_ok),
        ("5xx server_err", test_5xx_counts_server_error),
        ("403 blocked", test_403_counts_blocked),
        ("429 blocked", test_429_counts_blocked),
        ("3xx ok", test_3xx_counts_as_ok),
        ("404 client_err", test_other_4xx_counts_client_error),
        ("latency p50/p95", test_latency_percentiles),
        ("gate: server error", test_controller_aborts_on_server_error),
        ("gate: blocked", test_controller_aborts_on_block),
        ("summary/audit keys", test_summary_and_audit_expose_status),
    ]))