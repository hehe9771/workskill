#!/usr/bin/env python3
"""mock：agent 池拉起/握手/停机无残留。"""
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402
from lib.core import pool  # noqa: E402

os.environ.setdefault("ATTACK_MOCK", "1")
mocknet.install()


def plan():
    return {"target": {"host": mocknet.MOCK_HOST, "port": 8443, "tls": False,
                       "method": "GET", "sni": mocknet.MOCK_HOST},
            "paths": ["/"], "runtime": {"workers": 1}}


def test_launch_and_stop_no_residue():
    sentinel = os.path.join(tempfile.gettempdir(), "attack-core-pool.stop")
    ch, hello = pool.launch({"id": "local", "kind": "local"}, plan(), sentinel)
    assert hello["type"] == "hello" and hello["v"] == pool.PROTOCOL_VERSION
    assert pool.stop_all([("local", ch)]) == []


class _FakeChannel(object):
    """假通道：write_line 必炸（agent 已退出），close 空操作，proc 常驻不退出。"""

    def __init__(self, proc):
        self.proc = proc

    def write_line(self, _payload):
        raise RuntimeError("agent 已退出，写不进去")

    def close(self):
        return None


def test_stop_all_reports_residue():
    """退出码 4 的机制：stop 后进程仍存活 → stop_all 返回其 id。"""
    proc = subprocess.Popen([sys.executable, "-c", "import time; time.sleep(60)"])
    try:
        assert pool.stop_all([("x", _FakeChannel(proc))]) == ["x"]
    finally:
        proc.kill()
        proc.wait()


if __name__ == "__main__":
    sys.exit(run([
        ("launch and stop", test_launch_and_stop_no_residue),
        ("stop all reports residue", test_stop_all_reports_residue),
    ]))