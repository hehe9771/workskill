#!/usr/bin/env python3
"""unit：稳定性清扫——静默异常点必须有记录，run_all 拒绝未知目录。"""
import os
import subprocess
import sys
import tempfile
from contextlib import redirect_stderr
from io import StringIO
from unittest.mock import patch

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
import agent  # noqa: E402
from lib.core import pool  # noqa: E402


class FailingChannel(object):
    proc = None

    def write_line(self, _obj):
        raise RuntimeError("broken pipe")

    def close(self):
        pass


def test_stop_all_logs_write_failure():
    err = StringIO()
    with redirect_stderr(err):
        residue = pool.stop_all([("a1", FailingChannel())])
    assert residue == []
    assert "向 agent a1 发送 stop 失败" in err.getvalue(), err.getvalue()


def test_agent_probe_warns_once():
    agent._PROBE_WARNED.clear()
    err = StringIO()
    with redirect_stderr(err), \
            patch("builtins.open", side_effect=OSError("no proc")), \
            patch("os.listdir", side_effect=OSError("no proc")):
        assert agent.proc_stats() == (None, None)
        assert agent.proc_stats() == (None, None)
    assert err.getvalue().count("读取 /proc 失败") == 1, err.getvalue()


def test_run_all_rejects_unknown_dir():
    proc = subprocess.run([sys.executable, os.path.join(ATTACK, "tests", "run_all.py"),
                           "bogus"], capture_output=True, text=True,
                          encoding="utf-8", timeout=60)
    assert proc.returncode == 2, proc.returncode
    assert "未知套件目录" in (proc.stdout + proc.stderr)


def test_available_logs_oserror():
    from lib import scenarios
    missing = os.path.join(tempfile.gettempdir(), "attack-no-such-scenario-dir")
    err = StringIO()
    with redirect_stderr(err):
        assert scenarios._available(missing) == []
    assert "无法读取场景目录" in err.getvalue(), err.getvalue()


if __name__ == "__main__":
    sys.exit(run([
        ("stop_all 写失败留痕", test_stop_all_logs_write_failure),
        ("agent 探针只吼一次", test_agent_probe_warns_once),
        ("run_all 拒绝未知目录", test_run_all_rejects_unknown_dir),
        ("场景目录读取失败留痕", test_available_logs_oserror),
    ]))
