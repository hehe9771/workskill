# -*- coding: utf-8 -*-
"""阶段0.5 只读网络诊断：prod 节点 -> Harbor(172.28.154.33:8088) 不通的根因定位。
节点侧：curl -v 细节、ping、路由；A 侧：监听地址、防火墙、Harbor 端口映射。不修改任何配置。
"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

NODE_SH = r"""#!/bin/bash
echo "--- ping A(172.28.154.33) ---"
ping -c 3 -W 2 172.28.154.33 2>&1 | tail -3
echo "--- 路由 ---"
ip route get 172.28.154.33 2>&1
echo "--- curl -v 明细 ---"
curl -v --max-time 6 http://172.28.154.33:8088/v2/ 2>&1 | tail -15
echo "--- tcp 8088 探测 ---"
timeout 4 bash -c 'echo > /dev/tcp/172.28.154.33/8088' 2>&1 && echo "TCP 8088 可达" || echo "TCP 8088 不可达"
echo "--- 本节点 firewalld ---"
systemctl is-active firewalld 2>/dev/null
echo "--- 本节点 iptables OUTPUT 链(过滤相关) ---"
iptables -S OUTPUT 2>/dev/null | grep -vE '^-P|KUBE-|CNI-' | head -10
"""

A_SH = r"""#!/bin/bash
echo "--- A 本机监听 8088 ---"
ss -tlnp | grep 8088 || echo "8088 无监听"
echo "--- A 本机 curl 自身 ---"
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 5 http://172.28.154.33:8088/v2/
echo "--- A 的 IP ---"
ip -4 addr show | grep 'inet ' | grep -v 127.0.0.1
echo "--- firewalld ---"
systemctl is-active firewalld 2>/dev/null
firewall-cmd --list-ports 2>/dev/null
echo "--- iptables INPUT 过滤(8088/REJECT/DROP) ---"
iptables -S INPUT 2>/dev/null | head -20
echo "--- harbor 容器端口映射 ---"
docker ps --format '{{.Names}} | {{.Ports}}' 2>/dev/null | grep -i -E 'harbor|proxy' | head -5
echo "--- 到 prod01 的连通性(反向) ---"
ping -c 2 -W 2 172.28.154.39 2>&1 | tail -2
echo "--- iptables FORWARD/DOCKER-USER 拦截检查 ---"
iptables -S DOCKER-USER 2>/dev/null | head -5
"""


def run(client, label, cmd):
    print(f"\n===== {label} =====")
    _, stdout, stderr = client.exec_command(cmd, timeout=60)
    out = stdout.read().decode("utf-8", "replace")
    err = stderr.read().decode("utf-8", "replace")
    print(out)
    if err.strip():
        print("[stderr]", err[:800])


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/diag_node.sh", "w") as f:
        f.write(NODE_SH)
    with sftp.file("/tmp/diag_a.sh", "w") as f:
        f.write(A_SH)
    run(client, "A 本机自身诊断", "bash /tmp/diag_a.sh")
    for node in ["prod01", "prod02"]:
        run(client, f"{node} 网络诊断",
            f"ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/diag_node.sh")
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
