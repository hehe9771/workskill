"""按候选用户名/密码组合尝试 SSH 登录，输出每种失败原因。"""
import itertools
import os

import paramiko

HOST = "123.57.144.41"
USERS = os.environ.get("CUOTI_USERS", "root,admin,ubuntu,ecs-user,administrator,administartor,Administrator").split(",")
PASSWORDS = [os.environ["CUOTI_PASSWORD"]]
extra = os.environ.get("CUOTI_EXTRA_PASSWORDS", "")
if extra:
    PASSWORDS.extend(extra.split(","))

print("密码字节:", [p.encode() for p in PASSWORDS])

for user, password in itertools.product(USERS, PASSWORDS):
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    try:
        client.connect(hostname=HOST, port=22, username=user, password=password,
                       timeout=12, banner_timeout=15, auth_timeout=15, allow_agent=False, look_for_keys=False)
    except paramiko.AuthenticationException:
        print(f"[{user}/{password}] 认证失败")
        continue
    except Exception as exc:  # noqa: BLE001
        print(f"[{user}/{password}] 异常: {type(exc).__name__}: {exc}")
        continue
    _, out, _ = client.exec_command("id; hostname; cat /etc/os-release | head -2", timeout=20)
    print(f"[{user}/{password}] 成功:\n{out.read().decode('utf-8', 'replace')}")
    client.close()
    raise SystemExit(0)
raise SystemExit(2)