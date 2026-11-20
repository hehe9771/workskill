#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system
$K -n $NS port-forward svc/rancher-monitoring-grafana 13300:80 >/tmp/pf.log 2>&1 &
PF=$!
sleep 6
AUTH='admin:prom-operator'
G=http://127.0.0.1:13300

echo '=== 当前用户身份 ==='
curl -s --max-time 8 -u "$AUTH" "$G/api/user" 2>/dev/null | head -c 400; echo

echo
echo '=== 试导入一个最小 dashboard ==='
cat > /tmp/test-dash.json <<'EOF'
{"dashboard":{"id":null,"uid":"smoke-test-1","title":"ZZ-Smoke-Test","schemaVersion":27,"version":1,"panels":[]},"overwrite":true,"message":"smoke"}
EOF
curl -s -o /tmp/imp.out -w '  import http=%{http_code}\n' --max-time 8 -u "$AUTH" \
  -H 'Content-Type: application/json' -X POST "$G/api/dashboards/db" -d @/tmp/test-dash.json
echo "  body=$(head -c 300 /tmp/imp.out)"

echo
echo '=== 删除测试 dashboard ==='
curl -s -o /dev/null -w '  delete http=%{http_code}\n' --max-time 8 -u "$AUTH" -X DELETE "$G/api/dashboards/uid/smoke-test-1"

echo
echo '=== Grafana 配置里的 admin 相关 ==='
$K -n $NS exec deploy/rancher-monitoring-grafana -c grafana -- sh -c 'grep -iE "admin|auto_assign|disable_login|auth.proxy" /etc/grafana/grafana.ini 2>/dev/null | head -20' 2>&1

kill $PF 2>/dev/null