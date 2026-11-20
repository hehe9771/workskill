# -*- coding: utf-8 -*-
"""阶段0 只读探测：prod01-04 的 containerd 现状、K8s 运行时识别、Harbor 连通性。
不修改任何配置。审查要求排查项：k3s/rke2 识别、KillMode、旧 mirrors 内容、代理环境、SELinux。
"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
NODES = ["prod01", "prod02", "prod03", "prod04"]

PROBE_SH = r"""#!/bin/bash
echo "=== hostname/ip ==="
hostname; ip -4 addr show 2>/dev/null | grep 'inet ' | grep -v 127.0.0.1 | awk '{print $2, $NF}' | head -3
echo "=== containerd version ==="
containerd --version 2>/dev/null || echo "containerd 命令不存在"
echo "=== systemd unit ==="
systemctl show containerd -p FragmentPath,ExecStart,Environment,DropInPaths,KillMode 2>/dev/null
echo "=== is-active (containerd/kubelet/docker/k3s/rke2) ==="
for s in containerd kubelet docker k3s rke2-agent; do printf '%s: ' "$s"; systemctl is-active "$s" 2>/dev/null; done
echo "=== 运行时进程识别 ==="
ps -ef | grep -E '[k]3s |[r]ke2 |[c]ontainerd$|[c]ontainerd |[d]ockerd' | head -8
echo "=== drop-in 覆盖 ==="
ls -la /etc/systemd/system/containerd.service.d/ 2>/dev/null || echo "无 drop-in 目录"
echo "=== SELinux ==="
getenforce 2>/dev/null || echo "无 getenforce(非 RHEL 系)"
echo "=== config.toml 全文 ==="
cat /etc/containerd/config.toml 2>/dev/null || echo "文件不存在"
echo "=== certs.d 目录现状 ==="
ls -la /etc/containerd/certs.d/ 2>/dev/null || echo "certs.d 不存在"
echo "=== kubelet 运行时端点 ==="
cat /var/lib/kubelet/kubeadm-flags.env 2>/dev/null | tr ' ' '\n' | grep -i 'container-runtime' || ps -ef | grep '[k]ubelet' | grep -o 'container-runtime-endpoint=[^ ]*' | head -2 || echo "未找到"
echo "=== crictl ==="
if command -v crictl >/dev/null 2>&1; then
  command -v crictl; cat /etc/crictl.yaml 2>/dev/null
  timeout 10 crictl info 2>&1 | head -c 300; echo
  printf '运行中容器数: '; timeout 10 crictl ps -q 2>/dev/null | wc -l
else
  echo "crictl 不可用"
fi
echo "=== kubectl ==="
if command -v kubectl >/dev/null 2>&1; then
  timeout 10 kubectl get nodes -o wide 2>&1 | head -10
else
  echo "节点无 kubectl"
fi
echo "=== Harbor 连通性 ==="
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 5 http://172.28.154.33:8088/v2/ 2>&1 || echo "curl 失败"
echo "=== 磁盘 ==="
df -h /var/lib/containerd 2>/dev/null | tail -1
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/probe_containerd.sh", "w") as f:
        f.write(PROBE_SH)
    for node in NODES:
        print(f"\n{'=' * 25} {node} {'=' * 25}")
        # stdin 重定向由 A 的 shell 完成：把 A 上的脚本喂给节点上的 bash -s，无引号嵌套
        cmd = (f"ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no {node} "
               f"'bash -s' < /tmp/probe_containerd.sh")
        try:
            _, stdout, stderr = client.exec_command(cmd, timeout=90)
            out = stdout.read().decode("utf-8", "replace")
            err = stderr.read().decode("utf-8", "replace")
            print(out)
            if err.strip():
                print("[stderr]", err[:1500])
        except Exception as exc:
            print(f"[异常] {exc}")
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
