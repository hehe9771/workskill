#!/usr/bin/env python3
"""attack/bootstrap.py — 前置环境检测 + 缺失就自动装（走国内源）。

检测项：
  python/pip/必需包/CPU/内存/磁盘/本机 FD 上限/内核网络参数/目标可达性

自动修复：
  --install        缺包用国内镜像自动 pip 安装（aliyun → tsinghua → ustc 依次回退）
  --apply-sysctl   缺内核参数就写 /etc/sysctl.d/99-snowy-attack.conf（需 root，先备份原文件）
  --setup-apt      写国内 apt 源（先备份 /etc/apt/sources.list）
  --set-ulimit     写 /etc/security/limits.d/99-snowy-attack.conf（需 root）

用法：
  python3 bootstrap.py                          # 只检测，输出报告
  python3 bootstrap.py --install --check-target # 检测 + 装包 + 探目标
  sudo python3 bootstrap.py --apply-sysctl --set-ulimit --install
  python3 bootstrap.py --json out/env.json --init conf/init.json

退出码：0 全通过 / 10 有缺失且未修复 / 11 需要 root 才能修
"""
import argparse
import json
import os
import platform
import re
import shutil
import socket
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
DEFAULT_INIT = os.path.join(HERE, "conf", "init.json")

MIRRORS = [
    ("aliyun", "https://mirrors.aliyun.com/pypi/simple/", "mirrors.aliyun.com"),
    ("tsinghua", "https://pypi.tuna.tsinghua.edu.cn/simple", "pypi.tuna.tsinghua.edu.cn"),
    ("ustc", "https://mirrors.ustc.edu.cn/pypi/simple", "mirrors.ustc.edu.cn"),
    ("tencent", "https://mirrors.cloud.tencent.com/pypi/simple", "mirrors.cloud.tencent.com"),
]

# 包 → 用途（缺了只影响对应能力，不阻塞单机打击）
REQ_FILE = os.path.join(HERE, "requirements.txt")

# 包 → 它能解锁什么能力（不装只会少一项功能，不会让整个工具跑不起来）
CAPABILITY = {
    "paramiko": "多机分发（controller → 远端 agent 走 SSH）",
    "h2": "HTTP/2 打击模式（mode=http2）",
    "psutil": "本机内存/资源观测（bootstrap 读内存）",
}

# 换一台机器时，这些文件缺一个都跑不起来
REQUIRED_FILES = [
    "agent.py", "controller.py", "runner.py", "bootstrap.py", "analyze.py",
    "start.py",
    "conf/init.json",
    "lib/engine.py", "lib/plan.py", "lib/safety.py", "lib/transport.py",
    "scenarios", "plugins/modes", "plugins/judges", "plugins/reports",
    "tests/run_all.py",
]

REQUIRED = {}
OPTIONAL = {"yaml": "可选配置格式", "psutil": "更精细的本机资源观测",
            "h2": "http2 打击模式（pip install -i 国内源 h2）"}

SYSCTL_TUNING = {
    "net.core.somaxconn": "32768",
    "net.ipv4.tcp_max_syn_backlog": "32768",
    "net.ipv4.ip_local_port_range": "10240 65535",
    "net.ipv4.tcp_tw_reuse": "1",
    "net.ipv4.tcp_fin_timeout": "15",
    "fs.file-max": "2097152",
}


# --------------------------------------------------------------------------- #
# 报告
# --------------------------------------------------------------------------- #
class Report(object):
    def __init__(self):
        self.items = []
        self.blocking = 0
        self.needs_root = False

    def add(self, name, ok, detail, fixable=False, blocking=True):
        self.items.append({"check": name, "ok": bool(ok), "detail": str(detail),
                           "fixable": fixable})
        mark = "PASS" if ok else ("WARN" if not blocking else "FAIL")
        print("[%s] %-22s %s" % (mark, name, detail))
        if not ok and blocking:
            self.blocking += 1

    def to_dict(self):
        return {
            "generated_at": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
            "platform": platform.platform(),
            "python": sys.version.split()[0],
            "checks": self.items,
            "blocking_failures": self.blocking,
            "needs_root": self.needs_root,
        }


# --------------------------------------------------------------------------- #
# 基础探测
# --------------------------------------------------------------------------- #
def run(cmd, timeout=60, env=None):
    try:
        p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout, env=env)
        return p.returncode, (p.stdout or "").strip(), (p.stderr or "").strip()
    except Exception as exc:  # noqa: BLE001 - 环境探测失败要如实上报
        return -1, "", "%s: %s" % (type(exc).__name__, exc)


def is_root():
    return hasattr(os, "geteuid") and os.geteuid() == 0


def check_python(rep):
    major, minor = sys.version_info[:2]
    ok = (major, minor) >= (3, 7)
    rep.add("python", ok, "%s (%s)" % (sys.version.split()[0], sys.executable), blocking=True)
    if minor < 8:
        rep.add("python-version", False, "3.7+ 可跑；建议 3.8 以上（当前 %d.%d）" % (major, minor),
                blocking=False)


def check_pip(rep):
    rc, out, err = run([sys.executable, "-m", "pip", "--version"])
    rep.add("pip", rc == 0, out.splitlines()[0] if rc == 0 else (err or "pip 不可用")[-160:])
    return rc == 0


def module_status(name):
    try:
        mod = __import__(name)
        return True, getattr(mod, "__version__", "?")
    except Exception:  # noqa: BLE001
        return False, ""


def parse_requirements(path=None):
    """解析 requirements.txt：返回 [{name, spec}]，忽略注释与空行。"""
    path = path or REQ_FILE
    items = []
    if not os.path.exists(path):
        return items
    with open(path, "r", encoding="utf-8") as fh:
        for raw in fh:
            line = raw.split("#", 1)[0].strip()
            if not line:
                continue
            match = re.match(r"^([A-Za-z0-9_.\-]+)\s*(.*)$", line)
            if match:
                items.append({"name": match.group(1), "spec": match.group(2).strip()})
    return items


def check_requirements(rep, install):
    """按 requirements.txt 检查；缺包且 --install 时用国内源装上。"""
    items = parse_requirements()
    if not items:
        rep.add("requirements", False, "requirements.txt 缺失或为空")
        return []
    missing = []
    for item in items:
        name = item["name"]
        ok, ver = module_status(name)
        why = CAPABILITY.get(name, "")
        detail = (ver if ok else "缺失（%s）" % (why or "可选"))
        if item["spec"]:
            detail += "  " + item["spec"]
        rep.add("pkg:" + name, ok, detail, fixable=True)
        if not ok:
            missing.append(name)

    if missing and install:
        installed, failed = pip_install(missing)
        for name in installed:
            rep.add("install:" + name, True, "已安装")
        for name in failed:
            rep.add("install:" + name, False,
                    "四个国内源都没装上，手工: pip install -i %s %s" % (MIRRORS[0][1], name))
        for name in installed:
            ok, ver = module_status(name)
            rep.add("verify:" + name, ok, ver or "装完仍不可导入")
    return missing


def check_files(rep):
    missing = [f for f in REQUIRED_FILES if not os.path.exists(os.path.join(HERE, f))]
    rep.add("files", not missing,
            "齐全（%d 个）" % len(REQUIRED_FILES) if not missing
            else "缺失: " + ", ".join(missing))


def verify_runtime(rep):
    """端到端冒烟：装好环境以后，跑一次全 mock 的最小链路证明这台机器能跑。"""
    os.environ.setdefault("ATTACK_MOCK", "1")
    try:
        sys.path.insert(0, HERE)
        import asyncio
        from lib import engine, mocknet
        mocknet.install()
        mocknet.reset()
        target = engine.Target(mocknet.MOCK_HOST, 8443, path="/")
        ctx = engine.Ctx(target, "http", {"paths": ["/"], "read_mode": "header"})
        loop = asyncio.new_event_loop()
        try:
            loop.run_until_complete(engine.run_modes(ctx, "http", 2, stop_after=0.4))
        finally:
            loop.close()
        snap = ctx.stats.snap()
        ok = snap["ok"] > 0
        rep.add("verify-smoke", ok, "%d 请求通过 mock 栈（零出网）" % snap["ok"],
                blocking=not ok)
    except Exception as exc:  # noqa: BLE001 - 冒烟失败要报清楚
        rep.add("verify-smoke", False, "%s: %s" % (type(exc).__name__, exc))


def pip_install(packages, timeout=180):
    if not packages:
        return [], []
    env = dict(os.environ)
    env.setdefault("PIP_DISABLE_PIP_VERSION_CHECK", "1")
    installed, failed = [], []
    left = list(packages)
    for name, index, host in MIRRORS:
        if not left:
            break
        print("[install] 用 %s 源安装 %s" % (name, ",".join(left)))
        cmd = [sys.executable, "-m", "pip", "install", "--upgrade",
               "-i", index, "--trusted-host", host,
               "--timeout", "30", "--retries", "2"] + left
        rc, out, err = run(cmd, timeout=timeout, env=env)
        if rc == 0:
            installed.extend(left)
            left = []
            break
        tail = (err or out or "").splitlines()[-1:] or [""]
        print("[install] %s 失败: %s" % (name, tail[0][:160]))
    failed.extend(left)
    return installed, failed


# --------------------------------------------------------------------------- #
# 系统资源
# --------------------------------------------------------------------------- #
def check_resources(rep, out_dir):
    cpu = os.cpu_count() or 1
    rep.add("cpu", True, "%d 核" % cpu, blocking=False)

    mem_gb = None
    try:
        if os.path.exists("/proc/meminfo"):
            with open("/proc/meminfo", "r", encoding="utf-8") as fh:
                for line in fh:
                    if line.startswith("MemTotal:"):
                        mem_gb = int(line.split()[1]) / 1024.0 / 1024.0
                        break
    except Exception:  # noqa: BLE001
        mem_gb = None
    if mem_gb is None:
        try:
            import psutil
            mem_gb = psutil.virtual_memory().total / 1024.0 ** 3
        except Exception:  # noqa: BLE001 - 没装 psutil 就按不可读处理
            mem_gb = None
    if mem_gb is None:
        rep.add("memory", True, "无法读取（Windows/受限环境可忽略）", blocking=False)
    else:
        rep.add("memory", mem_gb >= 2.0, "%.1f GB" % mem_gb, blocking=mem_gb < 2.0)

    try:
        os.makedirs(out_dir, exist_ok=True)
        usage = shutil.disk_usage(out_dir)
        free_gb = usage.free / 1024.0 ** 3
        rep.add("disk", free_gb >= 1.0, "%.1f GB 可用 (%s)" % (free_gb, out_dir),
                blocking=free_gb < 1.0)
    except Exception as exc:  # noqa: BLE001
        rep.add("disk", False, "输出目录不可写: %s" % exc)


def check_fd_limit(rep, set_limit):
    if platform.system() != "Linux":
        rep.add("fd-limit", True, "非 Linux，跳过", blocking=False)
        return
    try:
        import resource
        soft, hard = resource.getrlimit(resource.RLIMIT_NOFILE)
        ok = soft >= 65535
        rep.add("fd-limit", ok, "soft=%s hard=%s%s" % (soft, hard, "" if ok else " (<65535)"))
        if not ok and set_limit:
            target = min(int(hard) if hard != resource.RLIM_INFINITY else 1048576, 1048576)
            try:
                resource.setrlimit(resource.RLIMIT_NOFILE, (target, hard))
                rep.add("fd-limit:apply", True, "本进程已提到 %s（子进程继承）" % target)
            except Exception as exc:  # noqa: BLE001
                rep.add("fd-limit:apply", False, "提权失败: %s" % exc)
    except Exception as exc:  # noqa: BLE001
        rep.add("fd-limit", False, "读取失败: %s" % exc)


def _read_sysctl(key):
    path = "/proc/sys/" + key.replace(".", "/")
    try:
        with open(path, "r", encoding="utf-8") as fh:
            return fh.read().strip()
    except Exception:  # noqa: BLE001
        return None


def check_sysctl(rep, apply_sysctl):
    if platform.system() != "Linux":
        rep.add("sysctl", True, "非 Linux，跳过", blocking=False)
        return
    bad = []
    for key, want in SYSCTL_TUNING.items():
        cur = _read_sysctl(key)
        if cur is None:
            rep.add("sysctl:" + key, True, "不可读，跳过", blocking=False)
            continue
        cur_norm = " ".join(cur.split())
        want_norm = " ".join(want.split())
        if key in ("fs.file-max", "net.core.somaxconn", "net.ipv4.tcp_max_syn_backlog"):
            ok = int(cur_norm) >= int(want_norm)
        elif key == "net.ipv4.ip_local_port_range":
            lo = int(cur_norm.split()[0])
            ok = lo <= int(want_norm.split()[0])
        else:
            ok = cur_norm == want_norm
        rep.add("sysctl:" + key, ok, "当前 %s（建议 %s）" % (cur_norm, want_norm),
                blocking=False)
        if not ok:
            bad.append((key, want_norm))

    if bad and apply_sysctl:
        if not is_root():
            rep.needs_root = True
            rep.add("sysctl:apply", False, "需要 root 才能写入 /etc/sysctl.d/")
            return
        write_sysctl(bad, rep)


def write_sysctl(bad, rep):
    conf = "/etc/sysctl.d/99-snowy-attack.conf"
    try:
        if os.path.exists(conf):
            backup = conf + ".bak." + time.strftime("%Y%m%d%H%M%S")
            shutil.copy2(conf, backup)
            print("[sysctl] 已备份原文件 -> %s" % backup)
        with open(conf, "w", encoding="utf-8") as fh:
            fh.write("# generated by attack/bootstrap.py\n")
            for key, want in bad:
                fh.write("%s = %s\n" % (key, want))
        rc, out, err = run(["sysctl", "--system"], timeout=30)
        rep.add("sysctl:apply", rc == 0, (out or err or "sysctl --system")[-160:])
    except Exception as exc:  # noqa: BLE001
        rep.add("sysctl:apply", False, "%s: %s" % (type(exc).__name__, exc))


def check_ulimit_file(rep, set_limit):
    if platform.system() != "Linux" or not set_limit:
        return
    if not is_root():
        rep.needs_root = True
        rep.add("ulimit-file", False, "需要 root 才能写 /etc/security/limits.d/")
        return
    path = "/etc/security/limits.d/99-snowy-attack.conf"
    try:
        if os.path.exists(path):
            shutil.copy2(path, path + ".bak." + time.strftime("%Y%m%d%H%M%S"))
        with open(path, "w", encoding="utf-8") as fh:
            fh.write("* soft nofile 1048576\n* hard nofile 1048576\n")
        rep.add("ulimit-file", True, "已写 %s（重新登录生效）" % path)
    except Exception as exc:  # noqa: BLE001
        rep.add("ulimit-file", False, "%s: %s" % (type(exc).__name__, exc))


def check_apt(rep, setup_apt):
    if platform.system() != "Linux":
        return
    if not shutil.which("apt-get"):
        rep.add("apt-mirror", True, "非 Debian 系，跳过", blocking=False)
        return
    rc, out, _ = run(["grep", "-R", "mirrors.aliyun.com", "/etc/apt/sources.list"], 10)
    ok = rc == 0
    rep.add("apt-mirror", ok, "已是国内源" if ok else "非国内源（apt 安装会慢）", blocking=False)
    if ok or not setup_apt:
        return
    if not is_root():
        rep.needs_root = True
        rep.add("apt-mirror:apply", False, "需要 root 才能改 sources.list")
        return
    try:
        src = "/etc/apt/sources.list"
        backup = src + ".bak." + time.strftime("%Y%m%d%H%M%S")
        if os.path.exists(src):
            shutil.copy2(src, backup)
            print("[apt] 已备份 -> %s" % backup)
        with open(src, "w", encoding="utf-8") as fh:
            fh.write("deb https://mirrors.aliyun.com/debian/ bookworm main contrib non-free\n"
                     "deb https://mirrors.aliyun.com/debian/ bookworm-updates main contrib non-free\n"
                     "deb https://mirrors.aliyun.com/debian-security bookworm-security main\n")
        rc, out, err = run(["apt-get", "update"], timeout=180)
        rep.add("apt-mirror:apply", rc == 0, (err or out or "")[-160:] or "apt-get update")
    except Exception as exc:  # noqa: BLE001
        rep.add("apt-mirror:apply", False, "%s: %s" % (type(exc).__name__, exc))


# --------------------------------------------------------------------------- #
# 目标可达性
# --------------------------------------------------------------------------- #
def check_target(rep, cfg_path):
    if os.environ.get("ATTACK_MOCK") == "1":
        rep.add("target-tcp", True, "mock 模式：跳过真实探测（零出网）", blocking=False)
        return
    sys.path.insert(0, HERE)
    try:
        from lib import config as cfg_mod  # noqa: E402
        cfg = cfg_mod.load(cfg_path)
        tgt = cfg_mod.build_target(cfg)
    except SystemExit as exc:
        rep.add("target-config", False, str(exc))
        return
    except Exception as exc:  # noqa: BLE001
        rep.add("target-config", False, "%s: %s" % (type(exc).__name__, exc))
        return

    rep.add("target-config", True, "%s://%s:%s%s" % ("https" if tgt["tls"] else "http",
                                                     tgt["host"], tgt["port"], tgt["path"]),
            blocking=False)

    started = time.time()
    try:
        sock = socket.create_connection((tgt["host"], tgt["port"]), timeout=5)
        elapsed = (time.time() - started) * 1000
        sock.close()
        rep.add("target-tcp", True, "TCP 握手 %.0f ms" % elapsed)
    except Exception as exc:  # noqa: BLE001
        rep.add("target-tcp", False, "连不上 %s:%s -> %s" % (tgt["host"], tgt["port"], exc))

    # 磁盘上的路径样例是否为空
    paths = cfg.get("paths") or []
    rep.add("target-paths", bool(paths), "%d 条热点 path" % len(paths), blocking=not paths)
    unresolved = [p for p in paths if "${" in str(p)]
    if unresolved:
        rep.add("target-paths:env", False, "未解析的 ${ENV}: %s" % ", ".join(unresolved[:3]),
                blocking=False)


def check_local_port_supply(rep):
    """本机能不能撑住几千条出站连接：看临时端口区间与 TIME_WAIT 策略。"""
    if platform.system() != "Linux":
        return
    port_range = _read_sysctl("net.ipv4.ip_local_port_range")
    rep.add("ephemeral-ports", True, port_range or "不可读", blocking=False)


# --------------------------------------------------------------------------- #
# main
# --------------------------------------------------------------------------- #
def main(argv=None):
    ap = argparse.ArgumentParser(description="打击前置环境检测/自动安装（国内源）")
    ap.add_argument("--init", default=DEFAULT_INIT, help="初始化文件，用于目标可达性检查")
    ap.add_argument("--install", action="store_true", help="缺包自动 pip 安装（国内源）")
    ap.add_argument("--apply-sysctl", action="store_true", help="写入内核网络参数（需 root）")
    ap.add_argument("--set-ulimit", action="store_true", help="写入 limits.d 并提升本进程 FD 上限")
    ap.add_argument("--setup-apt", action="store_true", help="配置国内 apt 源（需 root）")
    ap.add_argument("--verify", action="store_true",
                    help="装完后跑一次全 mock 冒烟，证明这台机器能跑")
    ap.add_argument("--check-target", action="store_true", help="探测目标 TCP 可达性")
    ap.add_argument("--json", dest="json_out", default=None)
    args = ap.parse_args(argv)

    print("== attack 环境检测 ==")
    rep = Report()
    check_python(rep)
    pip_ok = check_pip(rep)
    if not pip_ok and args.install:
        rep.add("pip:bootstrap", False, "pip 不可用，先装 pip: python -m ensurepip --upgrade")
    check_files(rep)
    missing = check_requirements(rep, args.install and pip_ok)
    check_resources(rep, os.path.join(HERE, "out"))
    check_fd_limit(rep, args.set_ulimit)
    check_ulimit_file(rep, args.set_ulimit)
    check_sysctl(rep, args.apply_sysctl)
    check_apt(rep, args.setup_apt)
    check_local_port_supply(rep)
    if args.check_target:
        check_target(rep, args.init)
    if args.verify:
        verify_runtime(rep)

    payload = rep.to_dict()
    print("\n== 汇总 == 阻塞项=%d 需要root=%s 缺包=%s"
          % (rep.blocking, rep.needs_root, ",".join(missing) or "无"))
    if args.json_out:
        os.makedirs(os.path.dirname(os.path.abspath(args.json_out)), exist_ok=True)
        with open(args.json_out, "w", encoding="utf-8") as fh:
            json.dump(payload, fh, ensure_ascii=False, indent=2)
        print("[json] %s" % os.path.abspath(args.json_out))

    if rep.blocking:
        print("下一步: 加 --install / --apply-sysctl / --set-ulimit 重跑，或按上面提示手工处理")
        return 11 if rep.needs_root else 10
    return 0


if __name__ == "__main__":
    sys.exit(main())