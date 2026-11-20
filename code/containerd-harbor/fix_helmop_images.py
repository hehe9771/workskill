# -*- coding: utf-8 -*-
"""helm-operation 镜像修复：完整镜像清单 → 节点从国内源(阿里ACR/daocloud)拉取 → tag 回原名 → 让 pod 恢复。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-imgfix\"}" \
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

FIX_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
echo "--- 1. helm-operation pod 完整镜像清单与状态 ---"
for p in $($K get pods -n cattle-system -o name | grep helm-operation); do
  echo "== $p =="
  $K get "$p" -n cattle-system -o jsonpath='init: {.spec.initContainers[*].image}{"\nmain: "}{.spec.containers[*].image}{"\n"}'; echo
done
echo "--- 2. 拉取失败的具体错误 ---"
for p in $($K get pods -n cattle-system -o name | grep helm-operation); do
  echo "== $p =="
  $K describe "$p" -n cattle-system | sed -n '/^Events:/,$p' | grep -iE 'Failed|pulling|pull image|Back-off' | tail -4
done
echo "--- 3. prod01 本地是否有 shell/klipper ---"
crictl images 2>/dev/null | grep -iE 'shell|klipper' || echo "prod01 无本地缓存"
echo "--- 4. 尝试国内源拉取 rancher/shell:v0.4.0 ---"
for src in \
  'registry.cn-hangzhou.aliyuncs.com/rancher/shell:v0.4.0' \
  'docker.m.daocloud.io/rancher/shell:v0.4.0'; do
  echo "尝试: $src"
  if timeout 120 crictl pull "$src" 2>&1 | tail -1; then
    echo "OK_SRC=$src"
    break
  fi
done
echo "--- 5. 列出已拉到的镜像，tag 回原镜像名 ---"
crictl images | grep -E 'shell' | grep -v 'docker.io/rancher/shell' | head -3
NEW=$(crictl images -q 2>/dev/null; crictl images | grep -oE '[^ ]*rancher/shell:v0\.4\.0' | grep -v '^docker.io' | head -1)
if [ -n "$NEW" ]; then
  echo "tag: $NEW -> docker.io/rancher/shell:v0.4.0"
  ctr -n k8s.io images tag "$NEW" docker.io/rancher/shell:v0.4.0 && echo TAG_OK
else
  echo "未拉到可用源，待处理"
fi
echo "--- 6. 确认 k8s.io ns 中原镜像名可见 ---"
crictl images | grep 'docker.io/rancher/shell' | head -3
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
    with sftp.file("/tmp/imgfix.sh", "w") as f:
        f.write(FIX_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "镜像清单确认 + 国内源拉取 + tag",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/imgfix.sh", 420)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/imgfix.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
