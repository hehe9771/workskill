#!/usr/bin/env python3
"""通过 paramiko 在服务器 A 上执行命令（凭据取环境变量）。

可用变量: A_HOST / A_PORT / A_USER / A_PASS / A_KEY
"""
import os
import sys

import paramiko

sys.stdout.reconfigure(encoding="utf-8", errors="replace")
sys.stderr.reconfigure(encoding="utf-8", errors="replace")

HOST = os.environ.get("A_HOST", "")
PORT = int(os.environ.get("A_PORT", "22"))
USER = os.environ.get("A_USER", "root")
PASS = os.environ.get("A_PASS", "")
KEY = os.environ.get("A_KEY", "")

if not HOST:
    sys.exit("缺少 A_HOST")

cmd = sys.argv[1] if len(sys.argv) > 1 else "echo no-cmd"

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
kw = {"hostname": HOST, "port": PORT, "username": USER, "timeout": 20}
if KEY:
    kw["key_filename"] = KEY
elif PASS:
    kw["password"] = PASS
c.connect(**kw)
_, out, err = c.exec_command(cmd, timeout=120)
print(out.read().decode("utf-8", "replace"))
e = err.read().decode("utf-8", "replace")
if e.strip():
    print("[STDERR]", e, file=sys.stderr)
print("[EXIT]", out.channel.recv_exit_status())
c.close()