#!/usr/bin/env python3
"""unit：向导流程（URL 归一化、归属确认、场景/力度菜单、确认与取消）。"""
import atexit
import json
import os
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib import wizard  # noqa: E402

FIXTURE = os.path.join(ATTACK, "tests", "fixtures", "scenarios", "tiny.json")
ROOT = tempfile.mkdtemp(prefix="attack-wizard-test-")
atexit.register(shutil.rmtree, ROOT, True)


def feed(*lines):
    it = iter(list(lines))
    return lambda prompt="": next(it)


def raising(exc_type, *lines):
    """按顺序返回输入，耗尽后抛指定异常（模拟 EOF / Ctrl-C）。"""
    pending = list(lines)

    def input_fn(prompt=""):
        if pending:
            return pending.pop(0)
        raise exc_type()

    return input_fn


def quiet(*_args, **_kwargs):
    return None


def _intensity(conns):
    return {"budget": {"max_requests": 10},
            "stages": [{"conns": conns, "rps": 1, "duration": 1}]}


def _pack_data(name, intensities=None):
    with open(FIXTURE, "r", encoding="utf-8") as fh:
        data = json.load(fh)
    data["name"] = name
    if intensities is not None:
        data["intensities"] = intensities
    return data


def tmpdir_pack(tag, intensities=None, names=("tiny",)):
    """临时目录 + 指定场景包（默认为 tiny），不依赖 ATTACK_SCENARIO_DIR。"""
    directory = os.path.join(ROOT, tag)
    if not os.path.isdir(directory):
        os.makedirs(directory)
    for name in names:
        path = os.path.join(directory, name + ".json")
        with open(path, "w", encoding="utf-8") as fh:
            json.dump(_pack_data(name, intensities), fh, ensure_ascii=False)
    return directory


# --------------------------------------------------------------------------- #
# parse_url
# --------------------------------------------------------------------------- #
def test_parse_url_variants():
    url = wizard.parse_url("https://Example.COM")
    assert url == {"scheme": "https", "host": "example.com",
                   "port": 443, "path": "/"}

    assert wizard.parse_url("example.com")["scheme"] == "https"
    assert wizard.parse_url("example.com/path")["path"] == "/path"
    assert wizard.parse_url("example.com:8080")["port"] == 8080

    url = wizard.parse_url("http://mock-target.invalid:8080/a?b=1")
    assert url == {"scheme": "http", "host": "mock-target.invalid", "port": 8080,
                   "path": "/a?b=1"}

    assert wizard.parse_url("http://mock-target.invalid")["port"] == 80
    assert wizard.parse_url("HTTP://MOCK-TARGET.INVALID")["scheme"] == "http"
    assert wizard.parse_url("  https://Example.com:8443/API  ") == {
        "scheme": "https", "host": "example.com", "port": 8443, "path": "/API"}

    assert wizard.parse_url("  ") is None
    assert wizard.parse_url("ftp://mock-target.invalid") is None
    assert wizard.parse_url("https://") is None
    assert wizard.parse_url("http://mock-target.invalid:abc/") is None
    assert wizard.parse_url("not a url") is None


# --------------------------------------------------------------------------- #
# 主流程
# --------------------------------------------------------------------------- #
def test_consent_retry_then_run():
    answers = feed("http://mock-target.invalid:8443", "wrong",
                   "mock-target.invalid", "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("consent"))
    assert opts["scenario"] == "tiny" and opts["intensity"] == "quick"
    assert opts["ack"] is True and opts["consent"] == "mock-target.invalid"
    assert "mock-target.invalid:8443" in opts["allow"]
    assert opts["allow"] == ["mock-target.invalid",
                             "mock-target.invalid:8443"]
    assert opts["target"] == "http://mock-target.invalid:8443"
    assert opts["user_path"] == "/"


def test_cancel_returns_none():
    answers = feed("http://mock-target.invalid:8443", "mock-target.invalid", "q")
    assert wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("cancel")) is None


def test_consent_phrase_and_case_insensitive_host():
    pack = tmpdir_pack("phrase")
    opts = wizard.run_wizard(
        {}, input_fn=feed("http://mock-target.invalid", "MOCK-TARGET.INVALID",
                          "1", "1", "y"),
        print_fn=quiet, directory=pack)
    assert opts["consent"] == "MOCK-TARGET.INVALID"
    assert opts["intensity"] == "quick"

    opts2 = wizard.run_wizard(
        {}, input_fn=feed("https://example.com", "我确认已获授权", "1", "1", "是"),
        print_fn=quiet, directory=pack)
    assert opts2["consent"] == "我确认已获授权"
    assert opts2["target"] == "https://example.com:443"


def test_consent_stores_raw_input():
    answers = feed("http://mock-target.invalid", "  MOCK-TARGET.INVALID  ",
                   "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("rawconsent"))
    assert opts["consent"] == "  MOCK-TARGET.INVALID  "


def test_invalid_url_reprompts():
    answers = feed("ftp://mock-target.invalid", "not a url", "http://mock-target.invalid",
                   "mock-target.invalid", "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("badurl"))
    assert opts["target"] == "http://mock-target.invalid:80"


def test_menu_invalid_input_reprompts():
    lines = []

    def collect(text="", **_kwargs):
        lines.append(text)

    answers = feed("http://mock-target.invalid", "mock-target.invalid",
                   "0", "abc", "2", "1", "x", "9", "2", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=collect,
                             directory=tmpdir_pack("menu"))
    assert opts["scenario"] == "tiny" and opts["intensity"] == "standard"
    assert any("输入无效" in line for line in lines)


def test_intensity_menu_quick_first():
    pack = tmpdir_pack("quickfirst", intensities={
        "alpha": _intensity(1), "quick": _intensity(2)})
    answers = feed("http://mock-target.invalid", "mock-target.invalid",
                   "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=pack)
    assert opts["intensity"] == "quick"


def test_summary_other_input_cancels():
    answers = feed("http://mock-target.invalid", "mock-target.invalid",
                   "1", "1", "no")
    assert wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("summary")) is None


def test_target_keeps_path():
    answers = feed("https://Example.com:8443/api/order?x=1", "example.com",
                   "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=tmpdir_pack("path"))
    assert opts["target"] == "https://example.com:8443/api/order?x=1"
    assert opts["user_path"] == "/api/order?x=1"
    assert opts["allow"] == ["example.com", "example.com:8443"]


def test_empty_scenario_dir_returns_none():
    empty = os.path.join(ROOT, "no-scenarios")
    os.makedirs(empty)
    answers = feed("http://mock-target.invalid", "mock-target.invalid")
    assert wizard.run_wizard({}, input_fn=answers, print_fn=quiet,
                             directory=empty) is None


# --------------------------------------------------------------------------- #
# EOF / Ctrl-C 友好退出
# --------------------------------------------------------------------------- #
def test_eof_at_url_returns_none():
    printed = []
    result = wizard.run_wizard({}, input_fn=raising(EOFError),
                               print_fn=printed.append,
                               directory=tmpdir_pack("eof-url"))
    assert result is None
    assert any("已取消" in line for line in printed)


def test_eof_at_consent_returns_none():
    result = wizard.run_wizard(
        {}, input_fn=raising(EOFError, "http://mock-target.invalid"),
        print_fn=quiet, directory=tmpdir_pack("eof-consent"))
    assert result is None


def test_eof_at_scenario_menu_returns_none():
    result = wizard.run_wizard(
        {}, input_fn=raising(EOFError, "http://mock-target.invalid",
                             "mock-target.invalid"),
        print_fn=quiet, directory=tmpdir_pack("eof-scenario"))
    assert result is None


def test_eof_at_summary_returns_none():
    result = wizard.run_wizard(
        {}, input_fn=raising(EOFError, "http://mock-target.invalid",
                             "mock-target.invalid", "1", "1"),
        print_fn=quiet, directory=tmpdir_pack("eof-summary"))
    assert result is None


def test_keyboard_interrupt_returns_none():
    result = wizard.run_wizard(
        {}, input_fn=raising(KeyboardInterrupt, "http://mock-target.invalid"),
        print_fn=quiet, directory=tmpdir_pack("ctrl-c"))
    assert result is None


# --------------------------------------------------------------------------- #
# 场景菜单排序
# --------------------------------------------------------------------------- #
def test_scenario_menu_sorted_by_name():
    # 创建顺序 zeta -> alpha，与 name 字典序相反；菜单必须按 name 升序展示。
    directory = tmpdir_pack("sorted", names=("zeta", "alpha"))
    lines = []

    def collect(text="", **_kwargs):
        lines.append(text)

    answers = feed("http://mock-target.invalid", "mock-target.invalid",
                   "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=collect,
                             directory=directory)
    scenario_lines = [line for line in lines
                      if line.startswith("  ") and ")" in line
                      and ("alpha" in line or "zeta" in line)]
    assert scenario_lines[0].startswith("  1) alpha")
    assert scenario_lines[1].startswith("  2) zeta")
    assert opts["scenario"] == "alpha"


if __name__ == "__main__":
    sys.exit(run([
        ("parse_url 变体表", test_parse_url_variants),
        ("归属重试后完成", test_consent_retry_then_run),
        ("取消返回 None", test_cancel_returns_none),
        ("归属短语/大小写", test_consent_phrase_and_case_insensitive_host),
        ("非法 URL 重问", test_invalid_url_reprompts),
        ("菜单非法输入重问", test_menu_invalid_input_reprompts),
        ("力度 quick 优先", test_intensity_menu_quick_first),
        ("汇总非 yes 取消", test_summary_other_input_cancels),
        ("目标路径拼接", test_target_keeps_path),
        ("空场景目录返回 None", test_empty_scenario_dir_returns_none),
        ("consent 保留原文", test_consent_stores_raw_input),
        ("EOF 网址环节返回 None", test_eof_at_url_returns_none),
        ("EOF 归属环节返回 None", test_eof_at_consent_returns_none),
        ("EOF 场景菜单返回 None", test_eof_at_scenario_menu_returns_none),
        ("EOF 汇总确认返回 None", test_eof_at_summary_returns_none),
        ("Ctrl-C 返回 None", test_keyboard_interrupt_returns_none),
        ("场景菜单按 name 排序", test_scenario_menu_sorted_by_name),
    ]))
