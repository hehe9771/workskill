#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== -generated 里的 alertmanager.yaml ==='
$K -n $NS get secret alertmanager-rancher-monitoring-alertmanager-generated -o jsonpath='{.data.alertmanager\.yaml}' 2>/dev/null | base64 -d
echo
echo '=== Pod 内实际配置文件 ==='
POD=$($K -n $NS get pods -l alertmanager=rancher-monitoring-alertmanager -o jsonpath='{.items[0].metadata.name}' 2>/dev/null)
echo "  pod=$POD"
$K -n $NS exec "$POD" -c alertmanager -- cat /etc/alertmanager/config/alertmanager.yaml 2>/dev/null | head -40

echo
echo '=== Alertmanager 运行状态 ==='
$K -n $NS port-forward "$POD" 19093:9093 >/tmp/pf5.log 2>&1 &
PF=$!
sleep 5
curl -s --max-time 10 http://127.0.0.1:19093/api/v2/status 2>/dev/null | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    print('  uptime:', d.get('uptime'))
    print('  cluster:', d.get('cluster',{}).get('status'))
    print('  configYAML 前 6 行:')
    for l in d.get('configYAML','').splitlines()[:6]: print('   ', l)
except Exception as e: print('  解析失败', e)
"
kill $PF 2>/dev/null