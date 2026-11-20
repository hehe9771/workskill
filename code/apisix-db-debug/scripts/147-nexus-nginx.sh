#!/bin/bash
set -uo pipefail
D=/opt/nginx-proxy/conf.d
BK=/root/nginx-proxy-backup-$(date +%Y%m%d-%H%M%S)
mkdir -p "$BK" && cp -a "$D"/. "$BK"/
echo "备份: $BK"

cat > "$D/nexus.conf" <<'EOF'
# Nexus 3.37.3  ->  172.28.154.33:18081
server {
    listen 80;
    server_name repo.juqinglan.com;

    client_max_body_size 0;
    chunked_transfer_encoding on;

    location / {
        proxy_pass http://172.28.154.33:18081;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_request_buffering off;
        proxy_read_timeout 600;
    }
}
EOF

echo '=== nginx -t ==='
docker exec nginx-web nginx -t 2>&1
echo '=== reload ==='
docker exec nginx-web nginx -s reload 2>&1 && echo reloaded
sleep 2

echo
echo '############ 中央仓库连通性（决定 proxy 仓库是否可用） ############'
for u in https://repo1.maven.org/maven2/ https://maven.aliyun.com/repository/public/; do
  echo -n "  $u -> "
  timeout 10 curl -s -o /dev/null -w '%{http_code}\n' "$u" 2>/dev/null || echo FAIL
done

echo
echo '############ 本地经 nginx 访问 ############'
curl -s -o /dev/null -w '  http://127.0.0.1/ (Host: repo.juqinglan.com) -> %{http_code}\n' -H 'Host: repo.juqinglan.com' http://127.0.0.1/
curl -s -o /dev/null -w '  经域名 REST API -> %{http_code}\n' -u 'admin:Nexus@2026#Adm1n' http://repo.juqinglan.com/service/rest/v1/repositories