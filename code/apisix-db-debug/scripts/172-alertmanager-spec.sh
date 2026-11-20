#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== Alertmanager CR spec ==='
$K -n $NS get alertmanager rancher-monitoring-alertmanager -o yaml 2>&1 | sed -n '/^spec:/,/^status:/p' | head -60

echo
echo '=== -generated secret 的 key 与内容摘要 ==='
$K -n $NS get secret alertmanager-rancher-monitoring-alertmanager-generated -o json 2>/dev/null | python3 -c "
import sys,json,base64
d=json.load(sys.stdin)
for k,v in d.get('data',{}).items():
    raw=base64.b64decode(v).decode('utf-8','replace')
    print(f'--- {k} ({len(raw)} bytes) ---')
    print(raw[:500])
"

echo
echo '=== Alertmanager Pod 里实际生效的配置路径 ==='
$K -n $NS get sts alertmanager-rancher-monitoring-alertmanager -o jsonpath='{.spec.template.spec.containers[0].args}{"\n"}' 2>&1
$K -n $NS get sts alertmanager-rancher-monitoring-alertmanager -o jsonpath='{range .spec.template.spec.volumes[*]}{.name}{" secret="}{.secret.secretName}{"\n"}{end}' 2>&1