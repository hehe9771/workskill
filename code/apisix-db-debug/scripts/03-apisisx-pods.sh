#!/bin/bash
K=/usr/bin/kubectl
echo '=== namespaces ==='
timeout 20 $K get ns 2>&1 | head -30
echo
echo '=== 全集群 Pod 概览（非 Running/Completed 的优先） ==='
timeout 30 $K get pods -A -o wide --no-headers 2>&1 | awk '{print $1"\t"$2"\t"$4"\t"$5"\t"$3"\t"$7}' | grep -v ' Running \| Completed ' | head -40
echo
echo '=== 所有 apisix/etcd/db 相关 Pod ==='
timeout 30 $K get pods -A -o wide 2>&1 | grep -iE 'apisix|etcd|mysql|postgres|mariadb|redis|database' | head -40
echo
echo '=== 相关 StatefulSet/Deployment ==='
timeout 20 $K get sts,deploy -A 2>&1 | grep -iE 'apisix|etcd|mysql|postgres|mariadb|redis' | head -30
echo
echo '=== 相关 PVC ==='
timeout 20 $K get pvc -A 2>&1 | head -30
echo
echo '=== 相关 StorageClass ==='
timeout 20 $K get sc 2>&1 | head -20
echo
echo '=== 相关 PV ==='
timeout 20 $K get pv 2>&1 | head -20