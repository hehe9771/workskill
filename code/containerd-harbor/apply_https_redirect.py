# -*- coding: utf-8 -*-
"""强制 HTTPS 跳转执行：Admin API 建 2 条独立跳转路由(vars scheme==http + priority 1000)，
nodeport + SLB 双路径验证。路由不带 controller 标签，回滚=DELETE。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-redirect\"}" \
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

APPLY_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
NS=ingress-apisix
KEY='edd1c9f034335f136f87ad84b625c8fa'
APISIX_POD=$($K get pods -n $NS -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -vE 'etcd|dashboard|controller' | head -1)
echo "APISIX pod: $APISIX_POD"

echo "--- 1. PUT 跳转路由 R1(页面域名, 301) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/force-https-page-domains' \
  -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"force-https-page-domains","hosts":["qladminsuper.juqinglan.com","supplier.juqinglan.com"],"uris":["/*"],"vars":[["scheme","==","http"]],"priority":1000,"plugins":{"redirect":{"http_to_https":true,"ret_code":301}}}'
echo
echo "--- 2. PUT 跳转路由 R2(wx, 308 保POST) ---"
$K exec "$APISIX_POD" -n $NS -- curl -s --max-time 8 -X PUT \
  'http://127.0.0.1:9180/apisix/admin/routes/force-https-wx' \
  -H "X-API-KEY: $KEY" -H 'Content-Type: application/json' \
  -d '{"name":"force-https-wx","host":"wx.juqinglan.com","uris":["/*"],"vars":[["scheme","==","http"]],"priority":1000,"plugins":{"redirect":{"http_to_https":true,"ret_code":308}}}'
echo
echo "--- 3. etcd 确认路由就位 ---"
$K exec apisix-etcd-0 -n $NS -- sh -c 'ETCDCTL_API=3 etcdctl get / --prefix --keys-only' 2>/dev/null | grep -E 'force-https' || echo "未找到!"
echo "--- 4. nodeport 路径验证(prod01 本机) ---"
for t in 'http 127.0.0.1:30444 qladminsuper.juqinglan.com' ; do :; done
printf 'http  qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: qladminsuper.juqinglan.com' http://127.0.0.1:30444/
printf 'https qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve 'qladminsuper.juqinglan.com:32484:127.0.0.1' 'https://qladminsuper.juqinglan.com:32484/'
printf 'http  supplier => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: supplier.juqinglan.com' http://127.0.0.1:30444/
printf 'https supplier => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve 'supplier.juqinglan.com:32484:127.0.0.1' 'https://supplier.juqinglan.com:32484/'
printf 'http  wx / => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -H 'Host: wx.juqinglan.com' http://127.0.0.1:30444/
printf 'http  wx /api POST => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 6 -X POST -H 'Host: wx.juqinglan.com' -H 'Content-Type: application/json' -d '{}' http://127.0.0.1:30444/api
printf 'https wx /api POST => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 -X POST --resolve 'wx.juqinglan.com:32484:127.0.0.1' -H 'Content-Type: application/json' -d '{}' 'https://wx.juqinglan.com:32484/api'
"""

SLB_SH = r"""#!/bin/bash
SLB=47.99.229.241
echo "--- SLB 直连验证(等价公网用户视角) ---"
printf 'http  qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve "qladminsuper.juqinglan.com:80:$SLB" 'http://qladminsuper.juqinglan.com/'
printf 'https qladminsuper => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve "qladminsuper.juqinglan.com:443:$SLB" 'https://qladminsuper.juqinglan.com/'
printf 'http  supplier => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve "supplier.juqinglan.com:80:$SLB" 'http://supplier.juqinglan.com/'
printf 'https supplier => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve "supplier.juqinglan.com:443:$SLB" 'https://supplier.juqinglan.com/'
printf 'http  wx / => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 --resolve "wx.juqinglan.com:80:$SLB" 'http://wx.juqinglan.com/'
printf 'http  wx /api POST => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 -X POST --resolve "wx.juqinglan.com:80:$SLB" -H 'Content-Type: application/json' -d '{}' 'http://wx.juqinglan.com/api'
printf 'https wx /api POST => '
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 -X POST --resolve "wx.juqinglan.com:443:$SLB" -H 'Content-Type: application/json' -d '{}' 'https://wx.juqinglan.com/api'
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
    with sftp.file("/tmp/apply_redirect.sh", "w") as f:
        f.write(APPLY_SH)
    with sftp.file("/tmp/slb_verify.sh", "w") as f:
        f.write(SLB_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        out = run(client, "建路由 + nodeport 验证",
                  "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/apply_redirect.sh", 180)
        run(client, "SLB 直连验证", "bash /tmp/slb_verify.sh", 120)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/apply_redirect.sh /tmp/slb_verify.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
