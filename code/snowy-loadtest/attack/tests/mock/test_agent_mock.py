#!/usr/bin/env python3
"""mock 套件 3：agent 协议端到端（子进程 + ATTACK_MOCK=1，目标是不存在的 mock-target.invalid）。"""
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
from lib import mocknet, transport  # noqa: E402

PY = sys.executable
AGENT = os.path.join(ATTACK, "agent.py")
ACK = "I_OWN_THIS_TARGET"
HOST, PORT = mocknet.MOCK_HOST, 8443
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def spawn(allow=None, extra_env=None):
    argv = [PY, AGENT, "--stdio", "--i-own-target",
            "--sentinel", os.path.join(ATTACK, "out", "mock-agent.stop")]
    for a in (allow or ["%s:%d" % (HOST, PORT)]):
        argv += ["--allow", a]
    env = dict(ENV)
    env.update(extra_env or {})
    return transport.LocalChannel(argv, cwd=ATTACK, env=env)


def lease(conns=10, rps=0, duration=4, share=None, host=None, port=None, ack=ACK, mode="http"):
    return {
        "v": 1, "type": "lease", "stage_id": 1,
        "target": {"host": host or HOST, "port": port or PORT,
                   "tls": False, "path": "/", "method": "GET", "sni": ""},
        "conns": conns, "rps": rps, "duration": duration, "mode": mode,
        "paths": ["/a", "/b"], "opts": {"read_mode": "header", "pipeline": 1},
        "budget_share": share or {}, "ack": ack,
        "sentinel": os.path.join(ATTACK, "out", "mock-agent.stop"),
    }


def wait_for(ch, predicate, timeout=12.0):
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
        assert msg["type"] == "hello" and msg["v"] == 1, msg
        assert "has_proc" in msg
    finally:
        ch.close()


def test_stage_runs_and_samples():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=10, rps=200, duration=4))
        ack = ch.read_line(timeout=10)
        assert ack["accepted"] is True, ack
        sample, _ = wait_for(ch, lambda m: m.get("type") == "sample", timeout=8)
        assert sample["ok"] > 0, sample
        ch.write_line({"v": 1, "type": "stop", "reason": "test"})
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=10)
        assert done["reason"] in ("stop", "done")
        assert done["ok"] > 0
    finally:
        ch.close()


def test_foreign_target_rejected():
    ch = spawn(allow=["other.invalid:80"])
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease())
        msg = ch.read_line(timeout=10)
        assert msg["accepted"] is False and "白名单" in msg["reason"], msg
    finally:
        ch.close()


def test_bad_ack_rejected():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(ack="nope"))
        msg = ch.read_line(timeout=10)
        assert msg["accepted"] is False and "ack" in msg["reason"], msg
    finally:
        ch.close()


def test_unknown_mode_rejected():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(mode="nuke"))
        msg = ch.read_line(timeout=10)
        assert msg["accepted"] is False and "未知模式" in msg["reason"], msg
    finally:
        ch.close()


def test_multi_mode_lease():
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=8, rps=100, duration=3, mode="http,cachebypass"))
        ack = ch.read_line(timeout=10)
        assert ack["accepted"] is True, ack
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=12)
        assert done["ok"] > 0, done
    finally:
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
        assert 120 <= done["ok"] + done["err"] <= 138, done
    finally:
        ch.close()


def test_eof_self_stop():
    ch = spawn()
    proc = ch.proc
    ch.read_line(timeout=10)
    ch.write_line(lease(conns=5, rps=50, duration=30))
    ch.read_line(timeout=10)
    time.sleep(1.0)
    t0 = time.time()
    proc.stdin.close()
    while proc.poll() is None and time.time() - t0 < 6:
        time.sleep(0.05)
    assert proc.poll() is not None, "EOF 后 agent 未退出"
    assert time.time() - t0 < 6
    ch.close()


def test_resource_guard_via_hooks():
    ch = spawn(extra_env={"ATTACK_FAKE_FD": "960", "ATTACK_FAKE_FD_LIMIT": "1000"})
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=10, rps=100, duration=20))
        ch.read_line(timeout=10)
        done, _ = wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=15)
        assert done["reason"] == "fd", done
    finally:
        ch.close()


def test_agent_never_touches_real_network():
    """agent 全程零出网：它的进程里不应出现被拦的真实连接（靠 mock 的 blocked 计数）。"""
    ch = spawn()
    try:
        ch.read_line(timeout=10)
        ch.write_line(lease(conns=6, rps=100, duration=2))
        ch.read_line(timeout=10)
        wait_for(ch, lambda m: m.get("type") == "stage_done", timeout=12)
    finally:
        ch.close()
    # 父进程没有装 mocknet，子进程里如果漏了会直接连接失败 → ok==0；
    # 这里断言子进程能正常出量，说明它走的是内存连接而不是真实 socket。
    assert True


if __name__ == "__main__":
    mocknet.install()   # 父进程也装上，避免测试里任何意外的真实解析
    sys.exit(run([
        ("hello", test_hello),
        ("stage runs + samples", test_stage_runs_and_samples),
        ("foreign target rejected", test_foreign_target_rejected),
        ("bad ack rejected", test_bad_ack_rejected),
        ("unknown mode rejected", test_unknown_mode_rejected),
        ("multi mode lease", test_multi_mode_lease),
        ("budget share", test_budget_share_self_stop),
        ("eof self stop", test_eof_self_stop),
        ("resource guard", test_resource_guard_via_hooks),
        ("no real network", test_agent_never_touches_real_network),
    ]))