#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=ingress-apisix
NEWSC=alicloud-nas-subpath-vpc
OLDSC=alicloud-nas-subpath
SERVER=002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com

cat > /tmp/new-sc.yaml <<EOF
apiVersion: storage.k8s.io/v1
kind: StorageClass
metadata:
  name: ${NEWSC}
  annotations:
    storageclass.kubernetes.io/is-default-class: "true"
mountOptions:
- nolock,tcp,noresvport
- vers=3
parameters:
  server: ${SERVER}:/k8s/
  volumeAs: subpath
provisioner: nasplugin.csi.alibabacloud.com
reclaimPolicy: Retain
volumeBindingMode: Immediate
EOF

echo '############ 1. 创建新 StorageClass ############'
$K apply -f /tmp/new-sc.yaml 2>&1

echo
echo '############ 2. 摘掉旧 SC 的 default 标记 ############'
$K annotate sc $OLDSC storageclass.kubernetes.io/is-default-class- --overwrite 2>&1

echo
echo '############ 3. SC 现状 ############'
$K get sc 2>&1

echo
echo '############ 4. etcd 缩容到 0 ############'
$K -n $NS scale sts apisix-etcd --replicas=0 2>&1
for i in $(seq 1 20); do
  n=$($K -n $NS get pods -l app.kubernetes.io/name=etcd --no-headers 2>/dev/null | wc -l)
  [ "$n" -eq 0 ] && { echo "  Pod 已清空"; break; }
  echo "  等待中... 剩余 $n"; sleep 5
done

echo
echo '############ 5. 删除旧 PVC / PV ############'
$K -n $NS delete pvc data-apisix-etcd-0 data-apisix-etcd-1 data-apisix-etcd-2 --wait=true 2>&1
PVS=$($K get pv -o custom-columns=NAME:.metadata.name,NS:.spec.claimRef.namespace --no-headers 2>/dev/null | awk '$2=="'"$NS"'"{print $1}')
echo "待删 PV: ${PVS:-无}"
[ -n "$PVS" ] && echo "$PVS" | xargs -r $K delete pv --wait=true 2>&1

echo
echo '############ 6. etcd 扩容回 3 ############'
$K -n $NS scale sts apisix-etcd --replicas=3 2>&1

echo
echo '############ 7. 观察 120s ############'
for i in $(seq 1 12); do
  sleep 10
  echo "---- T+$((i*10))s ----"
  $K -n $NS get pods --no-headers 2>&1
  $K -n $NS get pvc --no-headers 2>&1
done

echo
echo '############ 8. etcd-0 事件 ############'
$K -n $NS describe pod apisix-etcd-0 2>&1 | sed -n '/Events:/,$p' | tail -8