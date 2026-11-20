#!/bin/bash
K=/usr/bin/kubectl
NS=ingress-apisix
echo "=== describe pod apisix-etcd-0 (尾部事件) ==="
timeout 25 $K -n $NS describe pod apisix-etcd-0 2>&1 | sed -n '1,60p'
echo
echo "=== apisix-etcd-0 Events ==="
timeout 25 $K -n $NS describe pod apisix-etcd-0 2>&1 | sed -n '/Events:/,$p' | head -40
echo
echo "=== PVC/PV 详情 data-apisix-etcd-0 ==="
timeout 20 $K -n $NS get pvc data-apisix-etcd-0 -o yaml 2>&1 | grep -A6 -E 'annotations|status:|volumeName' | head -40
echo
echo "=== PV 详情 ==="
timeout 20 $K get pv nas-d792ce6e-1d68-4bf1-a805-4d0129d0eae9 -o yaml 2>&1 | grep -A10 -E 'spec:|csi:|volumeAttributes:' | head -50
echo
echo "=== NAS CSI 插件 Pod ==="
timeout 20 $K -n kube-system get pods 2>&1 | grep -i nas
echo
echo "=== nasplugin 相关 StorageClass 参数 ==="
timeout 20 $K get sc alicloud-nas-subpath -o yaml 2>&1 | sed -n '/parameters:/,$p' | head -20