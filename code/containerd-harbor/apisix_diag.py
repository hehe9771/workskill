# -*- coding: utf-8 -*-
"""诊断 https 000/404：TLS 错误细分、APISIX 路由与 ssl 对象 dump、pod 状态、etcd 对照。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-diag\"}" \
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

DIAG_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
echo "--- 1. apisix pod 状态(是否滚动) ---"
$K get pods -n ingress-apisix -o wide | grep -E 'apisix |apisix-'
echo "--- 2. https 000 错误细分(qladminsuper) ---"
curl -v --max-time 8 https://qladminsuper.juqinglan.com/ 2>&1 | grep -E 'Trying|Connected|SSL|error|refused|timeout|HTTP/' | head -10
echo "--- 3. https 404 细分(wx) ---"
curl -v --max-time 8 https://wx.juqinglan.com/ 2>&1 | grep -E 'Trying|Connected|SSL|subject:|HTTP/|error' | head -10
echo "--- 4. APISIX admin api: ssl 对象 ---"
APISIX_POD=$($K get pods -n ingress-apisix -o name | grep -E 'apisix-[0-9a-z]' | head -1)
KEY=edd1c9f034335f136f87ad84b625c8fa
$K exec "$APISIX_POD" -n ingress-apisix -- curl -s "http://127.0.0.1:9180/apisix/admin/ssl" -H "X-API-KEY: $KEY" 2>/dev/null | python -m json.tool 2>/dev/null | grep -E '"id"|"sn"|"key"|juqinglan' | head -20 || echo "ssl dump 失败"
echo "--- 5. APISIX admin api: 路由(含 juqinglan 的) ---"
$K exec "$APISIX_POD" -n ingress-apisix -- curl -s "http://127.0.0.1:9180/apisix/admin/routes" -H "X-API-KEY: $KEY" 2>/dev/null > /tmp/routes.json
python - <<'PYEOF'
import json
try:
    d = json.load(open('/tmp/routes.json'))
except Exception as e:
    print("routes.json 解析失败:", e); raise SystemExit
nodes = d.get("data", {}).get("list", d.get("data", []))
if isinstance(nodes, dict):
    nodes = list(nodes.values())
count = 0
for r in nodes:
    node = r.get("value", r)
    hosts = node.get("hosts") or node.get("host") or []
    uris = node.get("uris") or node.get("uri") or []
    label = node.get("name") or node.get("id")
    text = json.dumps(node, ensure_ascii=False)
    if "juqinglan" in text or "juqinglan" in str(label):
        count += 1
        print(f"== {label} ==")
        print("  id:", node.get("id"), "| labels:", node.get("labels"))
        print("  hosts:", hosts, "| uris:", uris)
        print("  plugins:", list((node.get("plugins") or {}).keys()))
        print("  upstream:", (node.get("upstream") or {}).get("nodes"))
PYEOF
echo "匹配路由数: $count"
echo "--- 6. etcd 里 ssl/路由原始键(辅助) ---"
$K exec apisix-etcd-0 -n ingress-apisix -- etcdctl get / --prefix --keys-only 2>/dev/null | grep -E 'ssl|routing' | grep juqinglan | head -10 || echo "etcdctl 查询无果或不可用"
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
    with sftp.file("/tmp/diag.sh", "w") as f:
        f.write(DIAG_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "APISIX 路由/SSL 现状诊断",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/diag.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/diag.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
