# -*- coding: utf-8 -*-
"""阶段0.9 查 Harbor 现有项目与镜像清单（在 A 本机执行，只读 API 查询）。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")

CMDS = [
    ("所有项目", "curl -s --max-time 8 -u 'admin:Harbor@12345#' "
                 "'http://172.28.154.33:8088/api/v2.0/projects?page_size=50' | "
                 "grep -o '\"name\":\"[^\"]*\"'"),
    ("smoke-test 是否还在", "curl -s -o /dev/null -w 'HTTP %{http_code}\\n' --max-time 8 "
                            "-u 'admin:Harbor@12345#' "
                            "'http://172.28.154.33:8088/api/v2.0/projects/library/repositories/smoke-test'"),
]


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    for label, cmd in CMDS:
        print(f"===== {label} =====")
        _, stdout, stderr = client.exec_command(cmd, timeout=30)
        print(stdout.read().decode("utf-8", "replace"))
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:300])
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
