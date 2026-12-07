#!/usr/bin/env python3
"""可移植性验证：换一台机器能否按清单装起来、跑起来。

覆盖：
  * requirements.txt 存在、可解析、三项依赖都在
  * 必需文件清单全员存在
  * bootstrap --json 输出的检查项完整（python/pip/files/pkg:*/cpu/disk）
  * bootstrap --verify 能跑通 mock 冒烟
  * ENVIRONMENT.md 覆盖依赖表、权限、三步验证
"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402

PY = sys.executable
BOOT = os.path.join(ATTACK, "bootstrap.py")
ENV_FILE = os.path.join(ATTACK, "ENVIRONMENT.md")
REQ = os.path.join(ATTACK, "requirements.txt")
OUT = os.path.join(ATTACK, "out", "mock-env")
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")


def _run(args, timeout=180):
    return subprocess.run([PY, BOOT] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=ENV, timeout=timeout)


# --------------------------------------------------------------------------- #
def test_requirements_file_parses():
    assert os.path.exists(REQ), "requirements.txt 不存在"
    sys.path.insert(0, ATTACK)
    import bootstrap
    items = bootstrap.parse_requirements(REQ)
    names = {i["name"] for i in items}
    assert {"paramiko", "h2", "psutil"} <= names, names
    for item in items:
        assert item["spec"].startswith((">", "=", "<", "~")), item


def test_required_files_exist():
    sys.path.insert(0, ATTACK)
    import bootstrap
    missing = [f for f in bootstrap.REQUIRED_FILES
               if not os.path.exists(os.path.join(ATTACK, f))]
    assert not missing, missing
    assert len(bootstrap.REQUIRED_FILES) >= 10


def test_bootstrap_json_report():
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, "env.json")
    proc = _run(["--init", os.path.join(ATTACK, "conf", "init.json"),
                 "--json", path, "--verify"])
    assert proc.returncode == 0, proc.stderr[-600:]
    data = json.load(open(path, encoding="utf-8"))
    checks = {c["check"] for c in data["checks"]}
    for need in ("python", "pip", "files", "pkg:paramiko", "pkg:h2",
                 "pkg:psutil", "cpu", "disk", "verify-smoke"):
        assert need in checks, (need, sorted(checks))
    assert data["blocking_failures"] == 0, data["blocking_failures"]


def test_bootstrap_verify_smoke():
    proc = _run(["--verify"])
    assert proc.returncode == 0, proc.stderr[-600:]
    assert "verify-smoke" in proc.stdout and "PASS" in proc.stdout, proc.stdout[-500:]
    assert "零出网" in proc.stdout, proc.stdout[-300:]


def test_environment_doc_covers_checklist():
    assert os.path.exists(ENV_FILE), "ENVIRONMENT.md 缺失"
    text = open(ENV_FILE, encoding="utf-8").read()
    for token in ("paramiko", "h2", "psutil", "ulimit", "bootstrap.py --verify",
                  "allow_targets", "3.7"):
        assert token in text, "ENVIRONMENT.md 缺少 %r" % token


def test_works_without_h2():
    """没装 h2 的机器：核心模块必须能导入，http 模式照跑，只有 http2 报错。"""
    code = (
        "import sys, os, asyncio\n"
        "sys.modules['h2'] = None            # 模拟没装 h2\n"
        "sys.path.insert(0, r'%s')\n"
        "os.environ['ATTACK_MOCK'] = '1'\n"
        "from lib import engine, mocknet\n"
        "assert engine.H2_AVAILABLE is False\n"
        "mocknet.install(); mocknet.reset()\n"
        "t = engine.Target(mocknet.MOCK_HOST, 8443, path='/')\n"
        "ctx = engine.Ctx(t, 'http', {'paths': ['/']})\n"
        "loop = asyncio.new_event_loop()\n"
        "loop.run_until_complete(engine.run_modes(ctx, 'http', 2, stop_after=0.3))\n"
        "loop.close()\n"
        "print('OK', ctx.stats.ok > 0)\n"
    ) % ATTACK
    proc = _py(code)
    assert proc.returncode == 0, proc.stderr[-600:]
    assert "OK True" in proc.stdout, proc.stdout


def test_works_without_paramiko():
    """没装 paramiko 的机器：本地通道照用，只有 SSH 通道会失败。"""
    child = ("import sys\n"
             "for line in sys.stdin:\n"
             "    sys.stdout.write(line)\n"
             "    sys.stdout.flush()\n")
    code = (
        "import sys\n"
        "sys.modules['paramiko'] = None\n"
        "sys.path.insert(0, r'%s')\n"
        "from lib import transport\n"
        "child = %r\n"
        "ch = transport.LocalChannel([sys.executable, '-u', '-c', child])\n"
        "ch.write_line({'v': 1, 'type': 'hello'})\n"
        "print('ECHO', ch.read_line(timeout=5))\n"
        "ch.close()\n"
    ) % (ATTACK, child)
    proc = _py(code)
    assert proc.returncode == 0, proc.stderr[-600:]
    assert "ECHO {'v': 1, 'type': 'hello'}" in proc.stdout, proc.stdout


def _py(code, timeout=120):
    return subprocess.run([PY, "-c", code], capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=ENV, timeout=timeout)


def test_project_doc_exists():
    """给使用者的说明书必须在，且覆盖关键章节。"""
    path = os.path.join(ATTACK, "ATTACK_PROJECT.md")
    assert os.path.exists(path), "ATTACK_PROJECT.md 缺失"
    text = open(path, encoding="utf-8").read()
    for section in ("代码结构", "攻击流程", "环境要求", "启动命令", "配置说明",
                    "攻击模式", "退出码", "已知限制"):
        assert section in text, "说明书缺少章节：%s" % section
    assert len(text.splitlines()) > 200, "说明书太薄，疑似未写完"


def test_requirements_doc_sync():
    """requirements.txt 里每个包，都必须在 ENVIRONMENT.md 的依赖表里出现。"""
    sys.path.insert(0, ATTACK)
    import bootstrap
    text = open(ENV_FILE, encoding="utf-8").read()
    for item in bootstrap.parse_requirements(REQ):
        assert item["name"] in text, item["name"]


if __name__ == "__main__":
    sys.exit(run([
        ("requirements parses", test_requirements_file_parses),
        ("required files exist", test_required_files_exist),
        ("bootstrap json report", test_bootstrap_json_report),
        ("bootstrap verify", test_bootstrap_verify_smoke),
        ("env doc checklist", test_environment_doc_covers_checklist),
        ("works without h2", test_works_without_h2),
        ("works without paramiko", test_works_without_paramiko),
        ("project doc exists", test_project_doc_exists),
        ("requirements/doc sync", test_requirements_doc_sync),
    ]))