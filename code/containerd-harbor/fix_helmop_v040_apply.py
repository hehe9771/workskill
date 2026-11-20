# -*- coding: utf-8 -*-
"""方案1 修复：A 机已有 rancher/shell:v0.4.0 -> 推 ACR -> 4 节点拉取并 tag 回 docker.io 原名。

背景：Rancher 2.12 的 helm-operation Pod（init/helm/proxy 三容器）全部使用
rancher/shell:v0.4.0，节点无该镜像且无法访问 docker.io，导致 Pod 永久 Pending。

用法：
    set SERVER_A_PASSWORD=...   ACR_PASSWORD=...
    python fix_helmop_v040_apply.py
"""
import json
import os
import sys

import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "")
ACR_HOST = os.environ.get("ACR_HOST", "registry.cn-beijing.aliyuncs.com")
ACR_REPO = os.environ.get("ACR_REPO", "fhzb-hubdocker/hubdocker")
ACR_USER = os.environ.get("ACR_USER", "hnfhzb")
ACR_PASS = os.environ.get("ACR_PASSWORD", "")
SRC_IMAGE = os.environ.get("SRC_IMAGE", "registry.cn-hangzhou.aliyuncs.com/rancher/shell:v0.4.0")
TARGET_IMAGE = os.environ.get("TARGET_IMAGE", "docker.io/rancher/shell:v0.4.0")
TAG = os.environ.get("ACR_TAG", "rancher-shell-v0.4.0")
NODES = ["prod01", "prod02", "prod03", "prod04"]

REMOTE_SCRIPT = r"""#!/bin/bash
set -uo pipefail
ACR_HOST='%(acr_host)s'
REPO='%(acr_repo)s'
USER='%(acr_user)s'
PASS='%(acr_pass)s'
REF="$ACR_HOST/$REPO:%(tag)s"
SRC='%(src)s'
TARGET='%(target)s'

echo "===== 1. A 机 tag + push ACR ====="
docker image inspect "$SRC" >/dev/null 2>&1 || { echo "SRC_MISSING: $SRC"; exit 1; }
docker tag "$SRC" "$REF"
echo "$PASS" | docker login "$ACR_HOST" -u "$USER" --password-stdin 2>&1 | tail -1
docker push "$REF" > /tmp/.helmop_push.log 2>&1
RC=$?
tail -3 /tmp/.helmop_push.log; rm -f /tmp/.helmop_push.log
echo "PUSH_RC=$RC"
docker logout "$ACR_HOST" >/dev/null 2>&1
[ "$RC" -eq 0 ] || { echo "PUSH_FAILED"; exit 1; }

echo "===== 2. 4 节点从 ACR 拉取 + tag 回原名 ====="
for n in %(nodes)s; do
  echo "--- $n ---"
  ssh -o StrictHostKeyChecking=no -o ConnectTimeout=8 "$n" \
    "ctr -n k8s.io images pull --user '$USER:$PASS' '$REF' 2>&1 | tail -1 && \
     ctr -n k8s.io images tag '$REF' '$TARGET' && echo '$n TAG_OK'" || echo "$n FAILED"
done

echo "===== 3. 终态盘点 ====="
for n in %(nodes)s; do
  HIT=$(ssh -o StrictHostKeyChecking=no -o ConnectTimeout=8 "$n" \
    "ctr -n k8s.io images ls -q name==$TARGET 2>/dev/null" | head -1)
  [ -n "$HIT" ] && echo "$n: OK" || echo "$n: MISSING"
done
"""


def connect() -> paramiko.SSHClient:
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    return client


def run(client: paramiko.SSHClient, label: str, cmd: str, timeout: int) -> str:
    print(f"\n===== {label} =====")
    _, stdout, stderr = client.exec_command(cmd, timeout=timeout)
    out = stdout.read().decode("utf-8", "replace")
    print(out)
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:500])
    return out


def main() -> int:
    if not PASSWORD or not ACR_PASS:
        print("缺少 SERVER_A_PASSWORD / ACR_PASSWORD 环境变量", file=sys.stderr)
        return 2
    script = REMOTE_SCRIPT % {
        "acr_host": ACR_HOST, "acr_repo": ACR_REPO, "acr_user": ACR_USER,
        "acr_pass": ACR_PASS, "tag": TAG, "src": SRC_IMAGE,
        "target": TARGET_IMAGE, "nodes": " ".join(NODES),
    }
    client = connect()
    sftp = client.open_sftp()
    remote_path = "/tmp/.helmop_v040_fix.sh"
    with sftp.file(remote_path, "w") as f:
        f.write(script)
    sftp.chmod(remote_path, 0o600)
    try:
        out = run(client, "推送 ACR + 4 节点拉取/tag", f"bash {remote_path}", 1800)
    finally:
        run(client, "清理远端脚本", f"rm -f {remote_path}; echo CLEAN_DONE", 30)
        sftp.close()
        client.close()
    ok = all(f"{n}: OK" in out for n in NODES)
    print("\n[结果]", "ALL_NODES_OK" if ok else "存在节点未就绪，需复查")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())