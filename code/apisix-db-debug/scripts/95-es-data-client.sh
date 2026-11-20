#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=es
V=/export/install/es-cluster

echo '=== 当前 release ==='
helm -n $NS list 2>/dev/null

echo
echo '############ 安装 data（chart=elastic/elasticsearch） ############'
helm -n $NS uninstall es-data >/dev/null 2>&1 || true
helm -n $NS install es-data elastic/elasticsearch --version 7.17.3 -f "$V/es-data-values.yaml" 2>&1 | grep -E 'STATUS|REVISION|Error|error' | head -3

echo
echo '############ 安装 client（chart=elastic/elasticsearch） ############'
helm -n $NS uninstall es-client >/dev/null 2>&1 || true
helm -n $NS install es-client elastic/elasticsearch --version 7.17.3 -f "$V/es-client-values.yaml" 2>&1 | grep -E 'STATUS|REVISION|Error|error' | head -3

echo
echo '=== release 列表 ==='
helm -n $NS list 2>/dev/null
echo
echo '=== Pod（10s 后） ==='
sleep 10
$K -n $NS get pods 2>&1