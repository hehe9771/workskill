# -*- coding: utf-8 -*-
"""helm-operation 镜像修复3（用户指定流程）：
盘点4节点本地 rancher/shell:v0.4.0 → 有镜像的节点推 fhzb-hubdocker(阿里ACR) →
没镜像的节点从 ACR 拉 + tag 回原名 → 删 pod 重建验证。单一自包含脚本。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-imgfix3\"}" \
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

MAIN_SH = r"""#!/bin/bash
ACR_REF='registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-shell-v0.4.0'
ACR_USER='hnfhzb'
ACR_PASS='%YHN^TGB7ujm'
NODES="prod01 prod02 prod03 prod04"

echo "===== 1. 盘点 4 节点本地 rancher/shell:v0.4.0 ====="
HOLDER=""
for n in $NODES; do
  HIT=$(ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images ls -q name==docker.io/rancher/shell:v0.4.0 2>/dev/null" 2>/dev/null | head -1)
  if [ -n "$HIT" ]; then
    echo "$n: 已有 v0.4.0"
    [ -z "$HOLDER" ] && HOLDER="$n"
  else
    echo "$n: 无"
  fi
done
echo "HOLDER=$HOLDER"

echo "===== 2. 无镜像节点尝试直接从 ACR 拉(云端可能已有) ====="
NEED_PULL=""
for n in $NODES; do
  HAS=$(ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images ls -q name==docker.io/rancher/shell:v0.4.0 2>/dev/null" 2>/dev/null | head -1)
  [ -n "$HAS" ] && continue
  echo "--- $n 从 ACR 拉取 ---"
  ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images pull --user '$ACR_USER:$ACR_PASS' '$ACR_REF' 2>&1 | tail -2" && \
  ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images tag '$ACR_REF' docker.io/rancher/shell:v0.4.0 && echo '$n TAG_OK'" || \
  { echo "$n ACR 拉取失败"; NEED_PULL="$NEED_PULL $n"; }
done

echo "===== 3. 若 ACR 无此镜像: 有镜像节点(HOLDER)推送到 ACR ====="
if [ -n "$NEED_PULL" ] && [ -n "$HOLDER" ]; then
  echo "在 $HOLDER 上 tag + push 到 ACR"
  ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$HOLDER" \
    "ctr -n k8s.io images tag docker.io/rancher/shell:v0.4.0 '$ACR_REF' && \
     ctr -n k8s.io images push --platform linux/amd64 --user '$ACR_USER:$ACR_PASS' '$ACR_REF' 2>&1 | tail -3"
  echo "--- 推送后, 无镜像节点重新拉取 ---"
  for n in $NEED_PULL; do
    echo "--- $n 重新拉取 ---"
    ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
      "ctr -n k8s.io images pull --user '$ACR_USER:$ACR_PASS' '$ACR_REF' 2>&1 | tail -2 && \
       ctr -n k8s.io images tag '$ACR_REF' docker.io/rancher/shell:v0.4.0 && echo '$n TAG_OK'"
  done
fi

echo "===== 4. 终态盘点 ====="
for n in $NODES; do
  HIT=$(ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images ls -q name==docker.io/rancher/shell:v0.4.0 2>/dev/null" 2>/dev/null | head -1)
  [ -n "$HIT" ] && echo "$n: OK" || echo "$n: 仍无镜像!"
done

echo "===== 5. 删除失败 pod 触发重建 ====="
ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod01 \
  'K="kubectl --kubeconfig /tmp/rancher-kc.yaml"; \
   $K delete pods -n cattle-system $($K get pods -n cattle-system -o name | grep helm-operation | cut -d/ -f2) --wait=false 2>&1 | tail -4; \
   sleep 30; \
   $K get pods -n cattle-system -o wide | grep -E "NAME|helm-operation"'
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
    with sftp.file("/tmp/helmop_main.sh", "w") as f:
        f.write(MAIN_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "盘点→推ACR→拉取→tag→重建（用户指定流程）",
            "bash /tmp/helmop_main.sh", 1500)
    finally:
        run(client, "清理临时文件",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/helmop_main.sh /tmp/kc_resp.json; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
