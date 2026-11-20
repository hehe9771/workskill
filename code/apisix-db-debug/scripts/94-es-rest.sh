#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

for rel in es-data:es-data-values.yaml es-client:es-client-values.yaml es-kibana:es-kibana-values.yaml; do
  name=${rel%%:*}; file=${rel##*:}
  echo "############ 安装 $name ############"
  helm -n $NS uninstall "$name" >/dev/null 2>&1 || true
  helm -n $NS install "$name" elastic/${name#es-} --version 7.17.3 -f "$V/$file" 2>&1 | grep -E 'STATUS|REVISION|Error' | head -3
done

echo
echo '############ 等待全部 Pod 就绪（最多 600s） ############'
for i in $(seq 1 60); do
  TOTAL=$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)
  READY=$($K -n $NS get pods --no-headers 2>/dev/null | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*10))s  $READY/$TOTAL 就绪"
  [ "$TOTAL" -ge 9 ] && [ "$READY" -ge 9 ] && break
  sleep 10
done

echo
echo '############ Pod 状态 ############'
$K -n $NS get pods -o wide 2>&1
echo
echo '############ PVC ############'
$K -n $NS get pvc 2>&1

echo
echo '############ 集群健康 ############'
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cluster/health?pretty' 2>/dev/null | head -14
echo '--- 节点清单 ---'
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cat/nodes?v&h=name,ip,node.role,master,disk.avail,heap.percent' 2>/dev/null

echo
echo '############ Service ############'
$K -n $NS get svc 2>&1