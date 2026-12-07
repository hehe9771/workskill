#!/usr/bin/env python3
"""新功能的端到端验证（controller → lease → agent → engine → summary/audit）。

覆盖本轮新增能力的「贯通性」——不只测单个模块，而是确认配置真的传到了执行端：
  1. http2 模式：init.json 里写 mode=http2，controller 跑通，summary 有 200
  2. read_mode=body：同一份配置只改读模式，出向字节显著变大
  3. workers=2：runtime.workers 必须被下发给 agent，stage 里记录 shards=2
  4. tls_profile=chrome：计划与产物里能看到档位，不再只有默认值
  5. 预算 + 新指标共存：budget 停了之后 summary 仍然有 status/verdict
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

mocknet.install()

PY = sys.executable
RUNNER = os.path.join(ATTACK, "runner.py")
TMP = os.path.join(ATTACK, "out", "mock-e2e")
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def write_init(name, stage, runtime=None, health=None):
    cfg = {
        "target": {"scheme": "http", "host": mocknet.MOCK_HOST, "port": 8443},
        "paths": ["/a"],
        "profiles": {"test": {"stages": [stage]}},
        "health": health or {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                             "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1,
                             "abort_server_err_rate_pct": 90.0,
                             "abort_block_rate_pct": 90.0,
                             "abort_challenge_rate_pct": 90.0},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 1000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 64},
        "runtime": dict({"workers": 1, "read_mode": "header", "pipeline": 1,
                         "tls_profile": "python", "h2_streams": 8}, **(runtime or {})),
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
                          errors="replace", env=env, timeout=180)
    sp = os.path.join(out, "summary.json")
    data = json.load(open(sp, encoding="utf-8")) if os.path.exists(sp) else {}
    return proc, data, out


# --------------------------------------------------------------------------- #
# 1) http2 端到端
# --------------------------------------------------------------------------- #
def test_http2_end_to_end():
    init = write_init("h2", {"conns": 2, "rps": 2000, "duration": 3, "mode": "http2"})
    proc, data, out = ctl(init, "run-h2", {"ATTACK_MOCK_H2": "1"})
    assert proc.returncode == 0, proc.stderr[-500:]
    stage = data["stages"][0]
    assert stage["ok_total"] > 0, stage
    assert "200" in set(str(k) for k in stage["status_counts"]), stage["status_counts"]
    assert data["verdict"] == "reached_origin", data["verdict"]
    # 每连接多路复用：连接数 2，但请求数远大于 2
    assert stage["ok_total"] > 20, stage["ok_total"]


def test_http2_mode_reaches_agent():
    """确认 lease 里真的是 http2，而不是被悄悄降级成 http。"""
    init = write_init("h2b", {"conns": 1, "rps": 500, "duration": 2, "mode": "http2"})
    proc, data, out = ctl(init, "run-h2b", {"ATTACK_MOCK_H2": "1"})
    stage = data["stages"][0]
    assert stage["plan"]["modes"] == ["http2"], stage["plan"]


# --------------------------------------------------------------------------- #
# 2) read_mode=body 端到端
# --------------------------------------------------------------------------- #
def test_body_mode_end_to_end():
    stage = {"conns": 2, "rps": 200, "duration": 2}
    big = {"ATTACK_MOCK_BODY_SIZE": "8192"}
    init_h = write_init("bodyh", stage, runtime={"read_mode": "header"})
    _, data_h, _ = ctl(init_h, "run-body-h", big)
    init_b = write_init("bodyb", stage, runtime={"read_mode": "body"})
    _, data_b, _ = ctl(init_b, "run-body-b", big)

    req_h = max(1, data_h["stages"][0]["requests_total"])
    req_b = max(1, data_b["stages"][0]["requests_total"])
    per_h = data_h["bytes_total"] / req_h
    per_b = data_b["bytes_total"] / req_b
    assert per_b > per_h * 1.5, "body 模式该读到更多字节: %.0f vs %.0f" % (per_b, per_h)


# --------------------------------------------------------------------------- #
# 3) workers 下发
# --------------------------------------------------------------------------- #
def test_workers_propagated():
    init = write_init("wk", {"conns": 8, "rps": 400, "duration": 3},
                      runtime={"workers": 2})
    proc, data, out = ctl(init, "run-workers")
    assert proc.returncode == 0, proc.stderr[-500:]
    stage = data["stages"][0]
    assert stage["shards"] == 2, "分片数应为 2，实际 %s（stage=%s）" % (
        stage.get("shards"), stage.keys())
    assert data["shards"] == 2, data.get("shards")
    assert stage["ok_total"] > 0


def test_workers_single_default():
    init = write_init("w1", {"conns": 4, "rps": 200, "duration": 2})
    proc, data, out = ctl(init, "run-workers1")
    stage = data["stages"][0]
    assert stage["shards"] in (0, 1), stage.get("shards")


# --------------------------------------------------------------------------- #
# 4) TLS 档位贯通
# --------------------------------------------------------------------------- #
def test_tls_profile_recorded():
    init = write_init("tls", {"conns": 2, "rps": 200, "duration": 2},
                      runtime={"tls_profile": "chrome"})
    proc, data, out = ctl(init, "run-tls")
    assert proc.returncode == 0, proc.stderr[-500:]
    assert data["plan"]["runtime"]["tls_profile"] == "chrome", data["plan"]["runtime"]
    # 产物里能追溯到这次用的档位（审计/复盘需要）
    assert json.dumps(data["plan"], ensure_ascii=False).find("chrome") >= 0


# --------------------------------------------------------------------------- #
# 5) 预算与新指标共存
# --------------------------------------------------------------------------- #
def test_budget_with_new_metrics():
    init = write_init("b", {"conns": 6, "rps": 0, "duration": 20})
    cfg = json.load(open(init, encoding="utf-8"))
    cfg["budget"]["max_requests"] = 200
    json.dump(cfg, open(init, "w", encoding="utf-8"))
    proc, data, out = ctl(init, "run-budget-metrics")
    assert (data.get("stopped_reason") or "").startswith("budget"), data.get("stopped_reason")
    for key in ("status_counts", "verdict", "origin_reach_pct", "challenge_total", "p95_ms"):
        assert key in data, key
    assert data["budget"]["spent"]["requests"] <= 230, data["budget"]


if __name__ == "__main__":
    sys.exit(run([
        ("http2 end-to-end", test_http2_end_to_end),
        ("http2 mode in lease", test_http2_mode_reaches_agent),
        ("body mode end-to-end", test_body_mode_end_to_end),
        ("workers propagated", test_workers_propagated),
        ("workers default 1", test_workers_single_default),
        ("tls profile recorded", test_tls_profile_recorded),
        ("budget + new metrics", test_budget_with_new_metrics),
    ]))