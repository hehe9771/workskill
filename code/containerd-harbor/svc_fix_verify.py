# -*- coding: utf-8 -*-
"""修复 nodeport svc 空 endpoints：确认 endpoints 为空后，selector 对齐 Helm 原生 label，复测三处可达性。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-svc-fix\"}" \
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
NS=ingress-apisix
echo "--- 修正 selector(null 删旧 key + Helm 双 label) ---"
$K patch svc apisix-dashboard-nodeport -n $NS --type merge \
  -p '{"spec":{"selector":{"workload.user.cattle.io/workloadselector":null,"app.kubernetes.io/instance":"apisix","app.kubernetes.io/name":"dashboard"}}}'
sleep 5
printf 'patch 后 selector: '
$K get svc apisix-dashboard-nodeport -n $NS -o jsonpath='{.spec.selector}'; echo
printf 'endpoints: '
$K get endpoints apisix-dashboard-nodeport -n $NS -o jsonpath='{.subsets[*].addresses[*].ip}' 2>/dev/null; echo
echo "--- 复测 ---"
printf 'prod02 本机 32244: '
ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no prod02 \
  'curl -s -o /dev/null -w "HTTP %{http_code}" --max-time 5 http://127.0.0.1:32244/' ; echo
printf 'A -> prod02 32244: '
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 6 http://172.28.154.40:32244/ || echo 失败
printf 'A -> prod01 32244: '
curl -s -o /dev/null -w 'HTTP %{http_code}\n' --max-time 6 http://172.28.154.39:32244/ || echo 失败
echo "--- dashboard 页面标题确认 ---"
curl -s --max-time 6 http://172.28.154.40:32244/ | grep -oE '<title>[^<]*</title>' || echo 无title
"""


def run(client, label, cmd, timeout):
    print(f"\n===== {label} =====")
    _, stdout, stderr = client.exec_command(cmd, timeout=timeout)
    out = stdout.read().decode("utf-8", "replace")
    print(out)
    err = stderr.read().decode("utf-8", "replace")
    if err.strip():
        print("[stderr]", err[:600])
    return out


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/make_kc.sh", "w") as f:
        f.write(KC_SH)
    with sftp.file("/tmp/svc_fix.sh", "w") as f:
        f.write(FIX_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "endpoints 修复与复测",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/svc_fix.sh", 120)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/svc_fix.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
