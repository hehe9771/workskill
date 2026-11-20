#!/bin/bash
K=/usr/bin/kubectl
echo '=== csi-plugin 中 CreateVolume / 建目录相关日志（近 2h） ==='
for p in csi-plugin-hl4cb csi-plugin-p9rnc csi-plugin-w2ljd csi-plugin-wql5z; do
  echo "--- $p ---"
  timeout 20 $K -n kube-system logs $p -c csi-plugin --since=2h 2>/dev/null | grep -iE 'CreateVolume|Mkdir|nas-|nfs' | head -6
done
echo
echo '=== csi-plugin 是否有其他 mount 成功的 NFS 记录 ==='
timeout 20 $K -n kube-system logs csi-plugin-wql5z -c csi-plugin --since=2h 2>/dev/null | grep -icE 'success|mounted' | head -3
echo
echo '=== 所有 DaemonSet / Deployment（找 provisioner） ==='
timeout 20 $K -n kube-system get ds,deploy 2>&1 | head -20