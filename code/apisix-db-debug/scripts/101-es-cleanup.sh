#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es

echo '############ 1. 卸载剩余 release（不带 --wait） ############'
for r in es-client es-data es-master; do
  helm -n $NS uninstall "$r" 2>&1 | grep -v '^WARNING' | tail -2
done
helm -n $NS list --all 2>/dev/null | grep -v '^WARNING'

echo
echo '############ 2. 等待资源消失 ############'
for i in $(seq 1 30); do
  P=$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)
  S=$($K -n $NS get sts --no-headers 2>/dev/null | wc -l)
  echo "  T+$((i*5))s  pods=$P sts=$S"
  [ "$P" -eq 0 ] && [ "$S" -eq 0 ] && break
  sleep 5
done

if [ "$($K -n $NS get pods --no-headers 2>/dev/null | wc -l)" -gt 0 ]; then
  echo '  Pod 未自动消失，强制删除'
  $K -n $NS delete pods --all --grace-period=0 --force 2>&1 | tail -3
  sleep 5
fi
[ "$($K -n $NS get sts --no-headers 2>/dev/null | wc -l)" -gt 0 ] && $K -n $NS delete sts --all 2>&1 | tail -3
[ "$($K -n $NS get deploy --no-headers 2>/dev/null | wc -l)" -gt 0 ] && $K -n $NS delete deploy --all 2>&1 | tail -3

echo
echo '############ 3. 删除 PVC ############'
$K -n $NS delete pvc --all --wait=true --timeout=120s 2>&1 | tail -8
$K -n $NS get pvc 2>&1 | tail -3

echo
echo '############ 4. 删除 PV ############'
PVS=$($K get pv -o custom-columns=NAME:.metadata.name,NS:.spec.claimRef.namespace --no-headers 2>/dev/null | awk '$2=="'"$NS"'" {print $1}')
echo "  待删: ${PVS:-无}"
[ -n "$PVS" ] && echo "$PVS" | xargs -r $K delete pv --wait=true --timeout=120s 2>&1 | tail -8
echo '--- 剩余 PV ---'
$K get pv 2>&1 | grep -c "d-bp" || echo 0