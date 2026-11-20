#!/bin/bash
K=/usr/bin/kubectl
echo '=== 应用新 ConfigMap ==='
$K apply -f /export/install/fluentd/02-configmap-fluentdall.yaml 2>&1
echo '=== 滚动重启 ==='
$K -n kube-logging rollout restart ds/fluentd 2>&1
echo '=== 清理测试 Pod ==='
$K -n snowy-cloud delete pod log-test --ignore-not-found 2>&1
echo
echo '=== 等待 25s ==='
sleep 25
$K -n kube-logging get pods -o wide 2>&1
echo
echo '=== 告警检查 ==='
$K -n kube-logging logs -l app=fluentd --tail=80 2>&1 | grep -iE 'manage_template|error|failed to' | head -5 || echo '  无'
echo
echo '=== ES 索引 ==='
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/_cat/indices/app-logs-*?v&h=index,health,docs.count' 2>/dev/null