# -*- coding: utf-8 -*-
"""阶段0.6 端口对比测试：从 prod01 探测 A 上不同端口(22/80/443/8088)的 TCP 可达性，
区分安全组是端口级拦截还是全 TCP 拦截。只读。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

PORT_SH = r"""#!/bin/bash
for p in 22 80 443 8088; do
  timeout 3 bash -c "echo > /dev/tcp/172.28.154.33/$p" 2>/dev/null \
    && echo "A:$p  可达" || echo "A:$p  不可达"
done
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/port_test.sh", "w") as f:
        f.write(PORT_SH)
    for node in ["prod01"]:
        print(f"===== {node} -> A 端口扫描 =====")
        _, stdout, stderr = client.exec_command(
            f"ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/port_test.sh",
            timeout=40)
        print(stdout.read().decode("utf-8", "replace"))
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:500])
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
