"""通过 SSH 在目标服务器执行远程命令（凭据全部来自环境变量）。"""
import os
import sys

import paramiko

HOST = os.environ["CUOTI_HOST"]
USER = os.environ.get("CUOTI_USER", "root")
PASSWORD = os.environ["CUOTI_PASSWORD"]


def run(client, command, timeout=600):
    _, stdout, stderr = client.exec_command(command, timeout=timeout, get_pty=False)
    out = stdout.read().decode("utf-8", "replace")
    err = stderr.read().decode("utf-8", "replace")
    code = stdout.channel.recv_exit_status()
    print(f"$ {command}\n--- exit={code}")
    if out.strip():
        print(out.rstrip())
    if err.strip():
        print("[stderr]", err.rstrip())
    return code, out, err


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, 22, USER, PASSWORD, timeout=20, allow_agent=False, look_for_keys=False)
    command = sys.stdin.buffer.read().decode("utf-8")
    code, _, _ = run(client, command)
    client.close()
    return code


if __name__ == "__main__":
    raise SystemExit(main())