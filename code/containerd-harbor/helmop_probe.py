# -*- coding: utf-8 -*-
"""helm-operation ImagePullBackOff 根因探测（只读）：pod 事件错误详情、init容器镜像清单、
节点本地镜像、节点直连 docker.io 可达性。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-helmop\"}" \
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

PROBE_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
echo "--- 1. helm-operation pod 现状 ---"
$K get pods -n cattle-system -o wide | grep -E 'NAME|helm-operation' | head -8
echo "--- 2. pod 镜像清单与 job 归属 ---"
for p in $($K get pods -n cattle-system -o name | grep helm-operation | head -2); do
  echo "== $p =="
  $K get "$p" -n cattle-system -o jsonpath='{.spec.initContainers[*].image}{" | main: "}{.spec.containers[*].image}'; echo
  $K get "$p" -n cattle-system -o jsonpath='{.metadata.labels.helm\.windmajor\.io/operation-name}{" "}{.metadata.ownerReferences[0].name}'; echo
done
echo "--- 3. 拉取失败错误详情(events) ---"
for p in $($K get pods -n cattle-system -o name | grep helm-operation | head -2); do
  echo "== $p =="
  $K describe "$p" -n cattle-system | sed -n '/^Events:/,$p' | grep -iE 'pull|image|back-off|err' | head -8
done
echo "--- 4. prod01 本地相关镜像 ---"
crictl images 2>/dev/null | grep -iE 'rancher/shell|klipper|helm' | head -8 || echo "prod01 无相关本地镜像"
echo "--- 5. prod03 本地相关镜像 ---"
ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod03 'crictl images 2>/dev/null | grep -iE "rancher/shell|klipper|helm" | head -8' || echo "prod03 查询失败"
echo "--- 6. prod01 直连 docker.io 测试 ---"
curl -s -o /dev/null -w 'registry-1.docker.io => %{http_code}\n' --max-time 8 https://registry-1.docker.io/v2/ || echo "docker.io 不可达(超时)"
echo "--- 7. Rancher chart 操作来源(哪个 release 在重试) ---"
$K get jobs -n cattle-system --sort-by=.metadata.creationTimestamp 2>/dev/null | tail -5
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
    with sftp.file("/tmp/helmop_probe.sh", "w") as f:
        f.write(PROBE_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "helm-operation 根因探测",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/helmop_probe.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/helmop_probe.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
