# -*- coding: utf-8 -*-
"""A 上完整镜像清单（只读），为挑选测试镜像。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    _, stdout, stderr = client.exec_command(
        "docker images --format '{{.Repository}}:{{.Tag}} | {{.Size}}' | sort | head -40", timeout=30)
    print(stdout.read().decode("utf-8", "replace"))
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:400])
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
