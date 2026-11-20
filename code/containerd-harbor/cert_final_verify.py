# -*- coding: utf-8 -*-
"""证书归属终审：etcd ssl 键、APISIX 9443 直连握手、pod 内 admin dump、TLS secret 清单。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-cert-final\"}" \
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

CERT_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
echo "--- 1. etcd 全部键里找 ssl ---"
$K exec apisix-etcd-0 -n ingress-apisix -- sh -c 'ETCDCTL_API=3 etcdctl get / --prefix --keys-only' 2>/dev/null | grep -iE 'ssl' | head -10
echo "(空=etcd 无 ssl 键)"
echo "--- 2. etcd /apisix/ssl 前缀值摘要 ---"
$K exec apisix-etcd-0 -n ingress-apisix -- sh -c 'ETCDCTL_API=3 etcdctl get /apisix/ssl --prefix' 2>/dev/null | head -c 600; echo
echo "(空=无 ssl 对象)"
echo "--- 3. APISIX 9443 直连握手(不跳过校验) ---"
curl -v --max-time 8 --resolve 'wx.juqinglan.com:9443:10.40.0.200' https://wx.juqinglan.com:9443/ 2>&1 | grep -E 'Trying|Connected|SSL|subject:|issuer:|error|HTTP/' | head -10
echo "(握手失败=APISIX 9443 无证书)"
echo "--- 4. apisix pod 本机 admin dump ssl ---"
APISIX_POD=$($K get pods -n ingress-apisix -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -v etcd | grep -v dashboard | grep -v controller | head -1)
echo "pod: $APISIX_POD"
$K exec "$APISIX_POD" -n ingress-apisix -- curl -s --max-time 6 'http://127.0.0.1:9180/apisix/admin/ssl' -H 'X-API-KEY: edd1c9f034335f136f87ad84b625c8fa' | head -c 300; echo
echo "--- 5. 全集群 TLS secret 清单 ---"
$K get secret -A 2>/dev/null | grep -iE 'tls|juqinglan' | head -10 || echo "无 tls secret"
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
    with sftp.file("/tmp/cert_final.sh", "w") as f:
        f.write(CERT_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "证书归属终审",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/cert_final.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/cert_final.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
