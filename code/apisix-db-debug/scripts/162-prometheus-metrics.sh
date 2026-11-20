#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=cattle-monitoring-system
$K -n $NS port-forward svc/rancher-monitoring-prometheus 19090:9090 >/tmp/pf2.log 2>&1 &
PF=$!
sleep 5

q() {
  local expr="$1" label="$2"
  local v
  v=$(curl -s --max-time 8 --get --data-urlencode "query=$expr" \
      http://127.0.0.1:19090/api/v1/query 2>/dev/null \
      | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    if d.get('status')!='success': print('ERR'); raise SystemExit
    r=d['data']['result']
    print(len(r) if r else 0)
except Exception: print('ERR')
")
  printf '  %-45s -> %s 个时间序列\n' "$label" "$v"
}

echo '=== 关键指标可用性 ==='
q 'up' 'up（采集目标）'
q 'node_uname_info' 'node_uname_info（服务器监控用）'
q 'node_cpu_seconds_total' 'node_cpu_seconds_total'
q 'container_cpu_usage_seconds_total' 'container_cpu_usage_seconds_total（微服务用）'
q 'container_memory_working_set_bytes' 'container_memory_working_set_bytes'
q 'kube_pod_info' 'kube_pod_info（k8s 资源用）'
q 'kube_node_info' 'kube_node_info'

echo
echo '=== 抓取目标健康度 ==='
curl -s --max-time 8 http://127.0.0.1:19090/api/v1/targets 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
act=d['data']['activeTargets']
from collections import Counter
c=Counter(t['health'] for t in act)
print('  目标总数:', len(act), dict(c))
"

kill $PF 2>/dev/null