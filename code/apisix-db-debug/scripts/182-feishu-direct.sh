#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system
FS='https://open.feishu.cn/open-apis/bot/v2/hook/090c54b4-cdc9-4b01-8093-5d01728156d8'

echo '############ A. 直连 PrometheusAlert 测试 ############'
$K -n $NS port-forward svc/prometheus-alert 18080:8080 >/tmp/pf6.log 2>&1 &
PF=$!
sleep 5

cat > /tmp/pa-test.json <<'EOF'
{
  "receiver": "feishu",
  "status": "firing",
  "alerts": [
    {
      "status": "firing",
      "labels": {"alertname": "TestFeishuDirect", "severity": "warning", "instance": "test-host", "team": "nodealert"},
      "annotations": {"summary": "PrometheusAlert 直连测试", "description": "这是通过 PrometheusAlert 直接发送的测试消息，可忽略"},
      "startsAt": "2026-11-06T11:30:00+08:00",
      "endsAt": "0001-01-01T00:00:00Z",
      "generatorURL": ""
    }
  ],
  "groupLabels": {"alertname": "TestFeishuDirect"},
  "commonLabels": {"alertname": "TestFeishuDirect"},
  "commonAnnotations": {"summary": "PrometheusAlert 直连测试"}
}
EOF

echo '--- POST /prometheusalert?type=fs&tpl=prometheus-fs ---'
curl -s --max-time 15 -X POST \
  "http://127.0.0.1:18080/prometheusalert?type=fs&tpl=prometheus-fs&fsurl=$FS" \
  -H 'Content-Type: application/json' \
  -d @/tmp/pa-test.json -w '\n  http=%{http_code}\n' 2>&1 | head -20

echo
echo '--- PrometheusAlert 日志 ---'
$K -n $NS logs prometheus-alert-0 --tail=20 2>&1 | tail -20

kill $PF 2>/dev/null