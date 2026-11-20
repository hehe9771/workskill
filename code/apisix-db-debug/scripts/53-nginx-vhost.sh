#!/bin/bash
set -uo pipefail
D=/opt/nginx-proxy/conf.d
BK=/root/nginx-proxy-backup-$(date +%Y%m%d-%H%M%S)
mkdir -p "$BK" && cp -a "$D"/. "$BK"/
echo "备份: $BK"

cat > "$D/harbor.conf" <<'EOF'
# Harbor 2.4.1  ->  172.28.154.33:8088
server {
    listen 80;
    server_name harbor.juqinglan.com;

    client_max_body_size 0;
    chunked_transfer_encoding on;

    location / {
        proxy_pass http://172.28.154.33:8088;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_buffering off;
        proxy_request_buffering off;
        proxy_read_timeout 900;
    }
}
EOF

cat > "$D/jenkins.conf" <<'EOF'
# Jenkins  ->  172.28.154.33:8000
server {
    listen 80;
    server_name jenkins.juqinglan.com;

    client_max_body_size 0;

    location / {
        proxy_pass http://172.28.154.33:8000;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_read_timeout 300;
    }
}
EOF

echo
echo '=== nginx -t ==='
docker exec nginx-web nginx -t 2>&1
echo
echo '=== reload ==='
docker exec nginx-web nginx -s reload 2>&1 && echo reloaded
sleep 2

echo
echo '############ 本地验证（Host 头模拟域名） ############'
echo '--- harbor 首页 ---'
curl -s -o /dev/null -w 'HTTP %{http_code}  size=%{size_download}\n' -H 'Host: harbor.juqinglan.com' http://127.0.0.1/
curl -s -H 'Host: harbor.juqinglan.com' http://127.0.0.1/ | grep -oE '<title>[^<]*</title>' | head -1

echo '--- harbor API ---'
curl -s -o /dev/null -w 'systeminfo -> HTTP %{http_code}\n' -H 'Host: harbor.juqinglan.com' http://127.0.0.1/api/v2.0/systeminfo

echo '--- jenkins /login ---'
curl -s -o /dev/null -w 'HTTP %{http_code}  size=%{size_download}\n' -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login
curl -s -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login | grep -oE '<title>[^<]*</title>' | head -1

echo '--- jenkins 根路径（预期 403 + 跳转脚本） ---'
curl -s -o /dev/null -w 'HTTP %{http_code}\n' -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/

echo '--- 原有 rancher 跳转未受影响 ---'
curl -s -o /dev/null -w 'ranchfer.juqinglan.com -> HTTP %{http_code} Location=%{redirect_url}\n' -H 'Host: rancher.juqinglan.com' http://127.0.0.1/