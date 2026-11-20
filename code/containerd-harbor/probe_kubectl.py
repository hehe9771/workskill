# -*- coding: utf-8 -*-
"""探测 K8s 控制面入口：kubeconfig 位置、apiserver 监听、Rancher 容器。只读。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

NODE_SH = r"""#!/bin/bash
echo "--- /etc/kubernetes ---"
ls /etc/kubernetes/ 2>/dev/null || echo "目录不存在"
echo "--- 静态 pod manifests ---"
ls /etc/kubernetes/manifests/ 2>/dev/null | head -12 || echo "无 manifests"
echo "--- 6443 监听 ---"
ss -tlnp 2>/dev/null | grep -E ':6443\s' | head -3 || echo "本机无 6443"
echo "--- kubeconfig 候选 ---"
ls -la /etc/kubernetes/admin.conf /etc/kubernetes/kubelet.conf ~/.kube/config 2>/dev/null
echo "--- apiserver pod(如有 kubectl+conf) ---"
for f in /etc/kubernetes/admin.conf /etc/kubernetes/kubelet.conf; do
  if [ -f "$f" ]; then
    echo "== $f =="
    timeout 8 kubectl --kubeconfig "$f" get ns 2>&1 | head -15 && break
  fi
done
"""

A_SH = r"""#!/bin/bash
echo "--- A 上 rancher 容器 ---"
docker ps --format '{{.Names}} | {{.Image}} | {{.Ports}}' | grep -iE 'rancher|kube' || echo 无
"""


def run(client, label, cmd):
    print(f"\n===== {label} =====")
    _, stdout, stderr = client.exec_command(cmd, timeout=60)
    print(stdout.read().decode("utf-8", "replace"))
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:500])


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/probe_kubectl.sh", "w") as f:
        f.write(NODE_SH)
    run(client, "A 机 Rancher 容器", "bash /tmp/diag_a.sh 2>/dev/null; " + A_SH.strip())
    for node in ["prod01", "prod02"]:
        run(client, f"{node} 控制面探测",
            f"ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/probe_kubectl.sh")
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
