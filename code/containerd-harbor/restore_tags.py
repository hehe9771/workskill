# -*- coding: utf-8 -*-
"""修复 rmi 连带删除：从 Harbor 拉回同内容镜像并恢复被连删的两个原 tag。
原理：pulltest 与原镜像内容相同(image ID 1318bf5f63b46，rmi 连删已证同ID)，内容寻址保证恢复后 ID 一致。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
NODES = ["prod01", "prod02", "prod03", "prod04"]

RESTORE_SH = r"""#!/bin/bash
echo "--- 从 Harbor 拉回(匿名, public) ---"
crictl pull 172.28.154.33:8088/library/pulltest:20261106 || { echo "PULL_BACK_FAILED"; exit 1; }
echo "--- 恢复原 tag ---"
ctr -n k8s.io images tag 172.28.154.33:8088/library/pulltest:20261106 docker.io/rancher/mirrored-library-nginx:1.21.1-alpine
ctr -n k8s.io images tag 172.28.154.33:8088/library/pulltest:20261106 registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-mirrored-library-nginx-1.21.1-alpine
echo "--- 恢复后确认 ---"
crictl images 2>/dev/null | grep -E 'pulltest|mirrored-library-nginx'
echo RESTORE_DONE
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/restore_tags.sh", "w") as f:
        f.write(RESTORE_SH)
    for node in NODES:
        print(f"\n===== {node} =====")
        _, stdout, stderr = client.exec_command(
            f"ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/restore_tags.sh",
            timeout=120)
        out = stdout.read().decode("utf-8", "replace")
        print(out)
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:400])
        if "RESTORE_DONE" not in out:
            print(f"[中止] {node} 恢复未完成")
            break
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
