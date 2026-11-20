# -*- coding: utf-8 -*-
"""Rancher API 第一步：登录并列出集群（供选择目标集群）。token 存 A:/tmp/.cc_token(0600)。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

LOGIN_SH = r"""#!/bin/bash
RANCHER_PWD='ROAOwIHmZyMsbAMf'
RESP=$(curl -sk --max-time 15 -X POST \
  'https://127.0.0.1:443/v3-public/localProviders/local?action=login' \
  -H 'Content-Type: application/json' \
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-containerd-verify\"}")
TOKEN=$(echo "$RESP" | grep -o '"token":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ -z "$TOKEN" ]; then
  echo "登录失败，响应片段:"; echo "$RESP" | head -c 500; exit 1
fi
umask 077; echo "$TOKEN" > /tmp/.cc_token
echo "登录成功，token 已存 /tmp/.cc_token"
echo "--- 集群列表 ---"
curl -sk --max-time 15 https://127.0.0.1:443/v3/clusters \
  -H "Authorization: Bearer $TOKEN" | \
  grep -oE '"(id|displayName|name)":"[^"]*"' | head -30
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/rancher_login.sh", "w") as f:
        f.write(LOGIN_SH)
    _, stdout, stderr = client.exec_command("bash /tmp/rancher_login.sh", timeout=60)
    print(stdout.read().decode("utf-8", "replace"))
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:500])
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
