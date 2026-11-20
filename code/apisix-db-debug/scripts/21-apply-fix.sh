#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NEW=002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com
NS=ingress-apisix
BK=/root/apisix-nas-fix-backup-$(date +%Y%m%d-%H%M%S)
mkdir -p "$BK"

echo "############ 0. 备份 ############"
$K get sc alicloud-nas-subpath -o yaml > "$BK/sc.yaml" 2>&1
$K -n $NS get sts apisix-etcd -o yaml > "$BK/sts.yaml" 2>&1
$K -n $NS get pvc -o yaml > "$BK/pvc.yaml" 2>&1
$K get pv -o yaml > "$BK/pv.yaml" 2>&1
echo "备份目录: $BK"
grep -E 'server:' "$BK/sc.yaml"

echo
echo "############ 1. 改 StorageClass 指向新挂载点 ############"
$K patch storageclass alicloud-nas-subpath --type=merge \
  -p "{\"parameters\":{\"server\":\"${NEW}:/k8s/\"}}" 2>&1
$K get sc alicloud-nas-subpath -o jsonpath='{.parameters.server}{"\n"}'

echo
echo "############ 2. etcd 缩容到 0 ############"
$K -n $NS scale sts apisix-etcd --replicas=0 2>&1
for i in $(seq 1 20); do
  n=$($K -n $NS get pods -l app.kubernetes.io/name=etcd --no-headers 2>/dev/null | wc -l)
  echo "  等待 Pod 消失... 剩余 $n"
  [ "$n" -eq 0 ] && break
  sleep 5
done

echo
echo "############ 3. 删除旧 PVC / PV ############"
$K -n $NS delete pvc data-apisix-etcd-0 data-apisix-etcd-1 data-apisix-etcd-2 --wait=true 2>&1
$K delete pv nas-d792ce6e-1d68-4bf1-a805-4d0129d0eae9 \
          nas-be668dd8-4865-4cd5-9583-db3c35237a2a \
          nas-e2447855-bfc5-47d2-87e0-3f9f8db23da7 --wait=true 2>&1

echo
echo "############ 4. etcd 扩容回 3 ############"
$K -n $NS scale sts apisix-etcd --replicas=3 2>&1

echo
echo "############ 5. 观察 90s ############"
for i in $(seq 1 9); do
  sleep 10
  echo "---- T+$((i*10))s ----"
  $K -n $NS get pods 2>&1
  $K -n $NS get pvc 2>&1 | tail -4
done

echo
echo "############ 6. 最新挂载事件 ############"
$K -n $NS describe pod apisix-etcd-0 2>&1 | sed -n '/Events:/,$p' | tail -8