#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
ES="http://172.28.154.37:30200"

echo "=== 连通性 ==="
curl -s -o /dev/null -w "  ES  -> %{http_code}\n" -u "elastic:$PASS" "$ES/"
curl -s -o /dev/null -w "  Kibana -> %{http_code}\n" --max-time 10 "http://172.28.154.37:30601/"

echo
echo '############ 1. 创建 ILM 策略 7d-delete ############'
curl -s -u "elastic:$PASS" -H 'Content-Type: application/json' \
  -X PUT "$ES/_ilm/policy/7d-delete" -d @"$V/ilm-policy-7d-delete.json" \
  -w '\n  http=%{http_code}\n'

echo
echo '############ 2. 创建索引模板 app-logs ############'
curl -s -u "elastic:$PASS" -H 'Content-Type: application/json' \
  -X PUT "$ES/_index_template/app-logs-7d" -d @"$V/index-template-app-logs.json" \
  -w '\n  http=%{http_code}\n'

echo
echo '############ 3. 回读验证 ############'
echo '--- ILM 策略 ---'
curl -s -u "elastic:$PASS" "$ES/_ilm/policy/7d-delete?pretty" | head -30
echo '--- 索引模板 ---'
curl -s -u "elastic:$PASS" "$ES/_index_template/app-logs-7d?pretty" | head -40

echo
echo '############ 4. 创建测试索引并检查 ILM 挂载 ############'
curl -s -u "elastic:$PASS" -H 'Content-Type: application/json' \
  -X PUT "$ES/app-logs-smoke-000001" -d '{"settings":{"number_of_shards":1,"number_of_replicas":1}}' \
  -w '\n  创建 http=%{http_code}\n'
sleep 3
curl -s -u "elastic:$PASS" "$ES/app-logs-smoke-000001/_ilm/explain?pretty" | head -40

echo
echo '############ 5. 清理测试索引 ############'
curl -s -u "elastic:$PASS" -X DELETE "$ES/app-logs-smoke-000001" -w '\n  http=%{http_code}\n'