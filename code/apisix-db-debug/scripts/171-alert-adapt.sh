#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== 1. Alertmanager CR 的 configSecret ==='
$K -n $NS get alertmanager rancher-monitoring-alertmanager -o jsonpath='{.spec.configSecret}{"\n"}' 2>&1
echo '--- 当前配置指向的 secret 有几个 key ---'
$K -n $NS get secret alertmanager-rancher-monitoring-alertmanager -o jsonpath='{.data}' 2>/dev/null | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin); print('  keys:', list(d.keys()))
except Exception: print('  n/a')
"
echo '--- 当前 alertmanager.yaml 前 15 行 ---'
$K -n $NS get secret alertmanager-rancher-monitoring-alertmanager -o jsonpath='{.data.alertmanager\.yaml}' 2>/dev/null | base64 -d | head -15

echo
echo '=== 2. Prometheus 里的 job 标签 ==='
$K -n $NS port-forward svc/rancher-monitoring-prometheus 19090:9090 >/tmp/pf3.log 2>&1 &
PF=$!
sleep 5
curl -s --max-time 8 'http://127.0.0.1:19090/api/v1/label/job/values' 2>/dev/null | python3 -c "
import sys,json
try:
    print('  ', json.load(sys.stdin)['data'])
except Exception as e: print('  n/a')
"
echo '--- node-exporter / kube-state-metrics 是否存在 ---'
for q in 'up{job="node-exporter"}' 'up{job="kube-state-metrics"}'; do
  echo -n "  $q -> "
  curl -s --max-time 8 --get --data-urlencode "query=$q" http://127.0.0.1:19090/api/v1/query 2>/dev/null \
    | python3 -c "import sys,json;d=json.load(sys.stdin);print(len(d['data']['result']),'series')" 2>/dev/null || echo 'ERR'
done
kill $PF 2>/dev/null

echo
echo '=== 3. Grafana 面板是否依赖 node: 记录规则 ==='
grep -ohE 'node:[a-z:_]+' /export/install/grafana-dashboards/*.json 2>/dev/null | sort -u | head -15 || echo '  无'
echo '  引用次数:'
grep -ohE 'node:[a-z:_]+' /export/install/grafana-dashboards/*.json 2>/dev/null | wc -l