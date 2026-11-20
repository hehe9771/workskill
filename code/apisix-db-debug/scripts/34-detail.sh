#!/bin/bash
cd /upload/harbor || exit 1
echo '=== harbor-log start.sh ==='
docker run --rm --entrypoint cat goharbor/harbor-log:v2.4.1 /usr/local/bin/start.sh 2>&1
echo
echo '=== harbor-log 端口映射 ==='
grep -n -A3 'container_name: harbor-log' docker-compose.yml | head -20
grep -n '1514' docker-compose.yml
echo
echo '=== 离线包 ==='
ls -lh harbor.v2.4.1.tar.gz 2>&1
echo
echo '=== goharbor 镜像总数（含重新打 tag 的副本） ==='
docker images --format '{{.Repository}}:{{.Tag}}' | grep -cE 'goharbor'
echo
echo '=== 当前是否已有容器在用这些镜像 ==='
docker ps -a --format '{{.Names}}\t{{.Image}}' | grep -i harbor | head -15