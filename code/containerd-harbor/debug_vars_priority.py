# -*- coding: utf-8 -*-
"""对照试验定位 vars/priority：建 2 条临时 mock 路由(测完即删)。
T1=无vars+priority1000  T2=有vars(scheme==http)+priority1000 → 看各自是否命中。
T3=mock响应体引用 $scheme 变量直接看 scheme 取值。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-debug\"}" \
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

DEBUG_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
NS=ingress-apisix
KEY='edd1c9f034335f136f87ad84b625c8fa'
APISIX_POD=$($K get pods -n $NS -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -vE 'etcd|dashboard|controller' | head -1)
echo "pod: $APISIX_POD"

echo "--- 建 T1(无vars, p=1000, mock=DEBUG-T1) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/debug-t1' -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"debug-t1","hosts":["qladminsuper.juqinglan.com"],"uris":["/debug-t1"],"priority":1000,"plugins":{"mock":{"delay":0,"response_body":"DEBUG-T1-HIT"}}}'
echo
echo "--- 建 T2(有vars scheme==http, p=1000, mock=DEBUG-T2) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/debug-t2' -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"debug-t2","hosts":["qladminsuper.juqinglan.com"],"uris":["/debug-t2"],"priority":1000,"vars":[["scheme","==","http"]],"plugins":{"mock":{"delay":0,"response_body":"DEBUG-T2-HIT"}}}'
echo
echo "--- 测试(http 请求) ---"
printf 'GET /debug-t1 => '
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/debug-t1
echo
printf 'GET /debug-t2 => '
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/debug-t2
echo
echo "--- T3: mock 响应体直接输出 scheme 变量值 ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/debug-t3' -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"debug-t3","hosts":["qladminsuper.juqinglan.com"],"uris":["/debug-t3"],"priority":1000,"plugins":{"mock":{"delay":0,"response_body":"scheme-is-$scheme"}}}'
echo
printf 'GET /debug-t3 => '
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/debug-t3
echo
echo "--- 清理 T1/T2/T3 ---"
for r in debug-t1 debug-t2 debug-t3; do
  $K exec "$APISIX_POD" -n $NS -- curl -s --max-time 6 -X DELETE \
    "http://127.0.0.1:9180/apisix/admin/routes/$r" -H "X-API-KEY: $KEY" >/dev/null && echo "deleted $r"
done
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
    with sftp.file("/tmp/debug_routes.sh", "w") as f:
        f.write(DEBUG_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "对照试验 T1/T2/T3",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/debug_routes.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/debug_routes.sh /tmp/kc_resp.json; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
