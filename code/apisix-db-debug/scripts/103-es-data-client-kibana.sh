#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

echo '############ 安装 data（NAS 1Ti） ############'
helm -n $NS install es-data elastic/elasticsearch --version 7.17.3 -f "$V/es-data-values.yaml" 2>&1 | grep -E 'STATUS|Error|error' | head -3
echo '############ 安装 client ############'
helm -n $NS install es-client elastic/elasticsearch --version 7.17.3 -f "$V/es-client-values.yaml" 2>&1 | grep -E 'STATUS|Error|error' | head -3
echo '############ 安装 kibana ############'
helm -n $NS install es-kibana elastic/kibana --version 7.17.3 -f "$V/es-kibana-values.yaml" 2>&1 | grep -E 'STATUS|Error|error' | head -3

echo
echo '############ 等待 9 个 Pod 就绪（最多 420s） ############'
for i in $(seq 1 42); do
  T=$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)
  R=$($K -n $NS get pods --no-headers 2>/dev/null | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*10))s  $R/$T"
  [ "$T" -ge 9 ] && [ "$R" -ge 9 ] && break
  sleep 10
done

echo
echo '=== Pod ==='
$K -n $NS get pods -o wide 2>&1
echo '=== PVC ==='
$K -n $NS get pvc 2>&1 | awk '{print $1,$2,$3,$4,$6}'
echo '=== 集群健康 ==='
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cluster/health?pretty' 2>/dev/null | head -10
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cat/nodes?v&h=name,node.role,master,disk.avail' 2>/dev/null