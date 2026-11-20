# -*- coding: utf-8 -*-
"""探测强制https改法：Ingress 资源现状、controller 版本、APISIX admin key 与路由 dump。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-https-probe\"}" \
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
echo "--- 1. juqinglan 相关 ingress ---"
$K get ingress -A 2>/dev/null | grep -i juqinglan || echo "无 ingress 匹配"
echo "--- 2. juqinglan 相关 ApisixRoute(确认无CRD) ---"
$K get apisixroute -A 2>/dev/null | grep -iE 'juqinglan|NAME' || echo "无 ApisixRoute"
echo "--- 3. ingress 详情 ---"
for ing in $($K get ingress -A -o name 2>/dev/null | grep -iE 'ql-admin|supplier|wx' | head -5); do
  echo "== $ing =="
  $K get "$ing" -o yaml 2>/dev/null | grep -vE 'creationTimestamp|resourceVersion|uid:|managedFields|annotations:|\"kubectl.kubernetes.io|deployment.cluster' | sed -n '1,80p'
done
echo "--- 4. ingress-controller 版本 ---"
$K get deploy -n ingress-apisix apisix-ingress-controller -o yaml 2>/dev/null | grep -E 'image:|args:' -A1 | head -20
echo "--- 5. APISIX admin key ---"
$K get cm -n ingress-apisix -o name | grep -iE 'apisix$|apisix-config' | head -3
$K get cm -n ingress-apisix $( $K get cm -n ingress-apisix -o name | grep -iE 'apisix$' | head -1 | cut -d/ -f2 ) -o yaml 2>/dev/null | grep -B2 -A3 'admin_key' | head -20
echo "--- 6. APISIX 版本 ---"
$K get pods -n ingress-apisix -o wide | grep -E 'apisix-' | head -4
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
    with sftp.file("/tmp/https_probe.sh", "w") as f:
        f.write(PROBE_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "路由管理层探测",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/https_probe.sh", 120)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/https_probe.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
