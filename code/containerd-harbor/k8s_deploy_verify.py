# -*- coding: utf-8 -*-
"""K8s 端到端验证：Rancher 生成 prod 集群(c-cldj6) kubeconfig → snowy-cloud 建 Deployment
拉私有库镜像 → rollout 等待 → 捕获拉取事件 → 清理临时凭证(kubeconfig/token)。
部署保留；验证的是完整链路 kubelet→CRI→Harbor。"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
CLUSTER_ID = "c-cldj6"

KC_SH = r"""#!/bin/bash
set -e
TOKEN=$(cat /tmp/.cc_token)
RESP=$(curl -sk --max-time 15 -X POST \
  'https://127.0.0.1:443/v3/clusters/""" + CLUSTER_ID + r"""?action=generateKubeconfig' \
  -H "Authorization: Bearer $TOKEN")
echo "$RESP" > /tmp/kc_resp.json
python -c "import json;print(json.load(open('/tmp/kc_resp.json'))['config'])" > /tmp/rancher-kc.yaml 2>/dev/null \
  || python3 -c "import json;print(json.load(open('/tmp/kc_resp.json'))['config'])" > /tmp/rancher-kc.yaml
chmod 600 /tmp/rancher-kc.yaml
rm -f /tmp/kc_resp.json
if ! grep -q 'certificate-authority-data' /tmp/rancher-kc.yaml; then
  echo "KUBECONFIG 内容异常:"; head -c 400 /tmp/rancher-kc.yaml; exit 1
fi
echo "kubeconfig 生成 OK(前3行):"; head -3 /tmp/rancher-kc.yaml
scp -q -o StrictHostKeyChecking=no /tmp/rancher-kc.yaml prod01:/tmp/rancher-kc.yaml
ssh -o StrictHostKeyChecking=no prod01 'chmod 600 /tmp/rancher-kc.yaml'
echo KUBECONFIG_READY
"""

DEPLOY_SH = r"""#!/bin/bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
echo "--- namespace ---"
$K get ns snowy-cloud >/dev/null 2>&1 || $K create ns snowy-cloud
$K get ns snowy-cloud
echo "--- apply Deployment ---"
cat > /tmp/pulltest-deploy.yaml <<'EOF'
apiVersion: apps/v1
kind: Deployment
metadata:
  name: pulltest-verify
  namespace: snowy-cloud
  labels:
    app: pulltest-verify
spec:
  replicas: 1
  selector:
    matchLabels:
      app: pulltest-verify
  template:
    metadata:
      labels:
        app: pulltest-verify
    spec:
      containers:
      - name: nginx
        image: 172.28.154.33:8088/library/pulltest:20261106
        imagePullPolicy: Always
        ports:
        - containerPort: 80
EOF
$K apply -f /tmp/pulltest-deploy.yaml
rm -f /tmp/pulltest-deploy.yaml
echo "--- rollout 等待(150s) ---"
$K rollout status deployment/pulltest-verify -n snowy-cloud --timeout=150s || true
echo "--- pod 列表 ---"
$K get pods -n snowy-cloud -l app=pulltest-verify -o wide
echo "--- 拉取事件 ---"
POD=$($K get pods -n snowy-cloud -l app=pulltest-verify -o jsonpath='{.items[0].metadata.name}' 2>/dev/null)
if [ -n "$POD" ]; then
  $K describe pod "$POD" -n snowy-cloud | sed -n '/^Events:/,/^$/p'
fi
"""

CLEAN_SH = r"""#!/bin/bash
rm -f /tmp/rancher-kc.yaml /tmp/.cc_token /tmp/kc_resp.json
ssh -o StrictHostKeyChecking=no prod01 'rm -f /tmp/rancher-kc.yaml' 2>/dev/null
echo CLEAN_DONE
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
    with sftp.file("/tmp/k8s_deploy.sh", "w") as f:
        f.write(DEPLOY_SH)
    try:
        out = run(client, "生成并分发 kubeconfig", "bash /tmp/make_kc.sh", 60)
        if "KUBECONFIG_READY" not in out:
            print("[中止] kubeconfig 未就绪，跳过部署，直接清理")
            return 1
        run(client, "snowy-cloud 部署与验证",
            "ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no prod01 'bash -s' < /tmp/k8s_deploy.sh",
            240)
    finally:
        run(client, "清理临时凭证", "bash /tmp/clean.sh", 60)
        sftp.close()
        client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
