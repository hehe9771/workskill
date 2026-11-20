#!/bin/bash
NEW=002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com
echo "=== 解析 $NEW ==="
getent hosts $NEW || echo DNS_FAIL
IP=$(getent hosts $NEW | awk '{print $1}' | head -1)
echo "IP=$IP"
echo
echo '=== 与集群网段对照 ==='
echo '集群 vSwitch: 172.28.144.0/20 / 节点: 172.28.154.37-40'
echo
echo '=== TCP 2049 探测 ==='
if timeout 8 bash -c "exec 3<>/dev/tcp/$IP/2049" 2>/dev/null; then echo "2049 OK"; else echo "2049 FAIL"; fi
echo '=== 老挂载点对照 ==='
if timeout 5 bash -c "exec 3<>/dev/tcp/10.67.35.44/2049" 2>/dev/null; then echo "old 2049 OK"; else echo "old 2049 FAIL"; fi