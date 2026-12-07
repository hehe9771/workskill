#!/usr/bin/env python3
"""mock 套件 2：9 种打击原语在内存网络上的完整行为（零 socket 出网）。"""
import asyncio
import json
import os
import sys
import types

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import engine, mocknet  # noqa: E402

mocknet.install()

PATHS = ["/api/a?x=1", "/api/b"]


def drive(mode, conns=5, seconds=0.6, opts=None):
    target = engine.Target(mocknet.MOCK_HOST, 8443, tls=False, path="/")
    o = {"paths": PATHS, "read_mode": "header"}
    o.update(opts or {})
    ctx = engine.Ctx(target, mode, o)
    if mode in engine.TLS_MODES:
        ctx.ssl_ctx = engine.make_ssl_ctx(insecure=True)
    mocknet.reset()
    loop = asyncio.new_event_loop()
    try:
        loop.run_until_complete(engine.run_modes(ctx, mode, conns, stop_after=seconds))
    finally:
        loop.close()
    return ctx, mocknet.stats(), mocknet.requests()


# --------------------------------------------------------------------------- #
def test_http_flood():
    ctx, st, reqs = drive("http")
    assert st["requests"] > 20, st
    assert st["conns"] >= 1
    assert all(r["method"] == "GET" for r in reqs)
    assert all(r["path"] in PATHS for r in reqs), reqs[0]["path"]
    assert ctx.stats.ok > 0


def test_http_post_body():
    target_path = PATHS[0]
    ctx = None
    _, st, reqs = drive("http", conns=3, seconds=0.4)
    # 用 POST 再打一遍
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/", method="POST")
    o = {"paths": PATHS}
    ctx = engine.Ctx(t, "http", o)
    mocknet.reset()
    loop = asyncio.new_event_loop()
    loop.run_until_complete(engine.run_modes(ctx, "http", 3, stop_after=0.4))
    loop.close()
    posts = [r for r in mocknet.requests() if r["method"] == "POST"]
    assert posts, "没有 POST 请求"
    body = posts[0]["body"]
    assert body.startswith(b"{") and b"nonce" in body, body
    assert int(posts[0]["headers"]["content-length"]) == len(body)


def test_cachebypass_randomizes():
    _, st, reqs = drive("cachebypass", conns=4, seconds=0.5)
    assert reqs
    assert all("_=" in r["path"] for r in reqs), reqs[0]["path"]
    assert all(r["headers"].get("cache-control", "").startswith("no-cache") for r in reqs)
    distinct = {r["path"] for r in reqs}
    assert len(distinct) == len(reqs), "随机 query 应该每次都不同"


def test_spoof_xff_headers():
    _, _, reqs = drive("http", conns=2, seconds=0.3, opts={"spoof_xff": True})
    assert reqs
    h = reqs[0]["headers"]
    assert "x-forwarded-for" in h and "x-real-ip" in h, h


def test_pipeline_sends_multiple():
    _, st, reqs = drive("http", conns=2, seconds=0.4, opts={"pipeline": 3})
    assert st["requests"] >= 6
    first_conn = reqs[:3]
    assert len(first_conn) == 3


def test_range_header():
    _, _, reqs = drive("range", conns=2, seconds=0.4, opts={"range_count": 10})
    assert reqs
    rng = reqs[0]["headers"].get("range", "")
    assert rng.startswith("bytes=") and rng.count(",") == 9, rng


def test_slowloris_holds_without_requests():
    ctx, st, reqs = drive("slowloris", conns=3, seconds=0.4)
    assert st["conns"] >= 3, st
    assert st["requests"] == 0, "慢速头不应产生完整请求"
    assert ctx.stats.ok >= 3


def test_slowpost_holds_without_full_body():
    ctx, st, reqs = drive("slowpost", conns=3, seconds=0.4)
    assert st["conns"] >= 3
    assert st["requests"] == 0


def test_connhold():
    ctx, st, reqs = drive("connhold", conns=3, seconds=0.4)
    assert st["conns"] >= 3
    assert st["requests"] == 0
    assert ctx.stats.ok >= 3


def test_tlshs_handshake_only():
    ctx, st, reqs = drive("tlshs", conns=3, seconds=0.4)
    assert st["conns"] >= 3, st
    assert st["requests"] == 0, "握手模式不应发应用层数据"


def test_udp_flood():
    ctx, st, reqs = drive("udp", conns=2, seconds=0.3, opts={"payload_size": 64})
    assert st["udp_packets"] > 10, st
    assert st["bytes_out"] >= st["udp_packets"] * 64


def test_syn_flood_with_fake_socket():
    """syn 需要 raw socket：用假 socket 模块验证封包构造与计数，不碰内核。"""
    sent = {"n": 0, "bytes": 0}

    class FakeSock(object):
        def __init__(self, *a, **k):
            pass

        def setsockopt(self, *a):
            pass

        def sendto(self, pkt, addr):
            sent["n"] += 1
            sent["bytes"] += len(pkt)
            return len(pkt)

        def close(self):
            pass

    real = engine.socket
    engine.socket = types.SimpleNamespace(
        socket=lambda *a, **k: FakeSock(), gethostbyname=lambda h: mocknet.MOCK_IP,
        inet_aton=real.inet_aton, IPPROTO_TCP=real.IPPROTO_TCP,
        IP_HDRINCL=real.IP_HDRINCL, IPPROTO_IP=real.IPPROTO_IP,
        AF_INET=real.AF_INET, SOCK_RAW=real.SOCK_RAW)
    try:
        stats = engine.Stats()
        n = engine.syn_flood_blocking(mocknet.MOCK_HOST, 80, 0.05, stats)
    finally:
        engine.socket = real
    assert n > 0 and sent["n"] == n
    assert stats.ok == n


def test_request_cap_precise():
    ctx, st, _ = drive("http", conns=4, seconds=1.5, opts={"paths": PATHS})
    # 第二轮：带精确预算上限
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
    ctx = engine.Ctx(t, "http", {"paths": PATHS})
    ctx.request_cap = 20
    mocknet.reset()
    loop = asyncio.new_event_loop()
    loop.run_until_complete(engine.run_modes(ctx, "http", 4, stop_after=1.0))
    loop.close()
    assert ctx.sent == 20, "预算必须精确到条：sent=%d" % ctx.sent
    assert mocknet.stats()["requests"] == 20


def test_byte_cap():
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
    ctx = engine.Ctx(t, "http", {"paths": PATHS})
    ctx.byte_cap = 600
    mocknet.reset()
    loop = asyncio.new_event_loop()
    loop.run_until_complete(engine.run_modes(ctx, "http", 2, stop_after=1.0))
    loop.close()
    assert ctx.out_bytes >= 600
    assert ctx.out_bytes < 1000, "出向字节应在触线后立刻停"


def test_shed_idle_closes_connections():
    t = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
    ctx = engine.Ctx(t, "http", {"paths": PATHS})
    mocknet.reset()

    async def go():
        ctx.stop = asyncio.Event()
        task = asyncio.ensure_future(engine.mode_http(ctx, 0))
        await asyncio.sleep(0.2)
        closed = engine.shed_idle(ctx, 1)
        ctx.stop.set()
        task.cancel()
        await asyncio.gather(task, return_exceptions=True)
        return closed

    loop = asyncio.new_event_loop()
    closed = loop.run_until_complete(go())
    loop.close()
    assert closed == 1 and ctx.shed_count == 1
    assert mocknet.stats()["closed"] >= 1


def test_no_real_socket_used():
    _, st, _ = drive("http", conns=2, seconds=0.3)
    assert st["blocked"] == [], "mock 模式下不应该有任何被拦的真实连接尝试"


if __name__ == "__main__":
    sys.exit(run([
        ("http flood", test_http_flood),
        ("http post body", test_http_post_body),
        ("cachebypass random", test_cachebypass_randomizes),
        ("spoof xff", test_spoof_xff_headers),
        ("pipeline", test_pipeline_sends_multiple),
        ("range header", test_range_header),
        ("slowloris", test_slowloris_holds_without_requests),
        ("slowpost", test_slowpost_holds_without_full_body),
        ("connhold", test_connhold),
        ("tlshs", test_tlshs_handshake_only),
        ("udp", test_udp_flood),
        ("syn (fake socket)", test_syn_flood_with_fake_socket),
        ("request cap", test_request_cap_precise),
        ("byte cap", test_byte_cap),
        ("shed idle", test_shed_idle_closes_connections),
        ("zero real socket", test_no_real_socket_used),
    ]))