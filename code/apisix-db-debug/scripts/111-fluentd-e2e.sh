#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
ES="http://172.28.154.37:30200"

echo '=== 1. 在 snowy-cloud 起一个持续打日志的 Pod ==='
$K -n snowy-cloud delete pod log-test --ignore-not-found >/dev/null 2>&1
$K -n snowy-cloud run log-test --image=busybox:1.28 --image-pull-policy=IfNotPresent --restart=Never -- \
  sh -c 'i=1; while true; do echo "snowy-cloud smoke log #$i"; i=$((i+1)); sleep 2; done' 2>&1
$K -n snowy-cloud get pods 2>&1

echo
echo '=== 2. 等待 30s 让日志落盘并 flush ==='
sleep 30

echo
echo '=== 3. Fluentd 是否有 ES 报错 ==='
$K -n kube-logging logs -l app=fluentd --tail=15 2>&1 | grep -iE 'error|warn.*elastic|failed' | tail -10 || echo '  无错误'

echo
echo '=== 4. ES 中的 app-logs-* 索引 ==='
curl -s -u "elastic:$PASS" "$ES/_cat/indices/app-logs-*?v&h=index,health,docs.count,store.size" 2>/dev/null

echo
echo '=== 5. 抽样一条文档 ==='
IDX=$(curl -s -u "elastic:$PASS" "$ES/_cat/indices/app-logs-*?h=index" 2>/dev/null | head -1 | tr -d ' ')
if [ -n "$IDX" ]; then
  curl -s -u "elastic:$PASS" "$ES/$IDX/_search?size=1&pretty" 2>/dev/null | head -40
  echo
  echo '=== 6. ILM 状态 ==='
  curl -s -u "elastic:$PASS" "$ES/$IDX/_ilm/explain?pretty" 2>/dev/null | head -25
else
  echo '  还没有 app-logs-* 索引'
fi