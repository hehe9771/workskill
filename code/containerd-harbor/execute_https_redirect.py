# -*- coding: utf-8 -*-
"""强制 HTTPS 执行：ingress 完整现状 → annotate 加 redirect 插件 → 四条 URL 验证。
统一 status_code 308（保 POST 方法，页面 GET 无差别）。改动=3 个 ingress 注解，无重启。"""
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
  -d "{\"username\":\"admin\",\"password\":\"$RANCHER_PWD\",\"description\":\"cc-https-exec\"}" \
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

EXEC_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
NS=snowy-cloud
echo "--- 1. ingress 现状(注解+规则+tls) ---"
for ing in ql-admin-web supplier-admin-web wx-api; do
  echo "== $ing =="
  $K get ingress "$ing" -n $NS -o jsonpath='{.metadata.annotations}' 2>/dev/null; echo
  $K get ingress "$ing" -n $NS -o jsonpath='{.spec.tls}'; echo
  $K get ingress "$ing" -n $NS -o jsonpath='{.spec.rules[*].host}{" -> "}{.spec.rules[*].http.paths[*].backend.service.name}'; echo
done
echo "--- 2. 改动前 HTTP/HTTPS 行为 ---"
for u in http://qladminsuper.juqinglan.com/ https://qladminsuper.juqinglan.com/ \
         http://supplier.juqinglan.com/ https://supplier.juqinglan.com/ \
         http://wx.juqinglan.com/ https://wx.juqinglan.com/api; do
  printf '%s => ' "$u"
  curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 "$u" || echo 失败
done
echo "--- 3. annotate 加 redirect 插件(统一308) ---"
PLUGIN='{"redirect":{"http_to_https":true,"status_code":308}}'
for ing in ql-admin-web supplier-admin-web wx-api; do
  $K annotate ingress "$ing" -n $NS "k8s.apisix.apache.org/plugins=$PLUGIN" --overwrite
done
echo "--- 4. 等待 controller 同步后验证 ---"
sleep 12
for u in http://qladminsuper.juqinglan.com/ https://qladminsuper.juqinglan.com/ \
         http://supplier.juqinglan.com/ https://supplier.juqinglan.com/ \
         http://wx.juqinglan.com/ http://wx.juqinglan.com/api \
         https://wx.juqinglan.com/api; do
  printf '%s => ' "$u"
  curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --max-time 8 "$u" || echo 失败
done
echo "--- 5. POST 308 保方法验证(网关无副作用路径) ---"
curl -s -o /dev/null -w 'POST /api => %{http_code} loc=%{redirect_url}\n' --max-time 8 \
  -X POST -H 'Content-Type: application/json' -d '{}' http://wx.juqinglan.com/api || echo 失败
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
    with sftp.file("/tmp/https_exec.sh", "w") as f:
        f.write(EXEC_SH)
    try:
        out = run(client, "kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪")
            return 1
        run(client, "注解与验证",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/https_exec.sh", 180)
    finally:
        run(client, "清理临时凭证",
            "rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/make_kc.sh /tmp/https_exec.sh; "
            "ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null; echo CLEAN_DONE", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
