#!/bin/bash
K=/usr/bin/kubectl
P=csi-plugin-wql5z
echo '=== csi-plugin 是否 hostNetwork ==='
timeout 15 $K -n kube-system get pod $P -o jsonpath='{.spec.hostNetwork}{"\n"}' 2>&1
echo '=== 容器里有哪些网络工具 ==='
timeout 15 $K -n kube-system exec $P -c csi-plugin -- sh -c 'command -v curl wget nc nslookup 2>/dev/null; echo "---"; ls /usr/bin | head -20' 2>&1 | head -20
echo
echo '=== 节点侧访问元数据：RAM 角色 ==='
timeout 20 $K -n kube-system exec $P -c csi-plugin -- sh -c 'curl -s --max-time 3 http://100.100.100.200/latest/meta-data/ram/security-credentials/ 2>&1' 2>&1 | head -5
echo
echo '=== 节点侧 vpc/vswitch ==='
timeout 20 $K -n kube-system exec $P -c csi-plugin -- sh -c 'for k in instance-id vpc-id vswitch-id zone-id; do echo -n "$k: "; curl -s --max-time 3 http://100.100.100.200/latest/meta-data/$k; echo; done' 2>&1 | head -10