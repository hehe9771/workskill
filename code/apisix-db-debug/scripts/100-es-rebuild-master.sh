#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

echo '############ 1. 卸载四个 release ############'
for r in es-kibana es-client es-data es-master; do
  helm -n $NS uninstall "$r" --wait --timeout 120s 2>&1 | tail -2
done

echo
echo '############ 2. 等待 Pod 消失 ############'
for i in $(seq 1 24); do
  N=$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)
  echo "  剩余 Pod: $N"
  [ "$N" -eq 0 ] && break
  sleep 5
done

echo
echo '############ 3. 删除 PVC ############'
$K -n $NS delete pvc --all --wait=true 2>&1 | tail -8

echo
echo '############ 4. 删除 PV（Retain 策略不会自动删） ############'
PVS=$($K get pv -o custom-columns=NAME:.metadata.name,NS:.spec.claimRef.namespace --no-headers 2>/dev/null | awk '$2=="'"$NS"'" {print $1}')
echo "  PV: ${PVS:-无}"
[ -n "$PVS" ] && echo "$PVS" | xargs -r $K delete pv --wait=true 2>&1 | tail -8

echo
echo '############ 5. 安装 master（NAS 100Gi） ############'
helm -n $NS install es-master elastic/elasticsearch --version 7.17.3 -f "$V/es-master-values.yaml" 2>&1 | grep -E 'STATUS|Error|error' | head -3

echo
echo '############ 6. 等待 master 就绪（最多 360s） ############'
for i in $(seq 1 36); do
  READY=$($K -n $NS get pods -l app=elasticsearch-master --no-headers 2>/dev/null | awk '$2=="1/1"' | wc -l)
  echo "  T+$((i*10))s  master 就绪 $READY/3"
  [ "$READY" -ge 3 ] && break
  sleep 10
done
$K -n $NS get pods 2>&1
echo '--- PVC ---'
$K -n $NS get pvc 2>&1