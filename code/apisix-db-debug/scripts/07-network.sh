#!/bin/bash
echo '=== 多端口探测 NAS 挂载点 10.67.35.44 ==='
for p in 111 2049 22 443 80; do
  if timeout 5 bash -c "exec 3<>/dev/tcp/10.67.35.44/$p" 2>/dev/null; then echo "  $p OK"; else echo "  $p TIMEOUT/FAIL"; fi
done
echo
echo '=== 路由追踪（若可用） ==='
which traceroute mtr tracepath 2>/dev/null || echo NO_TRACEROUTE
command -v tracepath >/dev/null && timeout 20 tracepath -m 5 10.67.35.44 2>&1 | head -10
echo
echo '=== vSwitch 网段（元数据） ==='
curl -s --max-time 3 http://100.100.100.200/latest/meta-data/vswitch-cidr-block; echo
echo
echo '=== ACK NAS CSI 组件配置 ==='
K=/usr/bin/kubectl
timeout 15 $K -n kube-system get deploy 2>&1 | grep -iE 'csi|nas'
echo '--- alicloud-csi-plugin 容器参数 ---'
timeout 15 $K -n kube-system get deploy alicloud-csi-plugin -o jsonpath='{range .spec.template.spec.containers[*]}{.name}{" | "}{.args}{"\n"}{end}' 2>&1
echo '--- csi-nas 相关 configmap ---'
timeout 15 $K -n kube-system get cm 2>&1 | grep -iE 'csi|nas'
echo
echo '=== 是否装了 ACK addon CRD ==='
timeout 15 $K get crd 2>&1 | grep -i addon
echo
echo '=== Rancher 部署的 apisix chart values 中 storageClass ==='
timeout 15 helm -n ingress-apisix get values apisix 2>/dev/null | grep -A6 -iE 'persistence|storageClass|etcd' | head -40