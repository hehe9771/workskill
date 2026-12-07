#!/usr/bin/env python3
"""Task 8 单测：agent 协议（hello / 拒 lease / 采样 / stop / EOF 自停 / 预算自停 / 资源停）。"""
import json
import os
import socket
import subprocess
import sys
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib import transport  # noqa: E402

from lib import mocknet  # noqa: E402

PY = sys.executable
AGENT = os.path.join(ATTACK, "agent.py")
ACK = "I_OWN_THIS_TARGET"
PORT = 8443


def spawn(allow=None, env=None):
    argv = [PY, AGENT, "--stdio", "--i-own-target",
            "--sentinel", os.path.join(ATTACK, "out", "selftest-agent.stop")]
    for a in (allow or ["%s:%d" % (mocknet.MOCK_HOST, PORT)]):
        argv += ["--allow", a]
    e = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")
    e.update(env or {})
    return transport.LocalChannel(argv, cwd=ATTACK, env=e)


def lease(conns=10, rps=0, duration=4, share=None, host=None, port=None, ack=ACK):
    return {
        "v": 1, "type": "lease", "stage_id": 1,
        "target": {"host": host or mocknet.MOCK_HOST, "port": port or PORT,
                   "tls": False, "path": "/", "method": "GET", "sni": ""},
        "conns": conns, "rps": rps, "duration": duration, "mode": "http",
        "paths": ["/"], "opts": {"read_mode": "header", "pipeline": 1},
        "budget_share": share or {}, "ack": ack,
        "sentinel": os.path.join(ATTACK, "out", "selftest-agent.stop"),
    }


def wait_for(ch, predicate, timeout=10.0):
    end = time.time() + timeout
    seen = []
    while time.time() < end:
        msg = ch.read_line(timeout=0.5)
        if msg is None:
            continue
        seen.append(msg)
        if predicate(msg):
            return msg, seen
    raise AssertionError("等待超时，已见: %s" % [m.get("type") for m in seen])


# --------------------------------------------------------------------------- #
def test_hello():
    ch = spawn()
    try:
        msg = ch.read_line(timeout=10)
        assert msg and msg["type"] == "hello", msg
        assert msg["v"] == 1 and "agent_version" in msg
        assert "has_proc" in msg
    finally:
        ch.close()


def test_reject_foreign_target():
    ch = spawn(allow=["other.invalid:80"])
    try:
        ch.read_line(timeout=10)  # hello
        ch.write_line(lease())
        msg = ch.read_line(timeout=10)
        assert msg["type"] == "ack" and msg["accepted"] is False, msg
        assert "白名单" in msg.get("reason", ""), msg
    finally:
        ch.close()


def test_reject_bad_ack():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        req = lease()
        req["ack"] = "wrong"
        ch.write_line(req)
        msg = ch.read_line(timeout=10)
        assert msg["accepted"] is False and "ack" in msg["reason"], msg
    finally:
        ch.close()


def test_accept_and_sample():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=10, rps=300, duration=4))
        ack = ch.read_line(timeout=10)
        assert ack["type"] == "ack" and ack["accepted"] is True, ack
        sample, _ = wait_for(ch, lambda m: m.get("type") == "sample", timeout=8)
        assert sample["ok"] >= 0 and "conns_open" in sample
    finally:
        ch.close()


def test_stop_ends_stage_but_agent_stays():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=5, rps=100, duration=20))
        ch.read_line(timeout=10)
        time.sleep(1.2)
        ch.write_line({"v": 1, "type": "stop", "reason": "test"})
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=10)
        assert done["reason"] in ("stop", "done"), done
        # 进程还活着，可以接下一个 lease
        assert ch.proc.poll() is None
        ch.write_line(lease(conns=5, rps=100, duration=2))
        ack2 = ch.read_line(timeout=10)
        assert ack2["type"] == "ack" and ack2["accepted"] is True, ack2
    finally:
        ch.close()


def test_eof_self_stop():
    """controller 消失（stdin EOF）→ agent 必须自己停并退出。"""
    ch = spawn()
    proc = ch.proc
    ch.read_line(timeout=10)
    ch.write_line(lease(conns=5, rps=100, duration=30))
    ch.read_line(timeout=10)
    time.sleep(1.0)
    t0 = time.time()
    proc.stdin.close()  # 模拟 SSH 通道断开
    deadline = time.time() + 5
    while time.time() < deadline and proc.poll() is None:
        time.sleep(0.05)
    assert proc.poll() is not None, "EOF 后 agent 未在 5 秒内退出"
    assert time.time() - t0 < 5
    ch.close()


def test_budget_share_self_stop():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=20, rps=0, duration=20,
                            share={"requests": 120, "bytes": None, "seconds": None}))
        ch.read_line(timeout=10)
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=15)
        assert done["reason"] == "budget", done
        assert 120 <= done["ok"] + done["err"] <= 120 * 1.15, done
    finally:
        ch.close()


def test_resource_guard_hard_stop():
    """用测试钩子伪造 FD 使用率 96%，agent 应停 stage 并报 fd。"""
    ch = spawn(env={"ATTACK_FAKE_FD": "960", "ATTACK_FAKE_FD_LIMIT": "1000"})
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=10, rps=100, duration=20))
        ch.read_line(timeout=10)
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=15)
        assert done["reason"] == "fd", done
    finally:
        ch.close()


def test_soft_shed_reported():
    """FD 75%（soft 70% / hard 90%）→ 只降载不停止，shed 计数 > 0。"""
    ch = spawn(env={"ATTACK_FAKE_FD": "750", "ATTACK_FAKE_FD_LIMIT": "1000"})
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=20, rps=400, duration=6))
        ch.read_line(timeout=10)
        msg, seen = wait_for(ch, lambda m: m.get("type") == "sample" and m.get("shed", 0) > 0,
                             timeout=12)
        assert msg["shed"] > 0, msg
    finally:
        ch.close()


if __name__ == "__main__":
    mocknet.install()
    rc = run([
        ("hello", test_hello),
        ("reject foreign target", test_reject_foreign_target),
        ("reject bad ack", test_reject_bad_ack),
        ("accept + sample", test_accept_and_sample),
        ("stop keeps agent alive", test_stop_ends_stage_but_agent_stays),
        ("eof self stop", test_eof_self_stop),
        ("budget share", test_budget_share_self_stop),
        ("resource hard stop", test_resource_guard_hard_stop),
        ("soft shed", test_soft_shed_reported),
    ])
    sys.exit(rc)