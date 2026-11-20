#!/bin/bash
K=/usr/bin/kubectl
echo '=== 对照：管理机 -> 集群节点内网连通 ==='
for h in 172.28.154.37 172.28.154.38 172.28.154.39 172.28.154.40; do
  echo -n "  ping $h: "; ping -c1 -W2 $h >/dev/null 2>&1 && echo OK || echo FAIL
done
echo -n '  apiserver 172.28.154.35:6443 '; timeout 4 bash -c 'exec 3<>/dev/tcp/172.28.154.35/6443' 2>/dev/null && echo OK || echo FAIL
echo
echo '=== 对照：管理机 -> 阿里云元数据/内网 DNS ==='
echo -n '  100.100.100.200:80 '; timeout 4 bash -c 'exec 3<>/dev/tcp/100.100.100.200/80' 2>/dev/null && echo OK || echo FAIL
echo
echo '=== 完整路由表 ==='
ip route
echo
echo '=== kube-system 存储相关组件全貌 ==='
timeout 20 $K -n kube-system get all 2>&1 | grep -iE 'csi|nas|storage' | head -20
echo
echo '=== apisix 命名空间最终状态 ==='
timeout 20 $K -n ingress-apisix get pods -o wide 2>&1
echo
echo '=== apisix 依赖的 etcd Service ==='
timeout 15 $K -n ingress-apisix get svc 2>&1
echo
echo '=== kubectl 版本 skew 检查 ==='
timeout 15 $K version 2>&1 | head -6