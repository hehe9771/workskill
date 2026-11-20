# -*- coding: utf-8 -*-
"""跳转不生效分层定位：pod内9080自测 → 节点间nodeport → 数据面路由清单确认。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-locate\"}" \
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

LOCATE_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
NS=ingress-apisix
KEY='edd1c9f034335f136f87ad84b625c8fa'
APISIX_POD=$($K get pods -n $NS -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -vE 'etcd|dashboard|controller' | head -1)
APISIX_NODE=$($K get pod "$APISIX_POD" -n $NS -o jsonpath='{.spec.nodeName}')
APISIX_NODE_IP=$($K get node "$APISIX_NODE" -o jsonpath='{.status.addresses[?(@.type=="InternalIP")].address}')
echo "apisix pod=$APISIX_POD node=$APISIX_NODE ip=$APISIX_NODE_IP"

echo "--- 1. pod 内 9080 自测(Host 头, 最接近数据面) ---"
printf 'http 9080 qladminsuper => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 \
  -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/ 2>/dev/null
printf 'http 9080 wx POST /api => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -X POST \
  -H 'Host: wx.juqinglan.com' -H 'Content-Type: application/json' -d '{}' http://127.0.0.1:9080/api 2>/dev/null

echo "--- 2. 数据面视角路由清单(admin api GET 全量) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 6 \
  'http://127.0.0.1:9180/apisix/admin/routes' -H "X-API-KEY: $KEY" 2>/dev/null | head -c 300; echo

echo "--- 3. pod 内 curl 完整响应头(看跳转细节) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s -D - -o /dev/null --max-time 6 \
  -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/ 2>/dev/null | head -12

echo "--- 4. 节点间 nodeport(prod01 -> prod04 物理 IP:30444) ---"
printf 'http prod04:30444 qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 \
  -H 'Host: qladminsuper.juqinglan.com' "http://$APISIX_NODE_IP:30444/"
echo "--- 5. 任意节点 nodeport(prod01 自身物理 IP:30444) ---"
printf 'http prod01:30444 qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 \
  -H 'Host: qladminsuper.juqinglan.com' 'http://172.28.154.39:30444/'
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
    with sftp.file("/tmp/locate.sh", "w") as f:
        f.write(LOCATE_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "分层定位",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/locate.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/locate.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
