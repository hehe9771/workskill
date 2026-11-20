#!/bin/bash
K=/usr/bin/kubectl
echo '=== 1. Helm 仓库 ==='
helm repo list 2>&1
echo '=== 2. 外网可达性 ==='
for u in https://helm.elastic.co/index.yaml https://docker.elastic.co/v2/ https://artifacts.elastic.co; do
  echo -n "  $u -> "
  timeout 10 curl -sI -o /dev/null -w '%{http_code}\n' "$u" 2>/dev/null || echo FAIL
done
echo '=== 3. 集群节点资源 ==='
$K top nodes 2>&1 | head -6
echo '=== 4. 命名空间 ==='
$K get ns 2>&1 | awk '{print $1}' | tr '\n' ' '; echo
echo '=== 5. 是否已有 es 相关资源 ==='
$K get all -n es 2>&1 | head -5
$K get pvc -A 2>&1 | grep -i elastic || echo '  无 elastic PVC'
echo '=== 6. StorageClass ==='
$K get sc 2>&1
echo '=== 7. Harbor 里的 elastic 镜像 ==='
curl -s -u 'admin:Harbor@12345#' 'http://172.28.154.33:8088/api/v2.0/projects?page_size=20' 2>/dev/null | python3 -c "import sys,json; [print('  project:',p['name']) for p in json.load(sys.stdin)]" 2>/dev/null || echo '  Harbor API 查询失败'
echo '=== 8. 节点 containerd 是否已配置 insecure registry ==='
for n in 172.28.154.37 172.28.154.38 172.28.154.39 172.28.154.40; do
  echo -n "  $n: "; timeout 5 ssh -o BatchMode=yes -o ConnectTimeout=3 $n 'grep -c "172.28.154.33:8088" /etc/containerd/config.toml 2>/dev/null || echo 0' 2>/dev/null || echo '无法 SSH（需从节点侧确认）'
done