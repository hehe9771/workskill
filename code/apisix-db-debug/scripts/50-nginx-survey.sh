#!/bin/bash
echo '=== 1. nginx-web 容器信息 ==='
docker inspect nginx-web --format 'Image={{.Config.Image}}
Mounts:{{range .Mounts}}
  {{.Source}} -> {{.Destination}}{{end}}' 2>&1
echo
echo '=== 2. nginx 配置结构 ==='
docker exec nginx-web sh -c 'ls -l /etc/nginx/ /etc/nginx/conf.d/ 2>&1' 2>&1
echo '--- nginx.conf 的 include ---'
docker exec nginx-web sh -c 'grep -nE "include|server_name|listen|proxy_pass" /etc/nginx/nginx.conf 2>&1' 2>&1
echo '--- conf.d 内容 ---'
docker exec nginx-web sh -c 'for f in /etc/nginx/conf.d/*; do echo "### $f"; cat "$f"; done' 2>&1 | head -80

echo
echo '=== 3. DNS 解析 ==='
for d in rancher.nbmarket.cn harbor.nbmarket.cn jenkins.nbmarket.cn; do
  echo -n "$d -> "; getent hosts $d | awk '{print $1}' | paste -sd' ' || echo 'NO DNS'
done
echo '--- 本机 /etc/hosts ---'
grep -vE '^\s*#|^\s*$' /etc/hosts

echo
echo '=== 4. Jenkins 状态 ==='
ss -lntp | grep -E ':8000' || echo '8000 NOT LISTENING'
curl -s -o /dev/null -w 'localhost:8000 -> HTTP %{http_code}\n' --max-time 8 http://127.0.0.1:8000/ 2>&1
ps -ef | grep -c '[j]enkins.war'

echo
echo '=== 5. Rancher 暴露方式 ==='
docker ps --format '{{.Names}}\t{{.Image}}\t{{.Ports}}' | grep -E 'rancher|nginx'
curl -sk -o /dev/null -w 'https://127.0.0.1 (Host: rancher.nbmarket.cn) -> HTTP %{http_code}\n' --max-time 8 -H 'Host: rancher.nbmarket.cn' https://127.0.0.1/ 2>&1

echo
echo '=== 6. 是否有可用证书 ==='
docker exec nginx-web sh -c 'ls -l /etc/nginx/certs /etc/letsencrypt 2>/dev/null' 2>&1 || echo 'nginx 容器内无证书目录'
ls -l /etc/letsencrypt/live 2>/dev/null || echo '宿主机无 letsencrypt'