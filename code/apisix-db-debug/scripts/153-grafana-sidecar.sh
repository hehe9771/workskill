#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== Grafana Deployment 的容器 ==='
$K -n $NS get deploy rancher-monitoring-grafana -o jsonpath='{range .spec.template.spec.containers[*]}{.name}{"\n"}{end}' 2>&1

echo
echo '=== 各容器镜像与 env（找 sidecar 配置） ==='
$K -n $NS get deploy rancher-monitoring-grafana -o json 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for c in d['spec']['template']['spec']['containers']:
    print('---', c['name'], '|', c['image'])
    for e in c.get('env',[]) or []:
        print('    ', e.get('name'), '=', e.get('value'))
    for v in c.get('volumeMounts',[]) or []:
        print('     mount:', v['name'], '->', v['mountPath'])
"

echo
echo '=== 已有的 grafana_dashboard 标签 ConfigMap ==='
$K -n $NS get cm -l grafana_dashboard=1 2>&1 | head -10

echo
echo '=== 数据源相关 ConfigMap ==='
$K -n $NS get cm 2>&1 | grep -iE 'grafana|datasource' | head -10
echo '--- 数据源 ConfigMap 内容（名称） ---'
for cm in $($K -n $NS get cm -o name 2>/dev/null | grep -iE 'datasource' | sed 's|configmap/||'); do
  echo "  [$cm]"
  $K -n $NS get cm "$cm" -o json 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for k,v in d.get('data',{}).items():
    try:
        j=json.loads(v)
        if isinstance(j,list):
            for x in j: print('     name=',x.get('name'),'type=',x.get('type'),'default=',x.get('isDefault'),'uid=',x.get('uid'))
    except Exception: pass
"
done