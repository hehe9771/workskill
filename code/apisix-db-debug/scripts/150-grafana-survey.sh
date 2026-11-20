#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== Grafana Pod / Service ==='
$K -n $NS get pods 2>&1 | grep -i grafana
$K -n $NS get svc 2>&1 | grep -i grafana

echo
echo '=== Grafana Secret ==='
$K -n $NS get secret 2>&1 | grep -i grafana
echo '--- 解码 admin 凭据 ---'
for s in $($K -n $NS get secret -o name 2>/dev/null | grep -i grafana | sed 's|secret/||'); do
  echo "  [$s]"
  for k in admin-user admin-password; do
    v=$($K -n $NS get secret "$s" -o jsonpath="{.data.$k}" 2>/dev/null | base64 -d 2>/dev/null)
    [ -n "$v" ] && echo "    $k = $v"
  done
done

echo
echo '=== 端口转发探测 ==='
$K -n $NS port-forward svc/rancher-monitoring-grafana 13300:80 >/tmp/pf.log 2>&1 &
PF=$!
sleep 6
echo -n '  /api/health -> '; curl -s --max-time 8 http://127.0.0.1:13300/api/health 2>&1 | head -c 200; echo
echo '--- 数据源 ---'
curl -s --max-time 8 -u 'admin:prom-operator' http://127.0.0.1:13300/api/datasources 2>/dev/null \
  | python3 -c "
import sys,json
try:
    for d in json.load(sys.stdin):
        print('   name=',d.get('name'),' type=',d.get('type'),' default=',d.get('isDefault'),' uid=',d.get('uid'))
except Exception as e: print('   需要正确密码或解析失败')
"
kill $PF 2>/dev/null