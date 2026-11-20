# -*- coding: utf-8 -*-
"""阶段0.7 查 A 上的放行途径：aliyun CLI 是否可用、nginx 中 harbor 相关反代配置。只读。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

CMDS = [
    ("aliyun CLI 是否存在", "command -v aliyun && aliyun version 2>/dev/null | head -1 || echo 'aliyun CLI 不存在'"),
    ("aliyun 凭证配置", "ls ~/.aliyun/config.json 2>/dev/null && echo 有配置 || echo 无配置"),
    ("nginx 监听", "ss -tlnp | grep -E ':(80|443)\\s' | head -5"),
    ("nginx harbor 相关配置", "grep -rn -i -E 'harbor|8088' /etc/nginx/conf.d/ /etc/nginx/nginx.conf 2>/dev/null | head -20 || echo 无 nginx 配置目录"),
    ("nginx 配置文件列表", "ls /etc/nginx/conf.d/ 2>/dev/null"),
    ("harbor.juqinglan.com DNS", "getent hosts harbor.juqinglan.com || echo 无解析"),
]


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    for label, cmd in CMDS:
        print(f"\n===== {label} =====")
        _, stdout, stderr = client.exec_command(cmd, timeout=30)
        out = stdout.read().decode("utf-8", "replace")
        err = stderr.read().decode("utf-8", "replace")
        print(out)
        if err.strip():
            print("[stderr]", err[:400])
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
