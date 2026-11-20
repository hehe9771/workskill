#!/bin/bash
set -uo pipefail
rm -rf /tmp/eschart && mkdir -p /tmp/eschart
helm pull elastic/elasticsearch --version 7.17.3 -d /tmp/eschart --untar >/dev/null 2>&1
C=/tmp/eschart/elasticsearch
echo '=== chart 文件 ==='
ls "$C" 2>&1
echo
echo '=== readinessProbe 片段 ==='
grep -n -A18 'readinessProbe:' "$C/templates/statefulset.yaml" 2>/dev/null | head -30
echo
echo '=== service 命名 ==='
grep -nE 'kind: Service|name: \{\{ template "elasticsearch.uname"' "$C/templates/service.yaml" 2>/dev/null | head -6
echo
echo '=== 是否引用 ELASTIC_PASSWORD ==='
grep -rn 'ELASTIC_PASSWORD' "$C/templates/" | head -6
echo
echo '=== volumeClaimTemplate 支持 ==='
grep -n 'volumeClaimTemplate\|persistence' "$C/templates/statefulset.yaml" | head -8