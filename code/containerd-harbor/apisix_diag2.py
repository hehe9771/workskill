# -*- coding: utf-8 -*-
"""补诊断：APISIX admin API dump(经 ClusterIP) + DNS 权威解析。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-diag2\"}" \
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

DIAG2_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
KEY=edd1c9f034335f136f87ad84b625c8fa
echo "--- 1. APISIX admin API 连通 ---"
curl -s -o /dev/null -w '%{http_code}\n' --max-time 6 -H "X-API-KEY: $KEY" \
  http://192.168.134.90:9180/apisix/admin/routes || echo 失败
echo "--- 2. 路由摘要(juqinglan 相关) ---"
curl -s --max-time 8 -H "X-API-KEY: $KEY" http://192.168.134.90:9180/apisix/admin/routes > /tmp/routes.json
python - <<'PYEOF'
import json
d = json.load(open('/tmp/routes.json'))
nodes = d.get("data", {}).get("list", [])
if not nodes and isinstance(d.get("data"), list):
    nodes = d["data"]
total = 0
for r in nodes:
    node = r.get("value", r)
    text = json.dumps(node, ensure_ascii=False)
    total += 1
    if "juqinglan" in text:
        hosts = node.get("hosts") or node.get("host") or ""
        uris = node.get("uris") or node.get("uri") or ""
        print("==", node.get("name") or node.get("id"), "==")
        print("  hosts:", hosts, "| uris:", uris)
        print("  plugins:", list((node.get("plugins") or {}).keys()))
        ups = node.get("upstream") or {}
        print("  upstream:", ups.get("nodes"), "type:", ups.get("type"))
print("APISIX 路由总数:", total)
PYEOF
echo "--- 3. ssl 对象摘要 ---"
curl -s --max-time 8 -H "X-API-KEY: $KEY" http://192.168.134.90:9180/apisix/admin/ssl > /tmp/ssl.json
python - <<'PYEOF'
import json
d = json.load(open('/tmp/ssl.json'))
nodes = d.get("data", {}).get("list", [])
if not nodes and isinstance(d.get("data"), list):
    nodes = d["data"]
for r in nodes:
    node = r.get("value", r)
    print("== ssl ==", node.get("id"))
    print("  snis:", node.get("snis"))
    print("  cert 主题行片段:", (node.get("cert") or "")[:120].replace("\n", " | ")[:120])
PYEOF
rm -f /tmp/routes.json /tmp/ssl.json
echo "--- 4. DNS 解析(A 机 dig) ---"
for h in qladminsuper.juqinglan.com supplier.juqinglan.com wx.juqinglan.com; do
  printf '%s => ' "$h"
  dig +short "$h" 2>/dev/null | tr '\n' ' ' || getent hosts "$h"
  echo
done
echo "--- 5. SLB 47.99.229.241 直连验证(Host 头) ---"
for h in qladminsuper.juqinglan.com wx.juqinglan.com; do
  printf 'https 47.99.229.241 SNI=%s => ' "$h"
  curl -sk -o /dev/null -w '%{http_code}\n' --max-time 8 --resolve "$h:443:47.99.229.241" "https://$h/"
  printf 'http  47.99.229.241 Host=%s => ' "$h"
  curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 -H "Host: $h" "http://47.99.229.241/"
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
    with sftp.file("/tmp/diag2.sh", "w") as f:
        f.write(DIAG2_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "APISIX 内部状态 + DNS + SLB 直连",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/diag2.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/diag2.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
