# -*- coding: utf-8 -*-
"""helm-operation 镜像修复2：从阿里云ACR(fhzb-hubdocker/rancher官方)拉 shell:v0.4.0，
tag 回 docker.io 原名，4 台节点全覆盖，删 pod 触发立即重建。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
CLUSTER_ID = "c-cldj6"

KC_SH = r"""#!/bin/bash
set -e
RANCHER_PWD='ROAOwIHmZyMsbAMf'
TOKEN=$(curl -sk --max-time 15 -X POST 'https://127.0.0.1:443/v3-public/localProviders/local?action=login' \
  -H 'Content-Type: application/json' \
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-imgfix2\"}" \
  | grep -o '"token":"[^"]*"' | head -1 | cut -d'"' -f4)
[ -n "$TOKEN" ] || { echo LOGIN_FAILED; exit 1; }
umask 077; echo "$TOKEN" > /tmp/.cc_token
curl -sk --max-time 15 -X POST 'https://127.0.0.1:443/v3/clusters/""" + CLUSTER_ID + r"""?action=generateKubeconfig' \
  -H "Authorization: Bearer $TOKEN" > /tmp/kc_resp.json
python -c "import json;print(json.load(open('/tmp/kc_resp.json'))['config'])" > /tmp/rancher-kc.yaml 2>/dev/null \
  || python3 -c "import json;print(json.load(open('/tmp/kc_resp.json'))['config'])" > /tmp/rancher-kc.yaml
chmod 600 /tmp/rancher-kc.yaml; rm -f /tmp/kc_resp.json
grep -q 'certificate-authority-data' /tmp/rancher-kc.yaml || { echo KC_BAD; exit 1; }
scp -q -o StrictHostKeyChecking=no /tmp/rancher-kc.yaml prod01:/tmp/rancher-kc.yaml
ssh -o StrictHostKeyChecking=no prod01 'chmod 600 /tmp/rancher-kc.yaml'
echo KUBECONFIG_READY
"""

PULL_SH = r"""#!/bin/bash
if crictl images 2>/dev/null | grep 'docker.io/rancher/shell' | grep -q 'v0.4.0'; then
  echo "ALREADY_HAVE v0.4.0"; exit 0
fi
for src in \
  'registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-shell-v0.4.0' \
  'registry.cn-hangzhou.aliyuncs.com/rancher/shell:v0.4.0'; do
  echo "尝试: $src"
  if crictl pull "$src" 2>&1 | tail -2; then :; fi
  if crictl images 2>/dev/null | grep -q "$(echo $src | sed 's/.*\///;s/:.*//;s/^/ /')$(echo $src | grep -oE ':.*$' | tr -d ':')" ; then :; fi
  # 直接判定：引用是否存在于 ctr
  if ctr -n k8s.io images ls -q name=="$src" 2>/dev/null | grep -q . ; then
    echo "PULLED=$src"
    ctr -n k8s.io images tag "$src" docker.io/rancher/shell:v0.4.0 && echo TAG_OK
    exit 0
  fi
done
echo "ALL_SOURCES_FAILED"
"""

FIX_SH = r"""#!/bin/bash
# 主控脚本在 A 上执行（A 有 prod0X 的 hosts 与免密）
echo "===== 分发执行：4 节点拉镜像 + tag ====="
for n in prod01 prod02 prod03 prod04; do
  echo "--- $n ---"
  ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" 'bash -s' < /tmp/pull_one.sh
done
echo "===== prod01 上的 kubectl：删除失败 pod 触发立即重建 ====="
ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod01 \
  'K="kubectl --kubeconfig /tmp/rancher-kc.yaml"; \
   $K delete pods -n cattle-system $($K get pods -n cattle-system -o name | grep helm-operation | cut -d/ -f2) --wait=false 2>&1 | tail -3; \
   sleep 25; \
   $K get pods -n cattle-system -o wide | grep helm-operation'
echo "===== 完成 ====="
"""


def run(client, label, cmd, timeout):
    print(f"\n===== {label} =====")
    _, stdout, stderr = client.exec_command(cmd, timeout=timeout)
    out = stdout.read().decode("utf-8", "replace")
    print(out)
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:500])
    return out


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/make_kc.sh", "w") as f:
        f.write(KC_SH)
    with sftp.file("/tmp/pull_one.sh", "w") as f:
        f.write(PULL_SH)
    with sftp.file("/tmp/fix_all.sh", "w") as f:
        f.write(FIX_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "4 节点拉镜像 + tag + 删 pod 重建",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/fix_all.sh", 1500)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/pull_one.sh /tmp/fix_all.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
