#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

echo '############ 安装 master（NAS 100Gi） ############'
helm -n $NS install es-master elastic/elasticsearch --version 7.17.3 -f "$V/es-master-values.yaml" 2>&1 \
  | grep -vE '^WARNING' | grep -E 'STATUS|Error|error' | head -3

for i in $(seq 1 30); do
  R=$($K -n $NS get pods -l app=elasticsearch-master --no-headers 2>/dev/null | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*10))s  master 就绪 $R/3"
  [ "$R" -ge 3 ] && break
  sleep 10
done

echo
echo '=== Pod ==='
$K -n $NS get pods -o wide 2>&1
echo '=== PVC ==='
$K -n $NS get pvc 2>&1
echo '=== 异常事件 ==='
$K -n $NS get events --sort-by=.lastTimestamp 2>&1 | grep -iE 'failed|error|denied' | tail -6 || echo '  无'