#!/bin/bash
K=/usr/bin/kubectl
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
KB="http://172.28.154.37:30601"
ES="http://172.28.154.37:30200"

echo '=== 1. ES 里的日志索引与最新文档时间 ==='
curl -s -u "elastic:$PASS" "$ES/_cat/indices/app-logs-*?v&h=index,health,docs.count,store.size" 2>/dev/null
curl -s -u "elastic:$PASS" "$ES/app-logs-*/_search?size=1&sort=@timestamp:desc" 2>/dev/null \
  | python3 -c "import sys,json;d=json.load(sys.stdin);h=d['hits']['hits'];print('  latest @timestamp:', h[0]['_source']['@timestamp'] if h else 'none');print('  latest log:', h[0]['_source'].get('message') if h else '')" 2>/dev/null
echo -n '  当前 UTC 时间: '; date -u +%Y-%m-%dT%H:%M:%SZ

echo
echo '=== 2. Kibana 现有索引模式 ==='
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' "$KB/api/saved_objects/_find?type=index-pattern&per_page=50" 2>/dev/null \
  | python3 -c "import sys,json;d=json.load(sys.stdin);ps=d.get('saved_objects',[]);print('  数量:',len(ps));[print('   -',p['id'],p['attributes'].get('title')) for p in ps]" 2>/dev/null || echo '  查询失败'

echo
echo '=== 3. 创建索引模式 app-logs-* ==='
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' -H 'Content-Type: application/json' \
  -X POST "$KB/api/saved_objects/index-pattern/app-logs" \
  -d '{"attributes":{"title":"app-logs-*","timeFieldName":"@timestamp"}}' \
  -w '\n  http=%{http_code}\n' 2>/dev/null | head -5

echo
echo '=== 4. 设为默认索引模式 ==='
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' -H 'Content-Type: application/json' \
  -X POST "$KB/api/kibana/settings" \
  -d '{"changes":{"defaultIndex":"app-logs"}}' \
  -w '\n  http=%{http_code}\n' 2>/dev/null | head -3

echo
echo '=== 5. 回读确认 ==='
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' "$KB/api/saved_objects/index-pattern/app-logs" 2>/dev/null | head -c 400; echo
echo '--- 字段是否解析 ----'
curl -s -u "elastic:$PASS" -H 'kbn-xsrf: true' "$KB/api/index_patterns/_fields_for_wildcard?pattern=app-logs-*&meta_fields=_source" 2>/dev/null | head -c 300; echo