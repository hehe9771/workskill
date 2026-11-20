#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system
$K -n $NS port-forward svc/rancher-monitoring-prometheus 19090:9090 >/tmp/pf4.log 2>&1 &
PF=$!
sleep 5

echo '=== 现有记录规则中 node: / kube: 开头的名字 ==='
curl -s --max-time 10 'http://127.0.0.1:19090/api/v1/rules?type=record' 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
names=[]
for g in d['data']['groups']:
    for r in g['rules']:
        n=r.get('name','')
        if n.startswith(('node:','kube:')):
            names.append(n)
print('  数量:', len(names))
for n in sorted(set(names))[:20]: print('   -', n)
"

echo
echo '=== 现有告警规则数量 ==='
curl -s --max-time 10 'http://127.0.0.1:19090/api/v1/rules?type=alert' 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
c=sum(len(g['rules']) for g in d['data']['groups'])
print('  ', c)
names=[r['name'] for g in d['data']['groups'] for r in g['rules']]
print('  示例:', names[:8])
"

echo
echo '=== PrometheusRule CR 清单（前 20） ==='
$K -n $NS get prometheusrule --no-headers 2>/dev/null | awk '{print "  "$1}' | head -20

kill $PF 2>/dev/null