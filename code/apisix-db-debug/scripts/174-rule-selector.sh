#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== Prometheus CR 的 ruleSelector / ruleNamespaceSelector ==='
$K -n $NS get prometheus rancher-monitoring-prometheus -o yaml 2>&1 | sed -n '/ruleSelector/,/^  [a-z]/p' | head -12
echo '--- 完整 selector 段 ---'
$K -n $NS get prometheus rancher-monitoring-prometheus -o jsonpath='{.spec.ruleSelector}{"\n"}{.spec.ruleNamespaceSelector}{"\n"}' 2>&1

echo
echo '=== 现有 PrometheusRule 的 labels（取两条） ==='
for r in rancher-monitoring-node-exporter.rules rancher-monitoring-k3s.rules; do
  echo -n "  $r: "
  $K -n $NS get prometheusrule "$r" -o jsonpath='{.metadata.labels}' 2>&1; echo
done

echo
echo '=== 备用：列出所有 prometheusrule 的 label 组合 ==='
$K -n $NS get prometheusrule -o json 2>/dev/null | python3 -c "
import sys,json,collections
d=json.load(sys.stdin)
c=collections.Counter(json.dumps(i['metadata'].get('labels',{}),sort_keys=True) for i in d['items'])
for k,v in c.most_common(5): print(f'  {v} 条: {k}')
"