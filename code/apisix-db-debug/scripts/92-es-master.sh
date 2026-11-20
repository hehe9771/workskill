#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

echo '############ 安装 master ############'
helm -n $NS uninstall es-master >/dev/null 2>&1 || true
helm -n $NS install es-master elastic/elasticsearch --version 7.17.3 -f "$V/es-master-values.yaml" 2>&1 | tail -8

echo
echo '############ 等待 3 个 master 就绪（最多 300s） ############'
for i in $(seq 1 30); do
  OUT=$($K -n $NS get pods -l app=elasticsearch-master --no-headers 2>/dev/null)
  READY=$(echo "$OUT" | grep -c '1/1' || true)
  echo "  T+$((i*10))s  就绪 $READY/3"
  [ "$READY" -ge 3 ] && break
  sleep 10
done
echo '--- Pod 状态 ---'
$K -n $NS get pods -o wide 2>&1
echo '--- PVC ---'
$K -n $NS get pvc 2>&1

echo
echo '############ 集群健康 ############'
PASS=$( $K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d )
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cluster/health?pretty' 2>&1 | head -15
echo '--- 节点角色 ---'
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cat/nodes?v' 2>&1 | head -10