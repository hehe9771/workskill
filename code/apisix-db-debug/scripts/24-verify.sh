#!/bin/bash
K=/usr/bin/kubectl
NS=ingress-apisix
echo '=== 当前 Pod ==='
timeout 20 $K -n $NS get pods -o wide 2>&1
echo
echo '=== etcd 健康 ==='
timeout 20 $K -n $NS exec apisix-etcd-0 -- etcdctl --endpoints=http://127.0.0.1:2379 endpoint health 2>&1 | head -5
echo '--- 集群成员 ---'
timeout 20 $K -n $NS exec apisix-etcd-0 -- etcdctl --endpoints=http://127.0.0.1:2379 member list 2>&1 | head -6
echo
echo '=== etcd Service Endpoints ==='
timeout 15 $K -n $NS get endpoints apisix-etcd 2>&1
echo
echo '=== dashboard 最近日志 ==='
timeout 20 $K -n $NS logs apisix-dashboard-6c7fd96775-gg62j --tail=15 2>&1 | tail -15
echo
echo '=== dashboard 状态 ==='
timeout 15 $K -n $NS get pod apisix-dashboard-6c7fd96775-gg62j -o wide 2>&1
echo
echo '=== 等待 dashboard 恢复（最多 6 分钟） ==='
for i in $(seq 1 18); do
  st=$($K -n $NS get pods --no-headers 2>/dev/null | awk '{print $2"/"$3}' | paste -sd' ')
  echo "T+$((i*20))s  $st"
  if $K -n $NS get pods --no-headers 2>/dev/null | grep -q 'dashboard.*1/1'; then
    echo ">>> dashboard 已恢复"
    break
  fi
  sleep 20
done
echo
echo '=== 最终状态 ==='
timeout 20 $K -n $NS get pods 2>&1