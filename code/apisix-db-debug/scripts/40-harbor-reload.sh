#!/bin/bash
cd /upload/harbor || exit 1
echo '############ 1. 停止 Harbor ############'
docker-compose down -v 2>&1 | tail -15

echo
echo '############ 2. 删除全部 goharbor 镜像 ############'
TAGS=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep -i goharbor)
echo "$TAGS" | wc -l
echo "$TAGS" | xargs -r docker rmi -f 2>&1 | tail -8
echo '--- 剩余 goharbor 镜像 ---'
docker images --format '{{.Repository}}:{{.Tag}}' | grep -ci goharbor || echo 0

echo
echo '############ 3. 重新加载离线包（588M，需要 1-3 分钟） ############'
time docker load -i harbor.v2.4.1.tar.gz 2>&1 | tail -20

echo
echo '############ 4. 验证镜像内权限 ############'
echo '--- harbor-log 关键文件 ---'
docker run --rm --entrypoint sh goharbor/harbor-log:v2.4.1 -c 'ls -l /etc/sudo.conf /usr/lib/sudo/sudoers.so /usr/local/bin/start.sh' 2>&1
echo '--- 对照：harbor-core 内 /etc/passwd ---'
docker run --rm --entrypoint sh goharbor/harbor-core:v2.4.1 -c 'ls -l /etc/passwd' 2>&1

echo
echo '############ 5. 镜像清单核对 ############'
docker images --format '{{.Repository}}:{{.Tag}}' | grep -i goharbor | wc -l