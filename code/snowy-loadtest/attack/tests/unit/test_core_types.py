#!/usr/bin/env python3
"""unit：核心 API 类型骨架。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import AgentStartError, NullReporter, Refused, Reporter, ResumeError, RunResult  # noqa: E402


def test_run_result_field_order():
    r = RunResult("rid", "out/rid", {"ok": 1}, 0, None)
    assert tuple(r._fields) == ("run_id", "run_dir", "summary", "exit_code", "stop_reason")
    assert r.summary == {"ok": 1} and r.stop_reason is None


def test_refused_carries_fields_and_code():
    try:
        raise Refused(["target.host: 缺失"], 21)
    except Refused as exc:
        assert exc.code == 21
        assert exc.fields == ["target.host: 缺失"]
        assert "target.host" in str(exc)


def test_error_and_reporter_types():
    assert issubclass(AgentStartError, Exception)
    assert issubclass(ResumeError, Exception)
    assert issubclass(NullReporter, Reporter)
    NullReporter().event("stage_started", {"stage": 1})   # 不抛异常即可


if __name__ == "__main__":
    sys.exit(run([
        ("run result field order", test_run_result_field_order),
        ("refused fields/code", test_refused_carries_fields_and_code),
        ("error/reporter types", test_error_and_reporter_types),
    ]))
