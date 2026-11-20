#!/usr/bin/env python3
"""SSH 远程命令执行 / 文件上传助手（paramiko）。

用法:
    执行命令:  REMOTE_PASS=<password> python remote.py <host> <user> "<command>"
    上传文件:  REMOTE_PASS=<password> python remote.py --put <host> <user> <local_path> <remote_path>

密码从环境变量 REMOTE_PASS 读取（禁止硬编码明文）。
"""
import os
import sys

import paramiko


def _connect(host: str, user: str, password: str) -> paramiko.SSHClient:
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(
        hostname=host,
        username=user,
        password=password,
        timeout=15,
        auth_timeout=15,
        banner_timeout=15,
        look_for_keys=False,
        allow_agent=False,
    )
    return client


def _usage() -> int:
    print(__doc__, file=sys.stderr)
    return 2


def main() -> int:
    args = sys.argv[1:]
    password = os.environ.get("REMOTE_PASS")
    if not password:
        print("ERROR: REMOTE_PASS 未设置", file=sys.stderr)
        return 2
    if not args:
        return _usage()

    try:
        if args[0] == "--put":
            if len(args) < 5:
                return _usage()
            _flag, host, user, local_path, remote_path = args[:5]
            client = _connect(host, user, password)
            try:
                sftp = client.open_sftp()
                sftp.put(local_path, remote_path)
                sftp.close()
                print(f"UPLOADED {local_path} -> {remote_path}")
                return 0
            finally:
                client.close()

        if len(args) < 3:
            return _usage()
        host, user, cmd = args[0], args[1], args[2]
        client = _connect(host, user, password)
        try:
            _stdin, stdout, stderr = client.exec_command(cmd, timeout=600)
            out = stdout.read().decode("utf-8", "replace")
            err = stderr.read().decode("utf-8", "replace")
            rc = stdout.channel.recv_exit_status()
            sys.stdout.write(out)
            if err:
                sys.stdout.write("\n--- STDERR ---\n" + err)
            print(f"\n--- EXIT {rc} ---")
            return 0 if rc == 0 else 1
        finally:
            client.close()
    except paramiko.AuthenticationException:
        print("ERROR: 认证失败（用户名/密码错误）", file=sys.stderr)
        return 3
    except Exception as exc:  # noqa: BLE001 - 连接类异常统一报告，不静默
        print(f"ERROR: {type(exc).__name__}: {exc}", file=sys.stderr)
        return 4


if __name__ == "__main__":
    sys.exit(main())