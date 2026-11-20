#!/bin/bash
set -uo pipefail

echo '############ 1. 准备数据目录 ############'
mkdir -p /data/nexus/data
chown -R 200:200 /data/nexus/data
ls -ld /data/nexus/data

echo
echo '############ 2. 清理旧容器（如有） ############'
docker rm -f nexus3 >/dev/null 2>&1 && echo '  已删除旧容器' || echo '  无旧容器'

echo
echo '############ 3. 启动 Nexus 3.37.3 ############'
docker run -d --name nexus3 --restart=always \
  -p 18081:8081 --privileged=true \
  -e TZ=Asia/Shanghai \
  -e NEXUS_CONTEXT= \
  -v /data/nexus/data:/nexus-data \
  sonatype/nexus3:latest 2>&1
echo '--- 容器状态 ---'
docker ps --filter name=nexus3 --format '{{.Names}}\t{{.Status}}\t{{.Ports}}'

echo
echo '############ 4. 等待就绪（最多 300s） ############'
OK=0
for i in $(seq 1 30); do
  CODE=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 http://127.0.0.1:18081/ || true)
  echo "  T+$((i*10))s  HTTP ${CODE:-timeout}"
  [ "$CODE" = "200" ] && { OK=1; break; }
  sleep 10
done

echo
if [ "$OK" = "1" ]; then
  echo '############ 5. 初始管理员密码 ############'
  docker exec nexus3 cat /nexus-data/admin.password 2>&1
  echo
  echo '--- 版本确认 ---'
  curl -s http://127.0.0.1:18081/service/rest/v1/status 2>&1
  echo
else
  echo '!!! 未就绪，最后 40 行日志：'
  docker logs nexus3 --tail=40 2>&1
fi