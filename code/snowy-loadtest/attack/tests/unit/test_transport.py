#!/usr/bin/env python3
"""Task 7 单测：传输层（本地通道；SSH 通道需要真机，这里只校验构造错误路径）。"""
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import transport  # noqa: E402

PY = sys.executable

ECHO = [PY, "-u", "-c",
        "import sys\n"
        "for line in sys.stdin:\n"
        "    sys.stdout.write(line)\n"
        "    sys.stdout.flush()\n"]

SILENT = [PY, "-u", "-c", "import time\ntime.sleep(30)\n"]

BAD = [PY, "-u", "-c",
       "import sys\n"
       "sys.stdout.write('this is not json\\n')\n"
       "sys.stdout.flush()\n"
       "import time\ntime.sleep(30)\n"]


def test_roundtrip():
    ch = transport.open_channel({"kind": "local"}, ECHO)
    try:
        ch.write_line({"v": 1, "type": "hello", "x": "中文"})
        msg = ch.read_line(timeout=5)
        assert msg == {"v": 1, "type": "hello", "x": "中文"}, msg
    finally:
        ch.close()


def test_timeout_returns_none():
    ch = transport.open_channel({"kind": "local"}, SILENT)
    try:
        t0 = time.time()
        assert ch.read_line(timeout=0.3) is None
        assert time.time() - t0 < 2.0
        assert ch.eof is False
    finally:
        ch.close()


def test_bad_json_raises_frame_error():
    ch = transport.open_channel({"kind": "local"}, BAD)
    try:
        expect_raises(transport.FrameError, lambda: ch.read_line(timeout=5))
    finally:
        ch.close()


def test_close_terminates_child():
    ch = transport.open_channel({"kind": "local"}, SILENT)
    proc = ch.proc
    assert proc.poll() is None
    ch.close()
    deadline = time.time() + 3
    while time.time() < deadline and proc.poll() is None:
        time.sleep(0.05)
    assert proc.poll() is not None, "子进程未在 3 秒内退出"


def test_write_after_eof_raises():
    ch = transport.open_channel({"kind": "local"}, SILENT)
    ch.close()
    expect_raises(IOError, lambda: ch.write_line({"a": 1}))


def test_eof_sets_flag():
    ch = transport.open_channel(
        {"kind": "local"},
        [PY, "-u", "-c", "print('{\"v\":1,\"type\":\"bye\"}')\n"])
    first = ch.read_line(timeout=5)
    assert first == {"v": 1, "type": "bye"}, first
    assert ch.read_line(timeout=2) is None
    assert ch.eof is True


def test_oversize_line_rejected():
    ch = transport.open_channel({"kind": "local"}, ECHO)
    try:
        big = {"blob": "x" * (transport.MAX_LINE_BYTES + 10)}
        expect_raises(transport.FrameError, lambda: ch.write_line(big))
    finally:
        ch.close()


if __name__ == "__main__":
    sys.exit(run([
        ("roundtrip", test_roundtrip),
        ("timeout", test_timeout_returns_none),
        ("bad json", test_bad_json_raises_frame_error),
        ("close kills child", test_close_terminates_child),
        ("write after eof", test_write_after_eof_raises),
        ("eof flag", test_eof_sets_flag),
        ("oversize line", test_oversize_line_rejected),
    ]))