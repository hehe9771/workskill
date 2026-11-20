#!/usr/bin/env python
"""最小 SSH 执行器：从环境变量读取连接参数，执行命令并回显 stdout/stderr。

用法:
    python remote.py "命令"
    python remote.py --script <本地脚本路径>   # 避免多层 shell 引号地狱

环境变量(必填): SSH_HOST SSH_USER SSH_PASS
环境变量(可选): SSH_PORT(默认22) SSH_TIMEOUT(默认30)
"""
import os
import sys

import paramiko


def main() -> int:
    host = os.environ["SSH_HOST"]
    user = os.environ["SSH_USER"]
    password = os.environ["SSH_PASS"]
    port = int(os.environ.get("SSH_PORT", "22"))
    timeout = int(os.environ.get("SSH_TIMEOUT", "30"))
    if len(sys.argv) > 2 and sys.argv[1] == "--script":
        with open(sys.argv[2], "r", encoding="utf-8") as fh:
            command = fh.read()
    elif len(sys.argv) > 1:
        command = sys.argv[1]
    else:
        command = "hostname"

    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(
        hostname=host,
        port=port,
        username=user,
        password=password,
        timeout=timeout,
        banner_timeout=timeout,
        auth_timeout=timeout,
        look_for_keys=False,
        allow_agent=False,
    )
    try:
        if len(sys.argv) > 3 and sys.argv[1] == "--put":
            sftp = client.open_sftp()
            try:
                sftp.put(sys.argv[2], sys.argv[3])
            finally:
                sftp.close()
            print(f"uploaded {sys.argv[2]} -> {sys.argv[3]}")
            return 0
        stdin, stdout, stderr = client.exec_command(command, timeout=timeout * 4)
        out = stdout.read().decode("utf-8", errors="replace")
        err = stderr.read().decode("utf-8", errors="replace")
        rc = stdout.channel.recv_exit_status()
    finally:
        client.close()

    if out:
        sys.stdout.write(out)
    if err:
        sys.stderr.write("--- STDERR ---\n" + err)
    print(f"\n--- EXIT CODE: {rc} ---")
    return rc


if __name__ == "__main__":
    sys.exit(main())