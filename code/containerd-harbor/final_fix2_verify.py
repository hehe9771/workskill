# -*- coding: utf-8 -*-
"""终修2：redirect + response-rewrite 组合修 Location 端口；R2 uris 加 /api。全量复测。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-final2\"}" \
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

FINAL2_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
NS=ingress-apisix
KEY='edd1c9f034335f136f87ad84b625c8fa'
APISIX_POD=$($K get pods -n $NS -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -vE 'etcd|dashboard|controller' | head -1)
echo "pod: $APISIX_POD"

echo "--- 1. 更新 R1: redirect + response-rewrite(Location=$host$request_uri) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/force-https-page-domains' -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"force-https-page-domains","hosts":["qladminsuper.juqinglan.com","supplier.juqinglan.com"],"uris":["/","/*"],"vars":[["scheme","==","http"]],"priority":1000,"plugins":{"redirect":{"http_to_https":true,"ret_code":301},"response-rewrite":{"headers":{"set":{"Location":"https://$host$request_uri"}}}}}' | head -c 150
echo
echo "--- 2. 更新 R2: 同修 + uris 加 /api + ret 308 ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/force-https-wx' -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"force-https-wx","host":"wx.juqinglan.com","uris":["/","/*","/api"],"vars":[["scheme","==","http"]],"priority":1000,"plugins":{"redirect":{"http_to_https":true,"ret_code":308},"response-rewrite":{"headers":{"set":{"Location":"https://$host$request_uri"}}}}}' | head -c 150
echo
sleep 2
echo "--- 3. pod 内 9080 验证(Location 应无 9443, /api 应 308) ---"
printf 'http  qladminsuper /     => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/
printf 'http  qladminsuper /sub  => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:9080/sub/path
printf 'http  supplier /         => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: supplier.juqinglan.com' http://127.0.0.1:9080/
printf 'http  wx /               => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: wx.juqinglan.com' http://127.0.0.1:9080/
printf 'http  wx /api POST       => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -X POST -H 'Host: wx.juqinglan.com' -H 'Content-Type: application/json' -d '{}' http://127.0.0.1:9080/api
printf 'http  wx /api GET        => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: wx.juqinglan.com' http://127.0.0.1:9080/api
printf 'https qladminsuper /     => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve 'qladminsuper.juqinglan.com:9443:127.0.0.1' 'https://qladminsuper.juqinglan.com:9443/'
printf 'https wx /api POST       => '
$K exec "$APISIX_POD" -n $NS -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 -X POST --resolve 'wx.juqinglan.com:9443:127.0.0.1' -H 'Content-Type: application/json' -d '{}' 'https://wx.juqinglan.com:9443/api'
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
    with sftp.file("/tmp/final2.sh", "w") as f:
        f.write(FINAL2_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "终修2 + pod 内验证",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/final2.sh", 180)
        run(client, "SLB 直连验证(等价公网用户)", """bash -c '
printf "http  qladminsuper /     => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 --resolve "qladminsuper.juqinglan.com:80:47.99.229.241" http://qladminsuper.juqinglan.com/
printf "https qladminsuper /     => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 --resolve "qladminsuper.juqinglan.com:443:47.99.229.241" https://qladminsuper.juqinglan.com/
printf "http  supplier /         => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 --resolve "supplier.juqinglan.com:80:47.99.229.241" http://supplier.juqinglan.com/
printf "https supplier /         => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 --resolve "supplier.juqinglan.com:443:47.99.229.241" https://supplier.juqinglan.com/
printf "http  wx /               => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 --resolve "wx.juqinglan.com:80:47.99.229.241" http://wx.juqinglan.com/
printf "http  wx /api POST       => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 -X POST --resolve "wx.juqinglan.com:80:47.99.229.241" -H "Content-Type: application/json" -d "{}" http://wx.juqinglan.com/api
printf "https wx /api POST       => "; curl -s -o /dev/null -w "%{http_code} loc=%{redirect_url}\\n" --max-time 8 -X POST --resolve "wx.juqinglan.com:443:47.99.229.241" -H "Content-Type: application/json" -d "{}" https://wx.juqinglan.com/api
'""", 120)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/final2.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
