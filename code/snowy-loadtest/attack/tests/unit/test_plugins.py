#!/usr/bin/env python3
"""unit：插件加载器（发现、重名、坏插件隔离、幂等、目录覆盖）。"""
import os
import sys
import tempfile
from contextlib import redirect_stderr
from io import StringIO

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib import engine  # noqa: E402,F401 - 触发内置模式注册
from lib import plugins, registry, report, verdict  # noqa: E402

GOOD_MODE = '''
from lib import registry

@registry.register("test-echo", params=())
async def _run(ctx, wid):
    return None
'''
BAD = 'import definitely_not_a_module\n'
DUP = '''
from lib import registry

@registry.register("http", params=())
async def _run(ctx, wid):
    return None
'''
GOOD_JUDGE = '''
from lib import verdict

@verdict.judge("test-judge")
def _judge(m):
    return "mixed"
'''
GOOD_SECTION = '''
from lib import report

@report.section("test-section")
def _section(ctx):
    return "<p>test</p>"
'''


def make_tree():
    root = tempfile.mkdtemp(prefix="attack-plugin-")
    for kind in plugins.KINDS:
        os.makedirs(os.path.join(root, kind))
    return root


def write(root, kind, name, content):
    with open(os.path.join(root, kind, name), "w", encoding="utf-8") as fh:
        fh.write(content)


def cleanup():
    registry.MODES.pop("test-echo", None)
    verdict.JUDGES.pop("test-judge", None)
    report.SECTIONS.pop("test-section", None)


def test_discovers_all_kinds():
    root = make_tree()
    try:
        write(root, "modes", "echo.py", GOOD_MODE)
        write(root, "judges", "judge.py", GOOD_JUDGE)
        write(root, "reports", "section.py", GOOD_SECTION)
        result = plugins.load_all(root)
        assert result["modes"] == ["test-echo"], result
        assert result["judges"] == ["test-judge"], result
        assert result["reports"] == ["test-section"], result
        assert result["errors"] == [], result
        assert "test-echo" in registry.MODES
        assert "test-judge" in verdict.JUDGES
        assert "test-section" in report.SECTIONS
    finally:
        cleanup()


def test_bad_plugin_is_logged_and_skipped():
    root = make_tree()
    try:
        write(root, "modes", "good.py", GOOD_MODE)
        write(root, "modes", "bad.py", BAD)
        err = StringIO()
        with redirect_stderr(err):
            result = plugins.load_all(root)
        assert result["modes"] == ["test-echo"], result
        assert len(result["errors"]) == 1, result
        assert "bad.py" in result["errors"][0][0]
        assert "[plugins] 加载失败" in err.getvalue()
        assert "definitely_not_a_module" in err.getvalue()
    finally:
        cleanup()


def test_duplicate_does_not_override_builtin():
    root = make_tree()
    original = registry.MODES["http"]
    try:
        write(root, "modes", "dup.py", DUP)
        err = StringIO()
        with redirect_stderr(err):
            result = plugins.load_all(root)
        assert registry.MODES["http"] is original
        assert result["errors"], result
        assert "重复" in err.getvalue() or "duplicate" in err.getvalue().lower()
    finally:
        cleanup()


def test_load_is_idempotent():
    root = make_tree()
    try:
        write(root, "modes", "echo.py", GOOD_MODE)
        first = plugins.load_all(root)
        second = plugins.load_all(root)
        assert first["modes"] == ["test-echo"], first
        assert second["modes"] == [] and second["errors"] == [], second
        assert "test-echo" in registry.MODES
    finally:
        cleanup()


def test_plugin_dir_env_override():
    root = make_tree()
    old = os.environ.get("ATTACK_PLUGIN_DIR")
    os.environ["ATTACK_PLUGIN_DIR"] = root
    try:
        assert plugins.plugin_dir() == root
    finally:
        if old is None:
            os.environ.pop("ATTACK_PLUGIN_DIR", None)
        else:
            os.environ["ATTACK_PLUGIN_DIR"] = old


if __name__ == "__main__":
    sys.exit(run([
        ("发现三类插件", test_discovers_all_kinds),
        ("坏插件记录并跳过", test_bad_plugin_is_logged_and_skipped),
        ("重名不覆盖内置", test_duplicate_does_not_override_builtin),
        ("加载幂等", test_load_is_idempotent),
        ("插件目录 env 覆盖", test_plugin_dir_env_override),
    ]))