#!/usr/bin/env python3
"""「代码里不夹带机器特征」的守门测试。

不允许出现在攻击代码里的东西：
  * 主机名 / PID / 用户名（会暴露是哪台机器、谁在跑）
  * 绝对路径（`C:\\Users\\...`、`/home/xxx`、`.conda`）
  * 本机 IP / 本地域名（127.0.0.1、localhost 作为默认目标）
  * 代理环境变量（HTTP_PROXY 等）——攻击流量不吃系统代理，避免把本机代理带进去
  * UA 池里的真实域名

镜像域名（aliyun/tsinghua 等）是装包用的，不是打击目标，单独放行。
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402

RUNTIME_FILES = [
    "agent.py", "controller.py", "runner.py", "analyze.py",
    "lib/engine.py", "lib/plan.py", "lib/config.py", "lib/safety.py",
    "lib/transport.py", "lib/audit.py", "lib/aggregate.py", "lib/wal.py",
    "lib/budget.py", "lib/registry.py", "lib/tlsprofiles.py",
]

FORBIDDEN = [
    (re.compile(r"platform\.node\("), "读取主机名"),
    (re.compile(r"getpass\.|socket\.gethostname\("), "读取本机身份"),
    (re.compile(r"C:\\\\Users\\\\|/home/[a-z]"), "绝对用户路径"),
    (re.compile(r"\.conda"), "本机 conda 路径"),
    (re.compile(r"HTTP_PROXY|HTTPS_PROXY|ALL_PROXY|proxies="), "系统代理"),
]


def _read(path):
    with open(os.path.join(ATTACK, path), "r", encoding="utf-8", errors="replace") as fh:
        return fh.read()


# --------------------------------------------------------------------------- #
def test_no_forbidden_patterns_in_runtime():
    hits = []
    for path in RUNTIME_FILES:
        text = _read(path)
        for pattern, why in FORBIDDEN:
            if pattern.search(text):
                hits.append("%s: %s" % (path, why))
    assert not hits, hits


def test_agent_hello_has_no_identity():
    from lib import transport  # noqa: F401  确认模块可导入
    text = _read("agent.py")
    for key in ('"pid"', '"host"', '"platform"'):
        assert key not in text.split("def send_hello")[1][:400], \
            "hello 报文里不该有 %s" % key


def test_audit_operator_is_anonymous_by_default():
    saved = {k: os.environ.pop(k, None) for k in
             ("ATTACK_AUDIT_OPERATOR", "USER", "USERNAME", "LOGNAME")}
    try:
        from lib import audit
        assert audit.operator() == "anonymous"
        text = _read("lib/audit.py")
        assert "USERNAME" not in text and "LOGNAME" not in text
    finally:
        for k, v in saved.items():
            if v is not None:
                os.environ[k] = v


def test_default_config_has_no_local_target():
    cfg = json.loads(_read("conf/init.json"))
    host = cfg["target"]["host"]
    assert host.endswith(".invalid"), host
    allow = cfg.get("allow_targets") or []
    for entry in allow:
        assert "127.0.0.1" not in entry and "localhost" not in entry, allow
        assert not re.match(r"^\d+\.\d+\.\d+\.\d+", entry), allow


def test_ua_pool_has_no_real_domain():
    text = _read("lib/engine.py")
    pool = text.split("UA_POOL = (")[1].split(")")[0]
    assert "http://" not in pool and "https://" not in pool, pool
    for known in ("baidu.com", "google.com", "zhihu.com"):
        assert known not in pool, known


def test_py_cmd_has_no_absolute_user_path():
    text = _read("py.cmd")
    assert "Users\\" not in text and ".conda" not in text, text[:300]
    assert "PY_EXE" in text


def test_proxy_env_is_not_used_by_attack_traffic():
    """攻击流量走原始 socket，不读系统代理；这里用源码事实固定住。"""
    for path in ("lib/engine.py", "agent.py", "controller.py", "lib/transport.py"):
        text = _read(path)
        for needle in ("HTTP_PROXY", "HTTPS_PROXY", "proxies="):
            assert needle not in text, "%s 引用了 %s" % (path, needle)


if __name__ == "__main__":
    sys.exit(run([
        ("no forbidden patterns", test_no_forbidden_patterns_in_runtime),
        ("hello has no identity", test_agent_hello_has_no_identity),
        ("audit anonymous", test_audit_operator_is_anonymous_by_default),
        ("default config no local target", test_default_config_has_no_local_target),
        ("ua pool no real domain", test_ua_pool_has_no_real_domain),
        ("py.cmd no abs path", test_py_cmd_has_no_absolute_user_path),
        ("no proxy env", test_proxy_env_is_not_used_by_attack_traffic),
    ]))