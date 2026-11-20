#!/bin/bash
K=/usr/bin/kubectl
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
ES="http://172.28.154.37:30200"
KB="http://172.28.154.37:30601"

echo '=== 模拟 Discover 的查询（时间窗 = 最近 15 分钟） ==='
curl -s -u "elastic:$PASS" -H 'Content-Type: application/json' \
  -X GET "$ES/app-logs-*/_search?pretty" \
  -d '{"size":0,"query":{"range":{"@timestamp":{"gte":"now-15m","lte":"now"}}}}' 2>/dev/null \
  | python3 -c "import sys,json;d=json.load(sys.stdin);print('  last 15m hits:', d['hits']['total']['value'])" 2>/dev/null

echo '=== 时间窗 = 今天 ==='
curl -s -u "elastic:$PASS" -H 'Content-Type: application/json' \
  -X GET "$ES/app-logs-*/_search?pretty" \
  -d '{"size":0,"query":{"range":{"@timestamp":{"gte":"now-1d","lte":"now"}}}}' 2>/dev/null \
  | python3 -c "import sys,json;d=json.load(sys.stdin);print('  last 24h hits:', d['hits']['total']['value'])" 2>/dev/null

echo
echo '=== Kibana 高级设置确认 ==='
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' "$KB/api/kibana/settings" 2>/dev/null \
  | python3 -c "import sys,json;d=json.load(sys.stdin);s=d['settings'];print('  defaultIndex =', s.get('defaultIndex',{}).get('userValue', s.get('defaultIndex',{}).get('value')))" 2>/dev/null

echo
echo '=== 当前 snowy-cloud 是否有工作负载 ==='
$K -n snowy-cloud get pods 2>&1