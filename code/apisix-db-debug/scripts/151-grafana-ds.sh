#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system
$K -n $NS port-forward svc/rancher-monitoring-grafana 13300:80 >/tmp/pf.log 2>&1 &
PF=$!
sleep 6

echo '=== 数据源（原始响应） ==='
curl -s -i --max-time 8 -u 'admin:prom-operator' http://127.0.0.1:13300/api/datasources 2>&1 | head -20

echo
echo '=== 现有 dashboard ==='
curl -s --max-time 8 -u 'admin:prom-operator' 'http://127.0.0.1:13300/api/search?type=dash-db&limit=100' 2>/dev/null \
  | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    print('  数量:', len(d))
    for x in d[:15]:
        print('   -', x.get('title'), '| uid=', x.get('uid'), '| folder=', x.get('folderTitle'))
except Exception as e:
    print('  解析失败:', e)
"
kill $PF 2>/dev/null