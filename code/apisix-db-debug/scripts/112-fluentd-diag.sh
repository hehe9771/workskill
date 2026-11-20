#!/bin/bash
K=/usr/bin/kubectl
echo '=== 1. snowy-cloud Pod ==='
$K -n snowy-cloud get pods -o wide 2>&1
echo '--- 日志 ---'
$K -n snowy-cloud logs log-test --tail=5 2>&1 | tail -5
echo '--- 节点上的容器日志文件 ---'
NODE=$($K -n snowy-cloud get pod log-test -o jsonpath='{.spec.nodeName}' 2>/dev/null)
echo "  node=$NODE"

echo
echo '=== 2. Fluentd 是否 tail 到该文件 ==='
$K -n kube-logging logs -l app=fluentd --tail=200 2>&1 | grep -i 'snowy' | tail -5 || echo '  未看到 snowy 相关 tail 记录'

echo
echo '=== 3. Fluentd 最近日志（含 buffer/retry） ==='
$K -n kube-logging logs -l app=fluentd --tail=40 2>&1 | tail -25

echo
echo '=== 4. ES 索引全览 ==='
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/_cat/indices?v&h=index,health,docs.count' 2>/dev/null | head -10