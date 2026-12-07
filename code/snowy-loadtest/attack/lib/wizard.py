#!/usr/bin/env python3
"""attack/lib/wizard.py — 交互式向导：网址 → 归属确认 → 场景 → 力度 → 汇总。

纯文本问答，input_fn / print_fn 可注入（测试用队列模拟输入），不做任何
网络访问。本模块只收集 options；场景合并与执行由调用方（start.py）完成。
"""
from urllib.parse import urlsplit

from . import scenarios

CONSENT_PHRASE = "我确认已获授权"
CONFIRM_WORDS = ("yes", "y", "是")
DEFAULT_PORTS = {"http": 80, "https": 443}


def parse_url(text):
    """归一化用户输入的网址；非法返回 None。

    返回 {"scheme", "host", "port", "path"}：scheme 仅接受 http/https，
    host 小写，缺省端口按 scheme 取 80/443，path 为空取 "/"（保留查询串）。
    """
    if not isinstance(text, str):
        return None
    text = text.strip()
    if not text:
        return None
    if "://" not in text:
        text = "https://" + text

    try:
        parts = urlsplit(text)
        host = parts.hostname
        port = parts.port
    except ValueError:
        return None

    scheme = parts.scheme.lower()
    if scheme not in DEFAULT_PORTS:
        return None
    if not host or any(ch.isspace() for ch in host):
        return None

    path = parts.path or "/"
    if parts.query:
        path = path + "?" + parts.query
    return {
        "scheme": scheme,
        "host": host,
        "port": port if port is not None else DEFAULT_PORTS[scheme],
        "path": path,
    }


def _choose(print_fn, input_fn, title, labels, cancel=False):
    """显示编号菜单，返回选中下标；cancel=True 时输入 q 返回 None。"""
    while True:
        print_fn(title)
        for idx, label in enumerate(labels, 1):
            print_fn("  %d) %s" % (idx, label))
        prompt = "请输入序号" + ("（q 取消）" if cancel else "") + "："
        answer = input_fn(prompt).strip()
        if cancel and answer.lower() == "q":
            return None
        if answer.isdigit() and 1 <= int(answer) <= len(labels):
            return int(answer) - 1
        print_fn("输入无效，请输入 1-%d 之间的序号。" % len(labels))


def _pick_scenario(print_fn, input_fn, directory):
    """场景菜单；返回 (name, pack)，取消或无场景包时返回 None。"""
    packs = scenarios.load_all(directory)
    names = sorted(packs)
    if not names:
        print_fn("未找到任何场景包：%s" % (directory or scenarios.scenario_dir()))
        return None
    labels = []
    for name in names:
        title = packs[name].get("title") or ""
        labels.append(("%s  %s" % (name, title)).strip())
    index = _choose(print_fn, input_fn, "请选择场景：", labels, cancel=True)
    if index is None:
        print_fn("已取消。")
        return None
    return names[index], packs[names[index]]


def _intensity_keys(pack):
    """力度名排序：quick 固定在前，其余按字母序。"""
    keys = sorted((pack.get("intensities") or {}).keys())
    if "quick" in keys:
        keys.remove("quick")
        keys.insert(0, "quick")
    return keys


def _run_flow(input_fn, print_fn, directory):
    """向导主流程；返回 options，任一步取消返回 None。"""
    while True:
        parsed = parse_url(input_fn("请输入目标网址（例如 https://example.com）："))
        if parsed is not None:
            break
        print_fn("网址无法识别，请输入 http:// 或 https:// 开头的网址。")

    host = parsed["host"]
    while True:
        consent = input_fn(
            "归属确认：请输入目标域名 %s（不区分大小写），"
            "或输入「%s」：" % (host, CONSENT_PHRASE))
        answer = consent.strip()
        if answer.lower() == host or answer == CONSENT_PHRASE:
            break
        print_fn("与目标域名不匹配，请重新输入。")

    picked = _pick_scenario(print_fn, input_fn, directory)
    if picked is None:
        return None
    scenario_name, pack = picked

    keys = _intensity_keys(pack)
    if not keys:
        print_fn("场景 %s 没有可用的力度。" % scenario_name)
        return None
    intensity = keys[_choose(print_fn, input_fn, "请选择力度：", keys)]

    target = "%s://%s:%d" % (parsed["scheme"], host, parsed["port"])
    if parsed["path"] != "/":
        target += parsed["path"]
    print_fn("即将开始：")
    print_fn("  目标：%s" % target)
    print_fn("  场景：%s（力度 %s）" % (scenario_name, intensity))
    answer = input_fn("确认开始请输入 yes，其它任意输入取消：").strip().lower()
    if answer not in CONFIRM_WORDS:
        print_fn("已取消，未执行任何操作。")
        return None

    return {
        "target": target,
        "allow": [host, "%s:%d" % (host, parsed["port"])],
        "ack": True,
        "scenario": scenario_name,
        "intensity": intensity,
        "user_path": parsed["path"],
        "consent": consent,
    }


def run_wizard(config, input_fn=input, print_fn=print, directory=None):
    """跑完整向导；返回 options（target/allow/ack/scenario/intensity/
    user_path/consent），输入 EOF 或 Ctrl-C 等取消时返回 None。"""
    try:
        return _run_flow(input_fn, print_fn, directory)
    except (EOFError, KeyboardInterrupt):
        print_fn("已取消。")
        return None
