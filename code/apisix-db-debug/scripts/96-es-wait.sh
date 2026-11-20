#!/bin/bash
K=/usr/bin/kubectl
NS=es
for i in $(seq 1 30); do
  TOTAL=$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)
  READY=$($K -n $NS get pods --no-headers 2>/dev/null | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*10))s  $READY/$TOTAL 就绪"
  [ "$TOTAL" -ge 9 ] && [ "$READY" -ge 9 ] && break
  sleep 10
done

echo
echo '=== Pod ==='
$K -n $NS get pods -o wide 2>&1
echo
echo '=== PVC ==='
$K -n $NS get pvc 2>&1
echo
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
echo '=== 集群健康 ==='
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cluster/health?pretty' 2>/dev/null | head -14
echo '=== 节点清单 ==='
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cat/nodes?v&h=name,ip,node.role,master,disk.avail,heap.percent' 2>/dev/null
echo
echo '=== Service ==='
$K -n $NS get svc 2>&1