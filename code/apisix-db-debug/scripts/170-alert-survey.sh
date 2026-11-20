#!/bin/bash
K=/usr/bin/kubectl
NS=cattle-monitoring-system

echo '=== 1. 本机是否有 prometheus-alert 镜像 ==='
docker images --format '{{.Repository}}:{{.Tag}} {{.ID}}' | grep -iE 'alert|feiyu' || echo '  无'

echo
echo '=== 2. 节点上是否有 ==='
for n in 172.28.154.37 172.28.154.38 172.28.154.39 172.28.154.40; do
  echo -n "  $n: "
  ssh -o BatchMode=yes -o ConnectTimeout=4 root@$n \
    'crictl images 2>/dev/null | grep -iE "prometheus-alert|feiyu" | head -2 || echo none' 2>/dev/null || echo 'ssh fail'
done

echo
echo '=== 3. 私有镜像库试探 ==='
for t in \
  "registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:feiyu563-prometheus-alert-latest" \
  "registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:prometheus-alert-latest" ; do
  echo -n "  $t -> "
  timeout 40 docker manifest inspect "$t" >/dev/null 2>&1 && echo OK || echo FAIL
done

echo
echo '=== 4. Alertmanager CR 与配置 Secret ==='
$K -n $NS get alertmanager 2>&1
$K -n $NS get alertmanager rancher-monitoring-alertmanager -o jsonpath='{.spec.configSecret}{"\n"}' 2>&1
$K -n $NS get secret 2>&1 | grep -i alertmanager

echo
echo '=== 5. 现有 PrometheusRule ==='
$K -n $NS get prometheusrule 2>&1 | head -10

echo
echo '=== 6. 现有飞书 webhook 连通性 ==='
curl -s -o /dev/null -w '  feishu webhook -> %{http_code}\n' --max-time 10 \
  -H 'Content-Type: application/json' \
  -d '{"msg_type":"text","content":{"text":"连通性测试"}}' \
  https://open.feishu.cn/open-apis/bot/v2/hook/090c54b4-cdc9-4b01-8093-5d01728156d8