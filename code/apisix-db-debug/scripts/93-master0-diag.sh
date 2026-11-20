#!/bin/bash
K=/usr/bin/kubectl
NS=es
echo '=== describe 关键段 ==='
$K -n $NS describe pod elasticsearch-master-0 2>&1 | sed -n '/Conditions:/,/Events:/p' | head -25
echo
echo '=== 探针失败事件 ==='
$K -n $NS describe pod elasticsearch-master-0 2>&1 | grep -A12 'Events:' | tail -12
echo
echo '=== master-0 日志尾部 ==='
$K -n $NS logs elasticsearch-master-0 --tail=40 2>&1 | tail -40
echo
echo '=== master-0 本地健康（exec 手工探测） ==='
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
$K -n $NS exec elasticsearch-master-0 -- curl -s -u "elastic:$PASS" 'http://127.0.0.1:9200/_cluster/health?wait_for_status=yellow&timeout=5s&pretty' 2>&1 | head -8
echo '=== 探针实际命令 ==='
$K -n $NS get pod elasticsearch-master-0 -o jsonpath='{.spec.containers[0].readinessProbe.exec.command}' 2>&1 | head -c 1500; echo