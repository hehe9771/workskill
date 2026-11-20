# -*- coding: utf-8 -*-
"""APISIX admin API 原始 dump（修正解析）：routes/ssl 全量原文截断输出。只读。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-diag3\"}" \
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

DUMP_SH = r"""#!/bin/bash
KEY=edd1c9f034335f136f87ad84b625c8fa
API=http://192.168.134.90:9180/apisix/admin
echo "--- routes 原始(前1200字符) ---"
curl -s --max-time 8 -H "X-API-KEY: $KEY" "$API/routes?truncated=false" | head -c 1200; echo
echo
echo "--- ssl 原始 ---"
curl -s --max-time 8 -H "X-API-KEY: $KEY" "$API/ssl" | head -c 2000; echo
echo
echo "--- 按主机统计路由(用 python 宽松解析) ---"
curl -s --max-time 8 -H "X-API-KEY: $KEY" "$API/routes" > /tmp/r.json
python - <<'PYEOF'
import json
d = json.load(open('/tmp/r.json'))
print("顶层键:", list(d.keys()), "count:", d.get("count"), "total:", d.get("total"))
data = d.get("data")
print("data 类型:", type(data).__name__)
lst = []
if isinstance(data, dict):
    lst = data.get("list", [])
elif isinstance(data, list):
    lst = data
print("条目数:", len(lst))
for r in lst[:30]:
    node = r.get("value", r) if isinstance(r, dict) else {}
    hosts = node.get("hosts") or node.get("host") or ""
    uris = node.get("uris") or node.get("uri") or ""
    if isinstance(hosts, list): hosts = ",".join(map(str, hosts))
    if isinstance(uris, list): uris = ",".join(map(str, uris))
    name = node.get("name") or node.get("id")
    plugins = ",".join((node.get("plugins") or {}).keys()) or "无"
    print(f"  {name} | hosts={hosts} | uris={uris} | plugins={plugins}")
PYEOF
rm -f /tmp/r.json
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
    with sftp.file("/tmp/dump.sh", "w") as f:
        f.write(DUMP_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "admin API 原始 dump",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/dump.sh", 120)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/dump.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
