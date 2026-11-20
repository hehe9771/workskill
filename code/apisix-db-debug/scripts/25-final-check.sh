#!/bin/bash
K=/usr/bin/kubectl
NS=ingress-apisix
echo '=== 最终 Pod 状态 ==='
timeout 20 $K -n $NS get pods -o wide 2>&1
echo
echo '=== StorageClass 默认标记 ==='
timeout 20 $K get sc -o custom-columns=NAME:.metadata.name,DEFAULT:.metadata.annotations.storageclass\.kubernetes\.io/is-default-class 2>&1
echo
echo '=== 新 PVC/PV 绑定的 server ==='
timeout 20 $K get pv -o custom-columns=NAME:.metadata.name,CLAIM:.spec.claimRef.name,SC:.spec.storageClassName,SERVER:.spec.csi.volumeAttributes.server 2>&1
echo
echo '=== etcd 集群健康（3 端点） ==='
timeout 25 $K -n $NS exec apisix-etcd-0 -- \
  etcdctl --endpoints=http://apisix-etcd-0.apisix-etcd-headless.ingress-apisix.svc.cluster.local:2379,http://apisix-etcd-1.apisix-etcd-headless.ingress-apisix.svc.cluster.local:2379,http://apisix-etcd-2.apisix-etcd-headless.ingress-apisix.svc.cluster.local:2379 endpoint health 2>&1 | head -5
echo
echo '=== 网关 Service ==='
timeout 20 $K -n $NS get svc apisix-gateway 2>&1
echo '--- 网关 HTTP 探测（LB:80，404 即代表 APISIX 已工作）---'
timeout 15 curl -s -o /dev/null -w 'HTTP %{http_code} in %{time_total}s\n' http://47.99.229.241/ 2>&1
echo
echo '=== dashboard Service 探测 ==='
timeout 20 $K -n $NS get svc apisix-dashboard 2>&1