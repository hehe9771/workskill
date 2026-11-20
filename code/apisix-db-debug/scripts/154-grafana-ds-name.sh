#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== 数据源 ConfigMap 原文 ==='
$K -n $NS get cm rancher-monitoring-grafana-datasource -o json 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for k,v in d.get('data',{}).items():
    print(f'--- key: {k} ---')
    print(v[:800])
"

echo
echo '=== provisioner 配置 ==='
$K -n $NS get cm rancher-monitoring-grafana-config-dashboards -o json 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for k,v in d.get('data',{}).items():
    print(f'--- key: {k} ---')
    print(v[:600])
"

echo
echo '=== cattle-dashboards 命名空间现状 ==='
$K -n cattle-dashboards get cm 2>&1 | head -10