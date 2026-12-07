#!/usr/bin/env python3
"""Task 1 单测：init.json 先验校验。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import schema  # noqa: E402


def test_unknown_key_warns_but_passes():
    warns = schema.validate({"target": {"host": "a"}, "typo_section": {}})
    assert any("typo_section" in w for w in warns), warns


def test_bad_type_raises_with_field():
    exc = expect_raises(schema.SchemaError,
                        lambda: schema.validate({"target": {"host": "a", "port": "abc"}}))
    assert "target.port" in " ".join(exc.fields), exc.fields


def test_stage_negative_duration_raises():
    cfg = {"profiles": {"p": {"stages": [{"conns": 10, "duration": -1}]}}}
    exc = expect_raises(schema.SchemaError, lambda: schema.validate(cfg))
    assert any("duration" in f for f in exc.fields), exc.fields


def test_valid_config_no_error():
    cfg = {"target": {"host": "127.0.0.1", "port": 8080}, "paths": ["/"],
           "budget": {"max_requests": 0, "max_bytes": 0},
           "window": {"start": "22:00", "end": "06:00", "tz": "Asia/Shanghai"},
           "agents": [{"id": "a1", "kind": "local"}]}
    assert schema.validate(cfg) == []


def test_window_bad_time():
    exc = expect_raises(schema.SchemaError,
                        lambda: schema.validate({"window": {"start": "25:00", "end": "06:00"}}))
    assert any("window.start" in f for f in exc.fields)


def test_agent_ssh_requires_host():
    exc = expect_raises(schema.SchemaError,
                        lambda: schema.validate({"agents": [{"id": "x", "kind": "ssh"}]}))
    assert any("host" in f for f in exc.fields)


def test_duplicate_agent_id():
    exc = expect_raises(schema.SchemaError, lambda: schema.validate(
        {"agents": [{"id": "a"}, {"id": "a"}]}))
    assert any("重复" in f for f in exc.fields)


def test_real_init_file_passes():
    path = os.path.join(ATTACK, "conf", "init.json")
    import json
    with open(path, "r", encoding="utf-8") as fh:
        cfg = json.load(fh)
    warns = schema.validate(cfg)
    assert isinstance(warns, list)


if __name__ == "__main__":
    sys.exit(run([
        ("unknown key warns", test_unknown_key_warns_but_passes),
        ("bad type raises", test_bad_type_raises_with_field),
        ("negative duration", test_stage_negative_duration_raises),
        ("valid config", test_valid_config_no_error),
        ("bad window", test_window_bad_time),
        ("ssh agent needs host", test_agent_ssh_requires_host),
        ("duplicate agent id", test_duplicate_agent_id),
        ("real init.json", test_real_init_file_passes),
    ]))