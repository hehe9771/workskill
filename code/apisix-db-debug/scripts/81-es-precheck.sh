#!/bin/bash
K=/usr/bin/kubectl
echo '=== 1. 节点能否直连 docker.elastic.co ==='
ssh -o BatchMode=yes -o ConnectTimeout=5 root@172.28.154.37 \
  'curl -s -o /dev/null -w "docker.elastic.co -> %{http_code}\n" --max-time 10 https://docker.elastic.co/v2/ 2>&1; \
   curl -s -o /dev/null -w "registry-1.docker.io -> %{http_code}\n" --max-time 10 https://registry-1.docker.io/v2/ 2>&1' 2>&1

echo
echo '=== 2. 节点上是否已有 elasticsearch 镜像 ==='
ssh -o BatchMode=yes root@172.28.154.37 'crictl images 2>/dev/null | grep -i elastic || echo "  无"' 2>&1

echo
echo '=== 3. elastic helm chart 版本 ==='
curl -s --max-time 15 https://helm.elastic.co/index.yaml | grep -E '^  elasticsearch:|^    version:' | head -12
echo '--- kibana ---'
curl -s --max-time 15 https://helm.elastic.co/index.yaml | grep -A2 '^  kibana:' | head -6

echo
echo '=== 4. ql-prod 命名空间在跑什么（判断 ES 的潜在使用方） ==='
$K -n ql-prod get deploy,sts 2>&1 | head -10

echo
echo '=== 5. 节点 sysctl vm.max_map_count ==='
ssh -o BatchMode=yes root@172.28.154.37 'sysctl vm.max_map_count; free -g | head -2; nproc' 2>&1

echo
echo '=== 6. 磁盘可用容量（决定 ESSD 单盘大小） ==='
$K get nodes -o custom-columns=NAME:.metadata.name,ZONE:.metadata.labels.topology\\.kubernetes\\.io/zone 2>&1