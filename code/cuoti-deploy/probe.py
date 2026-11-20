"""SSH 连通性与系统信息探测（不写死目标，全部取自环境变量）。"""
import os
import sys

import paramiko

HOST = os.environ["CUOTI_HOST"]
PORT = int(os.environ.get("CUOTI_SSH_PORT", "22"))
USERS = os.environ.get("CUOTI_USERS", "administrator,administartor").split(",")
PASSWORD = os.environ["CUOTI_PASSWORD"]

PROBE = (
    "echo '=== OS ==='; cat /etc/os-release 2>/dev/null | head -3; "
    "echo '=== USER ==='; id; "
    "echo '=== SUDO ==='; sudo -n true 2>&1 && echo SUDO_NOPASSWD_OK || echo SUDO_NEEDS_PASSWORD; "
    "echo '=== PY ==='; (python3 -V 2>&1; python -V 2>&1) ; "
    "echo '=== WEB ==='; (nginx -v 2>&1; systemctl is-active nginx 2>&1); "
    "echo '=== PORT80 ==='; (ss -lntp 2>/dev/null | head -20); "
    "echo '=== DISK ==='; df -h / | tail -1"
)

for user in USERS:
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    try:
        client.connect(hostname=HOST, port=PORT, username=user, password=PASSWORD,
                       timeout=15, banner_timeout=20, auth_timeout=20)
    except Exception as exc:  # noqa: BLE001 - 需要看到每种失败原因
        print(f"[{user}] 登录失败: {type(exc).__name__}: {exc}")
        continue
    stdin, stdout, stderr = client.exec_command(PROBE, timeout=30)
    print(f"[{user}] 登录成功")
    print(stdout.read().decode("utf-8", "replace"))
    err = stderr.read().decode("utf-8", "replace").strip()
    if err:
        print("STDERR:", err)
    client.close()
    sys.exit(0)

sys.exit(2)