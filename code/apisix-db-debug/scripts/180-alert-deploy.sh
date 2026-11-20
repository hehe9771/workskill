#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=cattle-monitoring-system
D=/export/install/alerting

echo '############ 1. 部署 PrometheusAlert ############'
$K apply -f "$D/01-prometheusalert.yaml" 2>&1
echo '--- 等待就绪（最多 120s） ---'
for i in $(seq 1 12); do
  R=$($K -n $NS get sts prometheus-alert -o jsonpath='{.status.readyReplicas}' 2>/dev/null)
  echo "  T+$((i*10))s ready=${R:-0}"
  [ "${R:-0}" -ge 1 ] && break
  sleep 10
done
$K -n $NS get pods -l app=prometheus-alert -o wide 2>&1

echo
echo '############ 2. 部署 PrometheusRule ############'
$K apply -f "$D/02-prometheusrule.yaml" 2>&1
$K -n $NS get prometheusrule node-record-rules -o jsonpath='{.metadata.name} groups={.spec.groups[0].name} rules={.spec.groups[0].rules[*].record}{"\n"}' 2>/dev/null | head -c 200; echo

echo
echo '############ 3. 应用 Alertmanager 配置 ############'
$K apply -f "$D/03-alertmanager-config.yaml" 2>&1
echo '--- patch configSecret ---'
$K -n $NS patch alertmanager rancher-monitoring-alertmanager --type=merge \
  -p '{"spec":{"configSecret":"alertmanager-feishu-config"}}' 2>&1
echo '--- 确认 ---'
$K -n $NS get alertmanager rancher-monitoring-alertmanager -o jsonpath='configSecret={.spec.configSecret}{"\n"}' 2>&1

echo
echo '############ 4. 等待 Operator 重建 Alertmanager ############'
for i in $(seq 1 24); do
  S=$($K -n $NS get sts alertmanager-rancher-monitoring-alertmanager -o jsonpath='{.spec.template.spec.volumes[?(@.name=="config-volume")].secret.secretName}' 2>/dev/null)
  R=$($K -n $NS get sts alertmanager-rancher-monitoring-alertmanager -o jsonpath='{.status.readyReplicas}' 2>/dev/null)
  echo "  T+$((i*5))s  config-secret=${S:-?} ready=${R:-0}"
  [ "$S" = "alertmanager-feishu-config" ] && [ "${R:-0}" -ge 1 ] && break
  sleep 5
done
$K -n $NS get pods -l alertmanager=rancher-monitoring-alertmanager -o wide 2>&1 | head -3