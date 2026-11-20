#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system
POD=$($K -n $NS get pods -l alertmanager=rancher-monitoring-alertmanager -o jsonpath='{.items[0].metadata.name}' 2>/dev/null)

echo '=== 应用修正后的规则 ==='
$K apply -f /export/install/alerting/02-prometheusrule.yaml 2>&1

echo
echo '=== 等待规则重载 30s ==='
sleep 30

echo '=== 注入一条测试告警（team=nodealert，带 level） ==='
$K -n $NS port-forward "$POD" 19093:9093 >/tmp/pf8.log 2>&1 &
PF=$!
sleep 5
NOW=$(date -u +%Y-%m-%dT%H:%M:%SZ)
curl -s -o /dev/null -w '  POST /api/v2/alerts -> %{http_code}\n' --max-time 10 \
  -X POST http://127.0.0.1:19093/api/v2/alerts \
  -H 'Content-Type: application/json' \
  -d "[{\"labels\":{\"alertname\":\"TestFeishuE2E\",\"team\":\"nodealert\",\"severity\":\"warning\",\"level\":\"warning\",\"instance\":\"e2e-test\"},\"annotations\":{\"summary\":\"飞书链路端到端测试\",\"description\":\"这是一条端到端测试告警，验证 Alertmanager→PrometheusAlert→飞书 全链路，可忽略\"},\"startsAt\":\"$NOW\"}]"

echo '=== 等待 group_wait(30s) + 推送 ==='
sleep 45
kill $PF 2>/dev/null

echo
echo '=== PrometheusAlert 最近一次飞书渲染（找 TestFeishuE2E） ==='
$K -n $NS logs prometheus-alert-0 --tail=200 2>&1 | grep -A1 'TestFeishuE2E' | head -4 | python3 -c "
import sys,re
raw=sys.stdin.read()
m=re.search(r'告警级别：[^\\\\]*', raw)
print('  卡片中的级别字段:', m.group(0) if m else '未捕获')
print('  包含 success 回执:', 'success' in raw)
"

echo
echo '=== 清理测试告警 ==='
$K -n $NS port-forward "$POD" 19094:9093 >/tmp/pf9.log 2>&1 &
PF2=$!
sleep 4
curl -s -o /dev/null -w '  DELETE alerts -> %{http_code}\n' --max-time 10 \
  -X DELETE 'http://127.0.0.1:19094/api/v2/alerts?filter=alertname%3D%22TestFeishuE2E%22'
kill $PF2 2>/dev/null

echo
echo '=== 当前告警概览 ==='
$K -n $NS port-forward svc/rancher-monitoring-prometheus 19095:9090 >/tmp/pf10.log 2>&1 &
PF3=$!
sleep 4
curl -s --max-time 10 'http://127.0.0.1:19095/api/v1/alerts' 2>/dev/null | python3 -c "
import sys,json,collections
d=json.load(sys.stdin)
a=d['data']['alerts']
print('  firing:', len(a))
for n,c in collections.Counter(x['labels']['alertname'] for x in a).most_common():
    print(f'   {n}: {c}')
"
kill $PF3 2>/dev/null