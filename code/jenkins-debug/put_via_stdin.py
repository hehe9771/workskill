#!/usr/bin/env python3
"""通过 SSH stdin 管道上传本地文件（SFTP 不可用时的回退）。

用法: python put_via_stdin.py <local> <remote>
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
    sys.exit("用法: put_via_stdin.py <local> <remote>，且需 A_HOST")

local, remote = sys.argv[1], sys.argv[2]
data = open(local, "rb").read()

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
kw = {"hostname": HOST, "port": PORT, "username": USER, "timeout": 20}
if KEY:
    kw["key_filename"] = KEY
elif PASS:
    kw["password"] = PASS
c.connect(**kw)

cmd = "cat > '%s'" % remote
stdin, stdout, stderr = c.exec_command(cmd)
stdin.write(data)
stdin.channel.shutdown_write()
exit_code = stdout.channel.recv_exit_status()
err = stderr.read().decode("utf-8", "replace")
if exit_code != 0:
    sys.exit("上传失败 exit=%d: %s" % (exit_code, err))
print("OK %s -> %s (%d bytes)" % (local, remote, len(data)))
c.close()