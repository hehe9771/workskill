#!/bin/bash
echo '=== kubectl ==='
which kubectl || echo NOT_FOUND
echo '=== kube config ==='
ls -la ~/.kube/ 2>/dev/null || echo NO_KUBE_DIR
ls -la /etc/kubernetes/ 2>/dev/null || echo NO_ETC_K8S
echo '=== 本机内网IP ==='
ip -4 addr show | grep 'inet ' | grep -v 127.0.0.1
echo '=== 集群 6443 连通性 ==='
for h in 172.28.154.39 172.28.154.40 172.28.154.38 172.28.154.37; do
  if timeout 3 bash -c "exec 3<>/dev/tcp/$h/6443" 2>/dev/null; then
    echo "$h:6443 OK"
  else
    echo "$h:6443 FAIL"
  fi
done
echo '=== 是否已有容器运行时 ==='
which docker crictl ctr 2>/dev/null || echo NONE
echo '=== 本机监听端口 ==='
ss -lntp 2>/dev/null | head -20