#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== PrometheusRule 中的告警与 level 标签 ==='
$K -n $NS get prometheusrule node-record-rules -o json 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
rs=d['spec']['groups'][0]['rules']
alerts=[r for r in rs if 'alert' in r]
print(f'  规则总数={len(rs)}  告警数={len(alerts)}')
for r in alerts[:6]:
    print(f\"   {r['alert']:20s} severity={r['labels'].get('severity','-'):8s} level={r['labels'].get('level','缺失')}\")
print('  ...')
print('  缺 level 的告警:', [r['alert'] for r in alerts if 'level' not in r['labels']] or '无')
print('  Pod_terminated expr:', [r['expr'] for r in rs if r.get('alert')=='Pod_terminated'])
"

echo
echo '=== Prometheus 里 ALERTS 序列是否带 level ==='
$K -n $NS port-forward svc/rancher-monitoring-prometheus 19090:9090 >/tmp/pf7.log 2>&1 &
PF=$!
sleep 5
curl -s --max-time 10 --get --data-urlencode 'query=ALERTS{alertname="Pod_waiting"}' \
  http://127.0.0.1:19090/api/v1/query 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
rs=d['data']['result']
print('  序列数:', len(rs))
if rs:
    m=rs[0]['metric']
    print('  样例标签: level=', m.get('level','缺失'), ' severity=', m.get('severity','-'), ' team=', m.get('team','-'))
"
echo '--- 当前 firing 的告警名（前 10）---'
curl -s --max-time 10 'http://127.0.0.1:19090/api/v1/alerts' 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
a=d['data']['alerts']
print('  firing 总数:', len(a))
from collections import Counter
for n,c in Counter(x['labels']['alertname'] for x in a).most_common(10): print(f'   {n}: {c}')
"
kill $PF 2>/dev/null