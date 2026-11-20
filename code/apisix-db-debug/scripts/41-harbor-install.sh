#!/bin/bash
cd /upload/harbor || exit 1
HOST=$(grep -E '^hostname:' harbor.yml | awk '{print $2}')
PORT=$(grep -A3 '^http:' harbor.yml | grep -E '^\s+port:' | awk '{print $2}')
echo "hostname=$HOST  http_port=$PORT"
echo

echo '############ 执行 install.sh ############'
./install.sh 2>&1 | tail -40
RC=${PIPESTATUS[0]}
echo "install.sh exit code = $RC"

echo
echo '############ 容器状态 ############'
docker-compose ps 2>&1

echo
echo '############ 1514 监听 ############'
ss -lntp | grep 1514 || echo '1514 NOT LISTENING'

echo
echo '############ harbor-log 最近日志 ############'
docker logs harbor-log --tail 15 2>&1

echo
echo '############ 网页探测 ############'
curl -s -o /dev/null -w "http://$HOST:$PORT -> HTTP %{http_code} (%{time_total}s)\n" --max-time 10 "http://$HOST:$PORT/" 2>&1
curl -s -o /dev/null -w "http://127.0.0.1:$PORT -> HTTP %{http_code}\n" --max-time 10 "http://127.0.0.1:$PORT/" 2>&1