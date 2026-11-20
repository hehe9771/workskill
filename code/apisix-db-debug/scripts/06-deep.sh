#!/bin/bash
K=/usr/bin/kubectl
echo '=== 节点 providerID / 区域 ==='
timeout 20 $K get nodes -o jsonpath='{range .items[*]}{.metadata.name}{"\t"}{.spec.providerID}{"\t"}{.metadata.labels.topology\.kubernetes\.io/zone}{"\n"}{end}' 2>&1
echo
echo '=== csi-plugin (172.28.154.37) 中 NAS 相关日志 ==='
timeout 30 $K -n kube-system logs csi-plugin-wql5z -c csi-plugin --tail=200 2>&1 | grep -iE 'nas|2049|nfs|mount' | tail -20
echo
echo '=== apisix init 容器日志 ==='
timeout 20 $K -n ingress-apisix logs apisix-5db9fd7c89-2g78s -c init-apache-apisix --tail=20 2>&1 | head -20
echo '--- 列出 apisix pod 的 init 容器名 ---'
timeout 20 $K -n ingress-apisix get pod apisix-5db9fd7c89-2g78s -o jsonpath='{range .spec.initContainers[*]}{.name}{"\n"}{end}' 2>&1
echo
echo '=== dashboard CrashLoop 日志 ==='
timeout 20 $K -n ingress-apisix logs apisix-dashboard-6c7fd96775-gg62j --tail=20 2>&1 | head -25
echo
echo '=== 集群内其他 storage 事件 ==='
timeout 20 $K get events -A --field-selector type=Warning 2>&1 | grep -iE 'mount|volume|nas|storage' | tail -15
echo
echo '=== 节点上的 /etc/hosts / resolv 是否影响 NAS 解析（管理机解析结果已知为 10.67.35.44） ==='
echo '=== 管理机路由到 NAS ==='
ip route get 10.67.35.44 2>&1
echo
echo '=== 管理机 VPC 元数据 ==='
curl -s --max-time 3 http://100.100.100.200/latest/meta-data/vpc-id 2>&1; echo
curl -s --max-time 3 http://100.100.100.200/latest/meta-data/vswitch-id 2>&1; echo
curl -s --max-time 3 http://100.100.100.200/latest/meta-data/region-id 2>&1; echo