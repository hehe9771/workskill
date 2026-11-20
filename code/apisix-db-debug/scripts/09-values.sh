#!/bin/bash
K=/usr/bin/kubectl
echo '=== helm release apisix 的 persistence/etcd 配置 ==='
timeout 20 helm -n ingress-apisix get values apisix 2>/dev/null | sed -n '/etcd:/,/^[a-z]/p' | head -60
echo '--- 全量 values 中的 storageClass 行 ---'
timeout 20 helm -n ingress-apisix get values apisix 2>/dev/null | grep -niE 'storageclass|persistence|size|server|nas' | head -20
echo
echo '=== etcd statefulset volumeClaimTemplates ==='
timeout 20 $K -n ingress-apisix get sts apisix-etcd -o jsonpath='{.spec.volumeClaimTemplates[0].spec}' 2>&1; echo
echo
echo '=== cattle-system helm-operation-* Pod 详情 ==='
timeout 20 $K -n cattle-system get pods 2>&1 | head -10
timeout 25 $K -n cattle-system describe pod -l app=helm-operation 2>&1 | grep -E 'Image:|Reason:|Message:' | head -10
echo
echo '=== 所有使用 NAS 的 PV（是否只有 apisix） ==='
timeout 20 $K get pv -o custom-columns=NAME:.metadata.name,SC:.spec.storageClassName,CLAIM:.spec.claimRef.name 2>&1