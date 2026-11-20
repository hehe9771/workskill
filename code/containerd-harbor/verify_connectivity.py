# -*- coding: utf-8 -*-
"""阶段0.8 复测：安全组放行后 4 台节点 -> Harbor:8088 连通性 + admin 凭据 + library 项目镜像清单。只读。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
NODES = ["prod01", "prod02", "prod03", "prod04"]

VERIFY_SH = r"""#!/bin/bash
echo -n "匿名 /v2/ 响应: "
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 6 http://172.28.154.33:8088/v2/
echo -n "admin 凭据 /v2/ 响应: "
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 6 -u 'admin:Harbor@12345#' http://172.28.154.33:8088/v2/
echo "library 项目镜像列表:"
curl -s --max-time 6 -u 'admin:Harbor@12345#' 'http://172.28.154.33:8088/api/v2.0/projects/library/repositories?page_size=20' \
  | grep -o '"name":"[^"]*"' | head -10
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/verify_harbor.sh", "w") as f:
        f.write(VERIFY_SH)
    for node in NODES:
        print(f"===== {node} =====")
        _, stdout, stderr = client.exec_command(
            f"ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/verify_harbor.sh",
            timeout=60)
        print(stdout.read().decode("utf-8", "replace"))
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:400])
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
