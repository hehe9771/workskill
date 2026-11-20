#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=cattle-dashboards
DIR=/export/install/grafana-dashboards

echo '=== 参照：Rancher 自带面板 ConfigMap 的标签 ==='
$K -n $NS get cm rancher-default-dashboards-cluster -o jsonpath='{.metadata.labels}' 2>&1; echo

echo
echo '############ 创建三个 ConfigMap ############'
for pair in \
  "grafana-dashboard-a-server-monitor:a-server-monitor.json" \
  "grafana-dashboard-a-microservice-monitor:a-microservice-monitor.json" \
  "grafana-dashboard-a-k8s-resource:a-k8s-resource.json" ; do
  cm=${pair%%:*}; file=${pair##*:}
  $K -n $NS create configmap "$cm" --from-file="$file=$DIR/$file" \
    --dry-run=client -o yaml 2>/dev/null | $K apply -f - 2>&1
  $K -n $NS label configmap "$cm" grafana_dashboard=1 --overwrite 2>&1
done

echo
echo '############ 结果核对 ############'
$K -n $NS get cm -l grafana_dashboard=1 2>&1
echo '--- 标签详情 ---'
for cm in grafana-dashboard-a-server-monitor grafana-dashboard-a-microservice-monitor grafana-dashboard-a-k8s-resource; do
  echo -n "  $cm: "; $K -n $NS get cm "$cm" -o jsonpath='{.metadata.labels}' 2>&1; echo
done

echo
echo '############ 等待 sidecar 同步（最多 120s） ############'
for i in $(seq 1 12); do
  echo "  T+$((i*10))s"
  $K -n cattle-monitoring-system exec deploy/rancher-monitoring-grafana -c grafana-sc-dashboard -- \
    sh -c 'ls -1 /tmp/dashboards 2>/dev/null | grep -iE "a-server|a-microservice|a-k8s"' 2>/dev/null | sed 's/^/    /'
  N=$($K -n cattle-monitoring-system exec deploy/rancher-monitoring-grafana -c grafana-sc-dashboard -- \
    sh -c 'ls -1 /tmp/dashboards 2>/dev/null | grep -icE "a-server|a-microservice|a-k8s"' 2>/dev/null | tr -d '\r')
  [ "${N:-0}" -ge 3 ] && { echo '  sidecar 已同步 3 个文件'; break; }
  sleep 10
done