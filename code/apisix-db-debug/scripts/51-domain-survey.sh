#!/bin/bash
echo '=== 1. 本机公网 IP（元数据） ==='
curl -s --max-time 3 http://100.100.100.200/latest/meta-data/public-ipv4; echo
curl -s --max-time 5 http://100.100.100.200/latest/meta-data/eipv4 2>/dev/null; echo

echo
echo '=== 2. Rancher 自己的 SERVER_URL ==='
docker exec inspiring_sammet env 2>/dev/null | grep -iE 'CATTLE_SERVER_URL|CATTLE_BOOTSTRAP' || echo '未设置（用默认）'
docker exec inspiring_sammet sh -c 'cat /var/lib/rancher/management-state/... 2>/dev/null' 2>/dev/null | head -2

echo
echo '=== 3. juqinglan.com 系域名解析 ==='
for d in rancher.juqinglan.com harbor.juqinglan.com jenkins.juqinglan.com juqinglan.com; do
  echo -n "$d -> "; (getent hosts $d | awk '{print $1}' | paste -sd' ') || true; echo
done

echo
echo '=== 4. 123.56.230.69 是什么 ==='
curl -skI --max-time 8 https://123.56.230.69/ -H 'Host: rancher.nbmarket.cn' 2>&1 | head -8
echo '--- HTTP 80 ---'
curl -sI --max-time 8 http://123.56.230.69/ -H 'Host: harbor.nbmarket.cn' 2>&1 | head -5

echo
echo '=== 5. 本机 443 对不同 Host 的响应 ==='
for h in rancher.juqinglan.com rancher.nbmarket.cn; do
  echo -n "$h -> "; curl -sk -o /dev/null -w '%{http_code}\n' --max-time 6 -H "Host: $h" https://127.0.0.1/
done

echo
echo '=== 6. nginx 挂载目录内容 ==='
ls -la /opt/nginx-proxy/ /opt/nginx-proxy/conf.d/ 2>&1

echo
echo '=== 7. 宿主机是否有 juqinglan 证书 ==='
find / -maxdepth 4 -name '*.pem' -o -maxdepth 4 -name '*.crt' 2>/dev/null | grep -viE 'ca-cert|ssl/certs' | head -10