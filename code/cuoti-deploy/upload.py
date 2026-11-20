"""把 D:\\cuoti 源码上传到目标服务器（凭据取环境变量，源/目标取参数）。"""
import os
import sys
from pathlib import Path

import paramiko

SOURCE = Path(sys.argv[1] if len(sys.argv) > 1 else r"D:\cuoti")
REMOTE_ROOT = sys.argv[2] if len(sys.argv) > 2 else "/root/cuoti-release"

FILES = [
    "common.py", "recognize.py", "refill.py", "review.py", "storage.py", "worker.py",
    "requirements.txt",
    "server/app.py", "server/docx_import.py", "server/index.html", "server/icon.png",
    "deploy/install.sh", "deploy/cuoti-web.service", "deploy/cuoti-job@.service",
    "deploy/cuoti-recognize.timer", "deploy/cuoti.env.example",
]

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(os.environ["CUOTI_HOST"], 22, os.environ.get("CUOTI_USER", "root"),
               os.environ["CUOTI_PASSWORD"], timeout=20, allow_agent=False, look_for_keys=False)
sftp = client.open_sftp()

for rel in ["", "server", "deploy"]:
    remote_dir = f"{REMOTE_ROOT}/{rel}".rstrip("/")
    try:
        sftp.stat(remote_dir)
    except FileNotFoundError:
        sftp.mkdir(remote_dir)

for rel in FILES:
    local = SOURCE / rel
    remote = f"{REMOTE_ROOT}/{rel}"
    sftp.put(str(local), remote)
    print(f"上传 {rel} ({local.stat().st_size} 字节)")

sftp.chmod(f"{REMOTE_ROOT}/deploy/install.sh", 0o755)
sftp.close()
client.close()
print("上传完成 ->", REMOTE_ROOT)