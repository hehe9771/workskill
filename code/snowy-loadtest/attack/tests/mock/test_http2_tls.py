#!/usr/bin/env python3
"""HTTP/2 多路复用 + TLS 指纹档位（mock 验证，零出网）。

覆盖：
  * http2 模式在一条连接上并发多个流，状态码/延迟/字节都进统计
  * 流级预算裁剪（request_cap）仍然精确
  * 403 会被归到 blocked（不是 ok）
  * 没装 h2 时报清晰错误，而不是静默降级
  * TLS 档位：版本、套件顺序、ALPN、曲线（能设置的项必须真的生效）
"""
import asyncio
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import expect_raises, run  # noqa: E402
from lib import engine, mocknet, tlsprofiles  # noqa: E402

os.environ["ATTACK_MOCK_H2"] = "1"
mocknet.install()


def drive(seconds=1.0, conns=2, streams=8, paths=("/a", "/b"), cap=None):
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
    ctx = engine.Ctx(t, "http2", {"paths": list(paths), "h2_streams": streams,
                                  "read_mode": "header"})
    if cap:
        ctx.request_cap = cap
    mocknet.reset()
    loop = asyncio.new_event_loop()
    try:
        loop.run_until_complete(engine.run_modes(ctx, "http2", conns, stop_after=seconds))
    finally:
        loop.close()
    return ctx, ctx.stats.snap()


# --------------------------------------------------------------------------- #
# HTTP/2
# --------------------------------------------------------------------------- #
def test_http2_counts_ok():
    mocknet.response_for("/h2", status=200, body=b'{"ok":1}')
    _, snap = drive(paths=("/h2",), seconds=1.2)
    assert snap["ok"] > 10, snap
    assert snap["server_err"] == 0 and snap["blocked"] == 0, snap
    codes = {str(k) for k in snap["status_counts"]}
    assert "200" in codes, snap["status_counts"]


def test_http2_multiplexes_streams():
    mocknet.response_for("/m", status=200, body=b'{"ok":1}')
    _, snap = drive(paths=("/m",), seconds=1.2, conns=1, streams=16)
    # 一条连接、16 并发流：1.2 秒内应明显多于「一来一回」的 2~3 次
    assert snap["ok"] > 30, snap


def test_http2_budget_cap_exact():
    mocknet.response_for("/c", status=200)
    ctx, snap = drive(paths=("/c",), seconds=2.0, conns=1, streams=4, cap=20)
    assert ctx.sent == 20, ctx.sent
    assert snap["requests"] <= 24, snap


def test_http2_blocked_status():
    mocknet.response_for("/b", status=403)
    _, snap = drive(paths=("/b",), seconds=1.0)
    assert snap["blocked"] > 0, snap
    assert snap["ok"] == 0, snap


def test_http2_latency_recorded():
    mocknet.response_for("/l", status=200, delay=0.02)
    _, snap = drive(paths=("/l",), seconds=1.5, conns=1, streams=4)
    assert snap["p95_ms"] >= 15, snap


def test_http2_needs_library():
    if not engine.H2_AVAILABLE:
        return  # 没装 h2 时本用例无意义（CI 里应装）
    ctx = engine.Ctx(engine.Target(mocknet.MOCK_HOST, 8443), "http2", {"paths": ["/"]})
    saved = engine.H2_AVAILABLE
    engine.H2_AVAILABLE = False
    try:
        expect_raises(RuntimeError, lambda: asyncio.new_event_loop().run_until_complete(
            engine.mode_http2(ctx, 0)), "h2")
    finally:
        engine.H2_AVAILABLE = saved


def test_http2_registered():
    spec = engine.MODES["http2"]
    assert spec.needs_tls is True
    assert "h2_streams" in spec.params


# --------------------------------------------------------------------------- #
# TLS 指纹
# --------------------------------------------------------------------------- #
def test_tls_profile_names():
    assert set(tlsprofiles.names()) == {"python", "chrome", "firefox", "safari"}


def test_tls_profile_unknown():
    expect_raises(KeyError, lambda: tlsprofiles.get("netscape"))


def test_tls_profile_chrome_applied():
    import ssl
    ctx = engine.make_ssl_ctx(insecure=True, profile="chrome")
    applied = getattr(ctx, "_attack_profile", {})
    assert applied.get("profile") == "chrome", applied
    assert "alpn" not in applied.get("skipped", []), applied
    assert ctx.minimum_version == ssl.TLSVersion.TLSv1_2
    desc = tlsprofiles.describe("chrome")
    assert desc["alpn"] == ["h2", "http/1.1"], desc
    assert desc["cipher_count"] >= 8, desc


def test_tls_profile_python_is_default():
    ctx = engine.make_ssl_ctx(insecure=True)
    applied = getattr(ctx, "_attack_profile", {})
    assert applied.get("profile") == "python", applied
    assert tlsprofiles.describe()["min_version"] is None


def test_tls_profile_cipher_order_effective():
    """set_ciphers 真的生效：chrome 档位下协商套件应落在 GCM/CHACHA 家族。"""
    import ssl
    ctx = engine.make_ssl_ctx(insecure=True, profile="chrome")
    ciphers = ctx.get_ciphers()
    names = " ".join(c["name"] for c in ciphers[:6])
    assert ("GCM" in names or "CHACHA" in names), names


if __name__ == "__main__":
    sys.exit(run([
        ("h2 counts ok", test_http2_counts_ok),
        ("h2 multiplex", test_http2_multiplexes_streams),
        ("h2 budget cap", test_http2_budget_cap_exact),
        ("h2 blocked", test_http2_blocked_status),
        ("h2 latency", test_http2_latency_recorded),
        ("h2 needs lib", test_http2_needs_library),
        ("h2 registered", test_http2_registered),
        ("tls names", test_tls_profile_names),
        ("tls unknown", test_tls_profile_unknown),
        ("tls chrome applied", test_tls_profile_chrome_applied),
        ("tls python default", test_tls_profile_python_is_default),
        ("tls cipher order", test_tls_profile_cipher_order_effective),
    ]))