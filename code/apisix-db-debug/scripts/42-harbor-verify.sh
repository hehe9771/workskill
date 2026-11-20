#!/bin/bash
cd /upload/harbor || exit 1
HOST=$(grep -E '^hostname:' harbor.yml | awk '{print $2}')
PORT=$(grep -A3 '^http:' harbor.yml | grep -E '^\s+port:' | awk '{print $2}')
echo "hostname=$HOST port=$PORT"
echo

echo '############ 回收 /data 顶层 777 ############'
chmod 755 /data
ls -ld /data /data/harbor-data

echo
echo '############ 等待健康检查（60s） ############'
sleep 60
docker-compose ps --format 'table {{.Name}}\t{{.Status}}' 2>/dev/null

echo
echo '############ API 探测 ############'
curl -s -o /dev/null -w 'systeminfo -> HTTP %{http_code}\n' --max-time 10 "http://$HOST:$PORT/api/v2.0/systeminfo"
curl -s --max-time 10 "http://$HOST:$PORT/api/v2.0/systeminfo" | head -c 300; echo

echo
echo '############ 失败容器日志（若有） ############'
for c in harbor-core harbor-db harbor-portal harbor-jobservice nginx registry registryctl redis harbor-log; do
  st=$(docker inspect -f '{{.State.Status}}' $c 2>/dev/null)
  [ "$st" != "running" ] && { echo "--- $c ($st) ---"; docker logs $c --tail 10 2>&1; }
done
echo '(以上无输出即全部 running)'

echo
echo '############ Docker insecure-registries 配置 ############'
cat /etc/docker/daemon.json 2>/dev/null || echo 'NO daemon.json'

echo
echo '############ docker login 测试 ############'
grep -E '^harbor_admin_password:' harbor.yml
echo 'Harbor@12345#' | docker login "$HOST:$PORT" -u admin --password-stdin 2>&1 | tail -3