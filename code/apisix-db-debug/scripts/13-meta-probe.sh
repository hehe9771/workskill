#!/bin/bash
K=/usr/bin/kubectl
NODE=cn-hangzhou.172.28.154.37
$K -n default delete pod meta-probe --ignore-not-found >/dev/null 2>&1
cat > /tmp/meta-probe.yaml <<'EOF'
apiVersion: v1
kind: Pod
metadata:
  name: meta-probe
  namespace: default
spec:
  hostNetwork: true
  nodeName: cn-hangzhou.172.28.154.37
  restartPolicy: Never
  tolerations:
  - operator: Exists
  containers:
  - name: probe
    image: busybox:1.28
    imagePullPolicy: IfNotPresent
    command: ["sh","-c"]
    args:
    - |
      echo "--- RAM role ---"
      wget -qO- --timeout=3 http://100.100.100.200/latest/meta-data/ram/security-credentials/ ; echo
      echo "--- vpc ---"
      wget -qO- --timeout=3 http://100.100.100.200/latest/meta-data/vpc-id ; echo
      echo "--- vswitch ---"
      wget -qO- --timeout=3 http://100.100.100.200/latest/meta-data/vswitch-id ; echo
      echo "--- instance ---"
      wget -qO- --timeout=3 http://100.100.100.200/latest/meta-data/instance-id ; echo
      echo "--- nas tcp 2049 ---"
      (echo > /dev/tcp/10.67.35.44/2049) 2>&1 && echo NAS_OK || echo NAS_FAIL
EOF
timeout 30 $K apply -f /tmp/meta-probe.yaml 2>&1
sleep 12
echo '=== logs ==='
timeout 20 $K -n default logs meta-probe 2>&1 | head -30
echo '=== phase ==='
timeout 15 $K -n default get pod meta-probe -o jsonpath='{.status.phase}{"\n"}' 2>&1