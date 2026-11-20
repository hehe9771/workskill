#!/bin/bash
K=/usr/bin/kubectl
echo '=== csi-plugin DaemonSet 容器列表 ==='
timeout 20 $K -n kube-system get ds csi-plugin -o jsonpath='{range .spec.template.spec.containers[*]}{.name}{"\n"}{end}' 2>&1
echo
echo '=== csi-plugin 所在节点 Pod ==='
timeout 20 $K -n kube-system get pods -o wide 2>&1 | grep csi-plugin
echo
echo '=== 节点上的镜像（含 nas/nfs 相关） ==='
timeout 20 $K describe node cn-hangzhou.172.28.154.37 2>&1 | sed -n '/Images:/,/System Info/p' | head -25
echo
echo '=== 管理机到 NAS 挂载点连通性 ==='
echo -n 'ping 10.67.35.44: '; timeout 5 ping -c 2 -W 2 10.67.35.44 2>&1 | tail -2
echo -n 'tcp 2049: '; timeout 8 bash -c 'exec 3<>/dev/tcp/10.67.35.44/2049' 2>&1 && echo OK || echo FAIL
echo
echo '=== NAS 域名解析 ==='
getent hosts 002gorlitl6znqpsxkq-yfj0.cn-hangzhou.nas.aliyuncs.com 2>&1
echo
echo '=== 本机 /root/.ssh 与节点免密 ==='
ls -la /root/.ssh/ 2>/dev/null | head -10
echo
echo '=== aliyun CLI ==='
which aliyun 2>/dev/null || echo NO_ALIYUN_CLI
echo
echo '=== helm 版本与 apisix release ==='
which helm && helm list -A 2>&1 | head -10