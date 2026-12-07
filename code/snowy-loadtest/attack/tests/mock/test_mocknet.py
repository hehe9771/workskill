#!/usr/bin/env python3
"""mock 套件 1：网络替身自身的行为 + 「零出网」保证。"""
import asyncio
import os
import socket
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import expect_raises, run  # noqa: E402
from lib import mocknet  # noqa: E402


def test_install_idempotent():
    mocknet.install()
    mocknet.install()
    assert asyncio.open_connection is mocknet._fake_open_connection


def test_roundtrip_request_parsed():
    mocknet.install()
    mocknet.reset()

    async def go():
        reader, writer = await asyncio.open_connection(mocknet.MOCK_HOST, 8443)
        writer.write(b"GET /api/x?y=1 HTTP/1.1\r\nHost: mock-target.invalid\r\n\r\n")
        await writer.drain()
        data = await reader.read(4096)
        assert data.startswith(b"HTTP/1.1 200"), data
        return True

    assert asyncio.new_event_loop().run_until_complete(go())
    rows = mocknet.requests()
    assert len(rows) == 1 and rows[0]["path"] == "/api/x?y=1", rows
    assert rows[0]["host"] == mocknet.MOCK_HOST
    assert mocknet.stats()["conns"] == 1


def test_post_body_parsed():
    mocknet.reset()

    async def go():
        reader, writer = await asyncio.open_connection(mocknet.MOCK_HOST, 8443)
        body = b'{"a":1}'
        writer.write(b"POST /p HTTP/1.1\r\nContent-Length: %d\r\n\r\n%s" % (len(body), body))
        await writer.drain()
        await reader.read(64)

    asyncio.new_event_loop().run_until_complete(go())
    rows = mocknet.requests()
    assert rows and rows[0]["method"] == "POST" and rows[0]["body"] == b'{"a":1}', rows


def test_dns_is_fake_and_blocked():
    assert socket.gethostbyname(mocknet.MOCK_HOST) == mocknet.MOCK_IP
    expect_raises(OSError, lambda: socket.gethostbyname("www.baidu.com"), "禁止解析")


def test_real_connect_blocked():
    s = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    try:
        expect_raises(RuntimeError, lambda: s.connect(("198.51.100.7", 80)), "禁止真实连接")
    finally:
        s.close()
    assert any(kind == "connect" for kind, _ in mocknet.stats()["blocked"])


def test_sendto_counted_not_sent():
    """UDP/raw 的 sendto 只计数不发送；raw socket 需要 root，改用 DGRAM 验证同一拦截点。"""
    before = mocknet.stats()["udp_packets"]
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.sendto(b"x" * 40, ("203.0.113.99", 53))   # 真实公网地址：必须被拦成计数
    finally:
        s.close()
    assert mocknet.stats()["udp_packets"] == before + 1


def test_raw_family_counter():
    class FakeRaw(object):
        family = socket.SOCK_RAW
        type = socket.SOCK_RAW

    before = mocknet.stats()["raw_packets"]
    mocknet._fake_sendto(FakeRaw(), b"pkt")
    assert mocknet.stats()["raw_packets"] == before + 1


def test_udp_endpoint_fake():
    mocknet.reset()

    async def go():
        loop = asyncio.get_event_loop()
        transport, _proto = await loop.create_datagram_endpoint(
            asyncio.DatagramProtocol, remote_addr=(mocknet.MOCK_HOST, 53))
        transport.sendto(b"payload")
        transport.close()

    loop = asyncio.new_event_loop()
    loop.run_until_complete(go())
    loop.close()
    assert mocknet.stats()["udp_packets"] == 1


def test_custom_response():
    mocknet.reset()
    mocknet.response_for("/fail", body=b'{"code":500}', status=500)

    async def go():
        reader, writer = await asyncio.open_connection(mocknet.MOCK_HOST, 8443)
        writer.write(b"GET /fail HTTP/1.1\r\n\r\n")
        await writer.drain()
        return await reader.read(200)

    data = asyncio.new_event_loop().run_until_complete(go())
    assert b"500" in data, data


def test_stats_reset():
    mocknet.reset()
    assert mocknet.stats()["requests"] == 0


if __name__ == "__main__":
    sys.exit(run([
        ("install idempotent", test_install_idempotent),
        ("roundtrip parsed", test_roundtrip_request_parsed),
        ("post body parsed", test_post_body_parsed),
        ("dns fake + blocked", test_dns_is_fake_and_blocked),
        ("real connect blocked", test_real_connect_blocked),
        ("sendto counted", test_sendto_counted_not_sent),
        ("raw family counter", test_raw_family_counter),
        ("udp endpoint fake", test_udp_endpoint_fake),
        ("custom response", test_custom_response),
        ("stats reset", test_stats_reset),
    ]))