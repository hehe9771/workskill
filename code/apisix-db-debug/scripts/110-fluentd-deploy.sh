#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
D=/export/install/fluentd

echo '############ 1. 命名空间与 RBAC ############'
$K apply -f "$D/01-rbac.yaml" 2>&1

echo
echo '############ 2. 凭据 Secret（从 es 命名空间复制） ############'
U=$($K -n es get secret elastic-credentials -o jsonpath='{.data.username}' | base64 -d)
P=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
$K -n kube-logging create secret generic elastic-credentials \
  --from-literal=username="$U" --from-literal=password="$P" \
  --dry-run=client -o yaml | $K apply -f - 2>&1

echo
echo '############ 3. ConfigMap ############'
$K apply -f "$D/02-configmap-fluentdall.yaml" 2>&1
$K apply -f "$D/03-configmap-kube.yaml" 2>&1
$K apply -f "$D/04-configmap-confd.yaml" 2>&1

echo
echo '############ 4. DaemonSet ############'
$K apply -f "$D/05-daemonset.yaml" 2>&1

echo
echo '############ 5. 等待 Pod 就绪 ############'
for i in $(seq 1 24); do
  OUT=$($K -n kube-logging get pods --no-headers 2>/dev/null)
  T=$(echo "$OUT" | wc -l); R=$(echo "$OUT" | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*5))s  $R/$T"
  [ "$T" -ge 4 ] && [ "$R" -ge 4 ] && break
  sleep 5
done

echo
echo '=== Pod ==='
$K -n kube-logging get pods -o wide 2>&1
echo
echo '=== 启动日志（前 40 行） ==='
POD=$($K -n kube-logging get pods -o name 2>/dev/null | head -1)
echo "  取样: $POD"
$K -n kube-logging logs "$POD" --tail=40 2>&1 | tail -40