# -*- coding: utf-8 -*-
"""32244 可达性判别：本机 nodeport / 跨节点 nodeport / ClusterIP 服务层 / A->节点 详细错误。只读。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

P1_SH = r"""#!/bin/bash
echo "--- prod01 本机 127.0.0.1:32244 ---"
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 5 http://127.0.0.1:32244/ 2>&1 || echo 失败
echo "--- prod01 访问 dashboard ClusterIP:80 ---"
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 5 http://192.168.49.83:80/ 2>&1 || echo 失败
echo "--- prod01 pod 内监听确认(crictl) ---"
crictl ps | grep dashboard
"""
P2_SH = r"""#!/bin/bash
echo "--- prod02 -> prod01:32244 跨节点 ---"
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 6 http://172.28.154.39:32244/ 2>&1 || echo 失败
"""
A_SH = r"""#!/bin/bash
echo "--- A -> prod01:32244 详细错误 ---"
curl -v --max-time 6 http://172.28.154.39:32244/ 2>&1 | tail -6
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    for name, content in [("p1.sh", P1_SH), ("p2.sh", P2_SH), ("a.sh", A_SH)]:
        with sftp.file(f"/tmp/{name}", "w") as f:
            f.write(content)
    for label, cmd in [
        ("prod01 本机验证", "ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/p1.sh"),
        ("prod02 跨节点验证", "ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod02 'bash -s' < /tmp/p2.sh"),
        ("A 侧详细错误", "bash /tmp/a.sh"),
    ]:
        print(f"\n===== {label} =====")
        _, stdout, stderr = client.exec_command(cmd, timeout=60)
        print(stdout.read().decode("utf-8", "replace"))
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:400])
    client.exec_command("rm -f /tmp/p1.sh /tmp/p2.sh /tmp/a.sh", timeout=20)
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
