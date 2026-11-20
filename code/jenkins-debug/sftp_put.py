#!/usr/bin/env python3
"""通过 SFTP 上传本地文件到服务器（凭据取环境变量）。

用法: python sftp_put.py <local> <remote>
环境变量: A_HOST / A_PORT / A_USER / A_PASS / A_KEY
"""
import os
import sys

import paramiko

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

HOST = os.environ.get("A_HOST", "")
PORT = int(os.environ.get("A_PORT", "22"))
USER = os.environ.get("A_USER", "root")
PASS = os.environ.get("A_PASS", "")
KEY = os.environ.get("A_KEY", "")

if not HOST or len(sys.argv) != 3:
    sys.exit("用法: sftp_put.py <local> <remote>，且需 A_HOST")

local, remote = sys.argv[1], sys.argv[2]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
kw = {"hostname": HOST, "port": PORT, "username": USER, "timeout": 20}
if KEY:
    kw["key_filename"] = KEY
elif PASS:
    kw["password"] = PASS
c.connect(**kw)
sftp = c.open_sftp()
sftp.put(local, remote)
size = sftp.stat(remote).st_size
print("OK %s -> %s (%d bytes)" % (local, remote, size))
sftp.close()
c.close()