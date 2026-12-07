#!/usr/bin/env python3
"""mock 套件 6：「绝不碰真实目标」的静态 + 运行时双重证据。

静态：扫 attack/ 下所有源码/配置/脚本，只允许文档保留域名与保留地址段
      （RFC 2606 的 .invalid/.example.com、RFC 5737 的 203.0.113/198.51.100/192.0.2、
       以及回环 127.0.0.1 —— 后者只是 asyncio 自管道用，不作为打击目标）。
运行时：跑一次 mock 全链路，断言「被拦下的真实连接尝试」列表为空。
"""
import json
import os
import re
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402

PY = sys.executable
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")

ALLOWED_HOSTS = {
    # 打击目标：一律是保留域名 / 回环
    "mock-target.invalid", "other.invalid", "localhost", "127.0.0.1", "0.0.0.0",
    "example.com", "app.example.com", "perf.example.com", "www.example.com",
    "h1", "h2", "h3",
    # 装包镜像（bootstrap --install 用，不是打击目标；仅在这些域名上取包）
    "mirrors.aliyun.com", "pypi.tuna.tsinghua.edu.cn", "mirrors.ustc.edu.cn",
    "mirrors.cloud.tencent.com",
}
ALLOWED_PREFIX_SUFFIX = (".invalid", ".example.com", ".local")
# 只出现在「必须被拦截」断言里的地址，从不真的连接
BLOCK_ONLY_IPS = set()   # 不再需要白名单：代码里不该出现真实公网地址
DOC_NETS = ("203.0.113.", "198.51.100.", "192.0.2.")

HOST_RE = re.compile(r"https?://([A-Za-z0-9][A-Za-z0-9\.\-]*)")
IP_RE = re.compile(r"\b(\d{1,3}(?:\.\d{1,3}){3})\b")

SKIP_DIRS = ("out", "__pycache__")


def iter_files():
    for root, dirs, files in os.walk(ATTACK):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        for name in files:
            if name.endswith((".py", ".json", ".sh", ".md", ".cmd")):
                yield os.path.join(root, name)


def offenders():
    bad = []
    for path in iter_files():
        try:
            text = open(path, "r", encoding="utf-8", errors="replace").read()
        except OSError:
            continue
        # UA 池里的域名/版本号不是打击目标，按行剔除
        lines = [ln for ln in text.splitlines()
                 if not any(k in ln for k in ("Mozilla", "User-Agent", "spider",
                                              "curl/", "python-requests", "Chrome/",
                                              "Safari/", "AppleWebKit", "Version/"))]
        text = "\n".join(lines)
        for host in HOST_RE.findall(text):
            h = host.lower().split(":")[0]
            if h in ALLOWED_HOSTS or h.endswith(ALLOWED_PREFIX_SUFFIX):
                continue
            bad.append((path, "host", host))
        for ip in IP_RE.findall(text):
            if ip.startswith(DOC_NETS) or ip in BLOCK_ONLY_IPS:
                continue
            if ip in ("127.0.0.1", "0.0.0.0", "255.255.255.255"):
                continue
            bad.append((path, "ip", ip))
    return bad


def test_static_no_real_targets():
    bad = offenders()
    detail = "; ".join("%s:%s=%s" % (os.path.basename(p), kind, v) for p, kind, v in bad[:8])
    assert not bad, "发现可能指向真实目标的地址: " + detail


def test_runtime_no_blocked_attempts():
    """跑一次完整 mock run，父进程与子进程都不应出现被拦的真实连接。"""
    mocknet.install()
    mocknet.reset()
    tmp = os.path.join(ATTACK, "out", "mock-scan")
    os.makedirs(tmp, exist_ok=True)
    cfg = {
        "target": {"scheme": "http", "host": mocknet.MOCK_HOST, "port": 8443},
        "paths": ["/a"],
        "profiles": {"smoke": {"stages": [{"conns": 5, "rps": 100, "duration": 2}]}},
        "health": {"abort_error_rate_pct": 90, "cooldown_s": 0, "min_stage_seconds": 1},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 100, "max_rps": 5000, "max_duration": 30,
                   "max_procs": 2, "max_body_size": 1048576, "max_pipeline": 4},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1},
        "allow_targets": [mocknet.MOCK_HOST],
        "agents": [{"id": "local", "kind": "local"}],
    }
    init = os.path.join(tmp, "scan.json")
    with open(init, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh)
    proc = subprocess.run([PY, os.path.join(ATTACK, "runner.py"), "--init", init,
                           "--profile", "smoke", "--i-own-target",
                           "--out", os.path.join(tmp, "run")],
                          capture_output=True, text=True, encoding="utf-8",
                          errors="replace", env=ENV, timeout=120)
    assert proc.returncode == 0, proc.stderr[-800:]
    data = json.load(open(os.path.join(tmp, "run", "summary.json"), encoding="utf-8"))
    assert data["ok_total"] > 0, data["ok_total"]
    assert mocknet.stats()["blocked"] == [], mocknet.stats()["blocked"]


def test_guard_blocks_arbitrary_host():
    """证明拦截器真的有牙：任意外部地址都会被拒。"""
    import socket
    mocknet.reset()
    s = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    try:
        try:
            s.connect(("198.51.100.7", 80))   # 文档保留地址，仍应被拦截器拒绝
        except RuntimeError as exc:
            assert "禁止真实连接" in str(exc)
        else:
            raise AssertionError("应当拦截真实连接")
    finally:
        s.close()
    assert mocknet.stats()["blocked"], "拦截记录为空"


def test_dns_guard():
    import socket
    mocknet.reset()
    for host in ("www.baidu.com", "github.com"):
        try:
            socket.gethostbyname(host)
        except OSError:
            pass
        else:
            raise AssertionError("应当拒绝解析真实域名: %s" % host)
    assert len(mocknet.stats()["blocked"]) >= 2


if __name__ == "__main__":
    mocknet.install()
    sys.exit(run([
        ("static: no real targets", test_static_no_real_targets),
        ("runtime: no blocked attempts", test_runtime_no_blocked_attempts),
        ("guard blocks arbitrary host", test_guard_blocks_arbitrary_host),
        ("dns guard", test_dns_guard),
    ]))