#!/usr/bin/env python3
"""attack/lib/core/pool.py — agent 池：拉起、握手、停机。

agent_argv / launch 自 controller.py 原样搬迁（v1 行为不变）；
stop_all 收拢 controller 收尾：广播 stop → 关闭通道 → 等进程退出 → 报残留。
"""
import os
import sys
import time

from lib import transport

PROTOCOL_VERSION = 1

ATTACK_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
AGENT_PATH = os.path.join(ATTACK_ROOT, "agent.py")


def agent_argv(plan, spec, sentinel):
    allow = ["%s:%d" % (plan["target"]["host"], plan["target"]["port"])]
    argv = ["--stdio", "--i-own-target", "--sentinel", sentinel]
    workers = int((plan.get("runtime") or {}).get("workers") or 1)
    if workers > 1:
        # 多进程分片：必须显式下发给 agent，否则 init.json 里的配置等于没写
        argv += ["--workers", str(workers)]
    for a in allow:
        argv += ["--allow", a]
    return argv


def launch(spec, plan, sentinel, python=None):
    argv = [python or spec.get("python") or sys.executable, AGENT_PATH]
    argv += agent_argv(plan, spec, sentinel)
    ch = transport.open_channel(spec, argv, cwd=ATTACK_ROOT)
    hello = ch.read_line(timeout=10.0)
    if not hello or hello.get("type") != "hello":
        ch.close()
        raise RuntimeError("agent %s 未回 hello: %r" % (spec.get("id"), hello))
    if int(hello.get("v") or 0) != PROTOCOL_VERSION:
        ch.close()
        raise RuntimeError("协议版本不符: agent=%s controller=%s"
                           % (hello.get("v"), PROTOCOL_VERSION))
    return ch, hello


def stop_all(channels, reason="teardown"):
    """广播 stop 并关闭全部通道，返回仍存活的 agent id（无残留为空列表）。"""
    for _aid, ch in channels:
        try:
            ch.write_line({"v": PROTOCOL_VERSION, "type": "stop", "reason": reason})
        except Exception as exc:  # noqa: BLE001 - agent 已退出属正常，但必须留痕
            sys.stderr.write("[core] 向 agent %s 发送 stop 失败: %s\n" % (_aid, exc))
        ch.close()
    residue = []
    for aid, ch in channels:
        proc = getattr(ch, "proc", None)
        if proc is None:
            continue
        deadline = time.time() + 5.0
        while proc.poll() is None and time.time() < deadline:
            time.sleep(0.05)
        if proc.poll() is None:
            residue.append(aid)
    return residue