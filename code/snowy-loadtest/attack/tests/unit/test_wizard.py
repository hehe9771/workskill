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


def quiet(*_args, **_kwargs):
    return None


def _intensity(conns):
    return {"budget": {"max_requests": 10},
            "stages": [{"conns": conns, "rps": 1, "duration": 1}]}


def tmpdir_pack(tag, intensities=None):
    """临时目录 + tiny 场景包（可替换 intensities），不依赖 ATTACK_SCENARIO_DIR。"""
    directory = os.path.join(ROOT, tag)
    if not os.path.isdir(directory):
        os.makedirs(directory)
    with open(FIXTURE, "r", encoding="utf-8") as fh:
        data = json.load(fh)
    if intensities is not None:
        data["intensities"] = intensities
    with open(os.path.join(directory, "tiny.json"), "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False)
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

    url = wizard.parse_url("http://x:8080/a?b=1")
    assert url == {"scheme": "http", "host": "x", "port": 8080,
                   "path": "/a?b=1"}

    assert wizard.parse_url("http://x")["port"] == 80
    assert wizard.parse_url("HTTP://X")["scheme"] == "http"
    assert wizard.parse_url("  https://Example.com:8443/API  ") == {
        "scheme": "https", "host": "example.com", "port": 8443, "path": "/API"}

    assert wizard.parse_url("  ") is None
    assert wizard.parse_url("ftp://x") is None
    assert wizard.parse_url("https://") is None
    assert wizard.parse_url("http://x:abc/") is None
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


def test_invalid_url_reprompts():
    answers = feed("ftp://x", "not a url", "http://mock-target.invalid",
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
    ]))