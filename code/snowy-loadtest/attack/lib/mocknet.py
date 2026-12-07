#!/usr/bin/env python3
"""attack/lib/mocknet.py — 网络替身：让整套框架在「零出网」的条件下被完整验证。

启用方式：环境变量 `ATTACK_MOCK=1`（agent/controller 启动时自己装），
或在测试里显式 `mocknet.install()`。

装了什么：
  * `asyncio.open_connection` → 内存连接（HTTP/1.1 应答由 MockWriter 自己生成）
  * `socket.getaddrinfo` / `socket.gethostbyname` → 固定返回文档保留地址 203.0.113.10，不查 DNS
  * `socket.socket.connect` → 直接抛错（任何真实连接都会立刻炸，不会静默出网）
  * `socket.socket.sendto` → 只计数不发送（UDP / raw SYN 都落在这里）
  * `loop.create_datagram_endpoint` → 假 transport

目标名统一用 `mock-target.invalid`（RFC 2606 保留域名，永不解析）。
"""
import asyncio
import socket

MOCK_IP = "203.0.113.10"          # RFC 5737 TEST-NET-3，不可路由
MOCK_HOST = "mock-target.invalid"  # RFC 2606 保留域名

STATE = {
    "requests": [],        # [{"method","path","headers","body","host","port"}]
    "conns": 0,
    "closed": 0,
    "udp_packets": 0,
    "raw_packets": 0,
    "bytes_out": 0,
    "blocked": [],         # 被拦下的真实连接尝试
}

_installed = False
_responses = {}
_H2_MODE = False

try:                       # 有 h2 就能在内存里模拟 HTTP/2 服务端
    import h2.connection as _h2c
    import h2.config as _h2cfg
    import h2.events as _h2ev
    _HAS_H2 = True
except ImportError:
    _HAS_H2 = False


def reset():
    STATE["requests"] = []
    STATE["conns"] = 0
    STATE["closed"] = 0
    STATE["udp_packets"] = 0
    STATE["raw_packets"] = 0
    STATE["bytes_out"] = 0
    STATE["blocked"] = []


def stats():
    return {
        "requests": len(STATE["requests"]),
        "conns": STATE["conns"],
        "closed": STATE["closed"],
        "udp_packets": STATE["udp_packets"],
        "raw_packets": STATE["raw_packets"],
        "bytes_out": STATE["bytes_out"],
        "blocked": list(STATE["blocked"]),
    }


def requests():
    return list(STATE["requests"])


def response_for(path_prefix, body=b'{"code":200}', status=200, delay=0.0,
                 headers=None):
    """给某个路径前缀预置应答（状态码 / 响应体 / 延迟 / 额外响应头，用于模拟 WAF 挑战页）。"""
    _responses[path_prefix] = (status, body, delay, dict(headers or {}))


# --------------------------------------------------------------------------- #
# 假连接
# --------------------------------------------------------------------------- #
class MockReader(object):
    def __init__(self):
        self._buf = b""
        self._eof = False
        self._delay = 0.0

    def feed(self, data, delay=0.0):
        self._buf += data
        self._delay = max(self._delay, delay)

    async def read(self, n=-1):
        if self._delay:
            delay, self._delay = self._delay, 0.0
            await asyncio.sleep(delay)
        if not self._buf:
            # 给事件循环一个让出点，避免「永不挂起」把采样/定时器饿死
            await asyncio.sleep(0)
            return b""
        if n is None or n < 0:
            out, self._buf = self._buf, b""
            return out
        out, self._buf = self._buf[:n], self._buf[n:]
        return out

    async def readline(self):
        return await self.read(-1)


def _pick_response(path):
    status, payload, delay, extra = 200, b'{"code":200}', 0.0, {}
    for prefix, spec in _responses.items():
        if path.startswith(prefix):
            status, payload = spec[0], spec[1]
            delay = spec[2] if len(spec) > 2 else 0.0
            extra = spec[3] if len(spec) > 3 else {}
            break
    return status, payload, delay, extra


class _H2Shim(object):
    """内存里的 HTTP/2 服务端：解析客户端帧，回 200 + 小正文。"""

    def __init__(self, writer):
        self.writer = writer
        self._delay = 0.0
        self.conn = _h2c.H2Connection(config=_h2cfg.H2Configuration(
            client_side=False, header_encoding="utf-8"))
        self.conn.initiate_connection()
        self._flush()

    def _flush(self):
        out = self.conn.data_to_send()
        if out:
            self.writer.reader.feed(out, self._delay)

    def feed(self, data):
        events = self.conn.receive_data(data)
        for ev in events:
            if isinstance(ev, _h2ev.RequestReceived):
                headers = dict(ev.headers)
                path = headers.get(":path") or "/"
                status, payload, _delay, _extra = _pick_response(path)
                self._delay = _delay
                self.conn.send_headers(ev.stream_id, [
                    (":status", str(status)),
                    ("content-type", "application/json"),
                    ("content-length", str(len(payload))),
                ])
                if payload:
                    self.conn.send_data(ev.stream_id, payload, end_stream=True)
                else:
                    self.conn.end_stream(ev.stream_id)
            elif isinstance(ev, _h2ev.DataReceived):
                self.conn.acknowledge_received_data(ev.flow_controlled_length, ev.stream_id)
        self._flush()


class MockWriter(object):
    def __init__(self, host, port, reader):
        self.host = host
        self.port = port
        self.reader = reader
        self.closed = False
        self._buf = b""
        self.bytes_out = 0

    # ---- 解析请求 --------------------------------------------------------- #
    def write(self, data):
        if self.closed:
            raise ConnectionResetError("mock 连接已关闭")
        if _H2_MODE and _HAS_H2:
            if getattr(self, "_h2", None) is None:
                self._h2 = _H2Shim(self)
            self.bytes_out += len(data)
            STATE["bytes_out"] += len(data)
            self._h2.feed(data)
            return
        self._buf += data
        self.bytes_out += len(data)
        STATE["bytes_out"] += len(data)
        self._parse()

    def _parse(self):
        while b"\r\n\r\n" in self._buf:
            head, rest = self._buf.split(b"\r\n\r\n", 1)
            lines = head.decode("latin-1").split("\r\n")
            try:
                method, path, _ver = lines[0].split(" ", 2)
            except ValueError:
                self._buf = rest
                continue
            headers = {}
            for line in lines[1:]:
                if ":" in line:
                    k, v = line.split(":", 1)
                    headers[k.strip().lower()] = v.strip()
            length = int(headers.get("content-length") or 0)
            if len(rest) < length:
                self._buf = head + b"\r\n\r\n" + rest
                return
            body, self._buf = rest[:length], rest[length:]
            STATE["requests"].append({
                "method": method, "path": path, "headers": headers,
                "body": body, "host": self.host, "port": self.port,
            })
            status, payload, delay, extra = 200, b'{"code":200}', 0.0, {}
            for prefix, spec in _responses.items():
                if path.startswith(prefix):
                    status, payload = spec[0], spec[1]
                    delay = spec[2] if len(spec) > 2 else 0.0
                    extra = spec[3] if len(spec) > 3 else {}
                    break
            hdrs = b"HTTP/1.1 %d X\r\nContent-Length: %d\r\nConnection: keep-alive\r\n" % (
                status, len(payload))
            for k, v in extra.items():
                hdrs += ("%s: %s\r\n" % (k, v)).encode()
            self.reader.feed(hdrs + b"\r\n" + payload, delay)

    # ---- 协程接口 --------------------------------------------------------- #
    async def drain(self):
        await asyncio.sleep(0)

    def close(self):
        if not self.closed:
            self.closed = True
            STATE["closed"] += 1

    async def wait_closed(self):
        self.close()

    def is_closing(self):
        return self.closed

    def get_extra_info(self, name, default=None):
        return {"peername": (self.host, self.port)}.get(name, default)


async def _fake_open_connection(host=None, port=None, **kwargs):
    import os
    if os.environ.get("ATTACK_MOCK_REFUSE") == "1":
        raise ConnectionRefusedError("mock 强制拒连（模拟目标不可达）")
    STATE["conns"] += 1
    reader = MockReader()
    writer = MockWriter(host, port, reader)
    return reader, writer


class _FakeDatagramTransport(object):
    def __init__(self, host, port):
        self.host = host
        self.port = port
        self.sent = 0
        self.closed = False

    def sendto(self, data, addr=None):
        self.sent += 1
        STATE["udp_packets"] += 1
        STATE["bytes_out"] += len(data)
        return len(data)

    def close(self):
        self.closed = True


def _fake_create_datagram_endpoint(self, protocol_factory=None, remote_addr=None, **kwargs):
    """挂在 EventLoop 类上，所以第一个参数是 loop 自己。"""
    host, port = (remote_addr or ("0.0.0.0", 0))[:2]

    async def _coro():
        return _FakeDatagramTransport(host, port), protocol_factory()
    return _coro()


# --------------------------------------------------------------------------- #
# socket 层拦截（任何漏网的真实出网立刻失败）
# --------------------------------------------------------------------------- #
_real_gethostbyname = socket.gethostbyname
_real_getaddrinfo = socket.getaddrinfo
_real_connect = socket.socket.connect
_real_sendto = socket.socket.sendto


def _fake_gethostbyname(host):
    if isinstance(host, str) and host in (MOCK_HOST, "localhost", MOCK_IP):
        return MOCK_IP
    if isinstance(host, str) and host.endswith(".invalid"):
        return MOCK_IP
    STATE["blocked"].append(("dns", host))
    raise OSError("mock 模式禁止解析真实域名: %s" % host)


def _fake_getaddrinfo(host, *a, **kw):
    if host in LOOPBACK:
        return _real_getaddrinfo(host, *a, **kw)
    if host in (MOCK_HOST, MOCK_IP):
        return [(socket.AF_INET, socket.SOCK_STREAM, 6, "", (MOCK_IP, 0))]
    if isinstance(host, str) and host.endswith(".invalid"):
        return [(socket.AF_INET, socket.SOCK_STREAM, 6, "", (MOCK_IP, 0))]
    STATE["blocked"].append(("getaddrinfo", host))
    raise OSError("mock 模式禁止解析真实域名: %s" % host)


LOOPBACK = ("127.0.0.1", "::1", "localhost", "0.0.0.0")


def _guard_connect(self, address):
    """只放行本机回环（asyncio 自管道用它，不是打击目标），其余一律拦下。"""
    host = address[0] if isinstance(address, tuple) else address
    if host in LOOPBACK:
        return _real_connect(self, address)
    STATE["blocked"].append(("connect", address))
    raise RuntimeError("mock 模式禁止真实连接: %r" % (address,))


def _fake_sendto(self, data, *args):
    # UDP / raw SYN 都走这里：只计数，不真的发出去
    try:
        family = self.family
    except Exception:  # noqa: BLE001
        family = None
    if family == socket.SOCK_RAW or getattr(self, "type", None) == socket.SOCK_RAW:
        STATE["raw_packets"] += 1
    else:
        STATE["udp_packets"] += 1
    STATE["bytes_out"] += len(data)
    return len(data)


def install():
    """装替身。幂等，可重复调用。"""
    global _installed
    if _installed:
        return STATE

    # 子进程（agent/controller）无法继承父进程里的 response_for 设置，
    # 用环境变量把「全站返回什么状态码 / 多大延迟」传下去。
    import os
    forced_status = os.environ.get("ATTACK_MOCK_STATUS")
    forced_delay = float(os.environ.get("ATTACK_MOCK_DELAY") or 0.0)
    if forced_status or forced_delay:
        response_for("", status=int(forced_status or 200), delay=forced_delay)
    global _H2_MODE
    if os.environ.get("ATTACK_MOCK_H2") == "1":
        _H2_MODE = True
    body_size = int(os.environ.get("ATTACK_MOCK_BODY_SIZE") or 0)
    if body_size:
        response_for("", status=200, body=b"x" * body_size, delay=forced_delay)
    if os.environ.get("ATTACK_MOCK_CHALLENGE") == "1":
        # 模拟 WAF 挑战页：状态码 200，但有挑战头 + 挑战内容
        response_for("", status=200,
                     body=b"<html><title>Just a moment...</title>"
                          b"<div id=\"cf-chl-widget\"></div></html>",
                     headers={"cf-mitigated": "challenge", "server": "cloudflare"},
                     delay=forced_delay)
    asyncio.open_connection = _fake_open_connection
    for cls_name in ("BaseEventLoop", "ProactorEventLoop", "SelectorEventLoop"):
        cls = getattr(asyncio, cls_name, None)
        if cls is not None and hasattr(cls, "create_datagram_endpoint"):
            setattr(cls, "create_datagram_endpoint", _fake_create_datagram_endpoint)
    socket.gethostbyname = _fake_gethostbyname
    socket.getaddrinfo = _fake_getaddrinfo
    socket.socket.connect = _guard_connect
    socket.socket.sendto = _fake_sendto
    _installed = True
    return STATE


def uninstall():
    global _installed
    if not _installed:
        return
    asyncio.open_connection = _REAL_OPEN_CONNECTION
    socket.gethostbyname = _real_gethostbyname
    socket.getaddrinfo = _real_getaddrinfo
    socket.socket.connect = _real_connect
    socket.socket.sendto = _real_sendto
    _installed = False


_REAL_OPEN_CONNECTION = asyncio.open_connection


def maybe_install_from_env():
    import os
    if os.environ.get("ATTACK_MOCK") == "1":
        install()
        return True
    return False