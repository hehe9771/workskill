# -*- coding: utf-8 -*-
"""修复4：A 机从国内源拉 rancher/shell:v0.4.0 → 推 fhzb-hubdocker(ACR) → 4 节点 ACR 拉取+tag。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-imgfix4\"}" \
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

MAIN4_SH = r"""#!/bin/bash
ACR_REF='registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-shell-v0.4.0'
ACR_USER='hnfhzb'
ACR_PASS='%YHN^TGB7ujm'
TARGET='docker.io/rancher/shell:v0.4.0'

echo "===== 1. A 机拉取 v0.4.0(国内源依次尝试) ====="
GOT=""
for src in \
  'registry.cn-hangzhou.aliyuncs.com/rancher/shell:v0.4.0' \
  'docker.m.daocloud.io/rancher/shell:v0.4.0' \
  'docker.1ms.run/rancher/shell:v0.4.0'; do
  echo "--- 尝试 $src ---"
  if docker pull "$src" 2>&1 | tail -2; then :; fi
  if docker image inspect "$src" >/dev/null 2>&1; then
    echo "PULLED=$src"; GOT="$src"; break
  fi
done
if [ -z "$GOT" ]; then echo "全部源失败"; exit 1; fi

echo "===== 2. A 机 tag + 登录 ACR + push ====="
docker tag "$GOT" "$ACR_REF"
echo "$ACR_PASS" | docker login registry.cn-beijing.aliyuncs.com -u "$ACR_USER" --password-stdin 2>&1 | tail -1
docker push "$ACR_REF" 2>&1 | tail -3
docker logout registry.cn-beijing.aliyuncs.com >/dev/null 2>&1

echo "===== 3. 4 节点从 ACR 拉取 + tag 回原名 ====="
for n in prod01 prod02 prod03 prod04; do
  echo "--- $n ---"
  ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images pull --user '$ACR_USER:$ACR_PASS' '$ACR_REF' 2>&1 | tail -1 && \
     ctr -n k8s.io images tag '$ACR_REF' '$TARGET' && echo '$n OK'"
done

echo "===== 4. 终态盘点 ====="
for n in prod01 prod02 prod03 prod04; do
  HIT=$(ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no "$n" \
    "ctr -n k8s.io images ls -q name==$TARGET 2>/dev/null" | head -1)
  [ -n "$HIT" ] && echo "$n: OK" || echo "$n: 仍无镜像!"
done
echo "===== 完成(等待 Rancher 下次重试 chart 操作即恢复) ====="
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
    with sftp.file("/tmp/imgfix4.sh", "w") as f:
        f.write(MAIN4_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "A 拉取→推ACR→4节点拉取+tag",
            "bash /tmp/imgfix4.sh", 1800)
    finally:
        run(client, "清理临时文件",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/imgfix4.sh /tmp/kc_resp.json; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
