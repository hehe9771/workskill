#!/bin/bash
echo '=== 1. Docker 数据根目录 ==='
docker info --format 'DockerRootDir={{.DockerRootDir}}  Driver={{.Driver}}'
echo
echo '=== 2. /data 顶层权限与被 chmod 波及的范围 ==='
ls -ld /data /data/docker /data/harbor-data 2>&1
echo '--- overlay2 抽样 ---'
ls -ld /data/docker/overlay2 2>&1
ls -l /data/docker/overlay2/$(ls /data/docker/overlay2 | head -1)/diff/etc/hostname 2>/dev/null || echo '（抽样文件不存在，换一个）'
echo
echo '=== 3. harbor-log 的启动命令 ==='
docker inspect harbor-log --format 'Entrypoint={{.Config.Entrypoint}} Cmd={{.Config.Cmd}}' 2>&1
echo
echo '=== 4. harbor-log 镜像内查找入口脚本 ==='
docker run --rm --entrypoint sh goharbor/harbor-log:v2.4.1 -c 'ls -l /entrypoint.sh /usr/local/bin/ 2>&1 | head -10' 2>&1
echo
echo '=== 5. harbor-log 镜像内 sudo 是否被 entrypoint 用到 ==='
docker run --rm --entrypoint sh goharbor/harbor-log:v2.4.1 -c 'grep -l sudo /entrypoint.sh 2>/dev/null && sed -n "1,40p" /entrypoint.sh' 2>&1 | head -45
echo
echo '=== 6. 既有容器（Rancher）是否也被波及 ==='
docker exec inspiring_sammet sh -c 'ls -l /etc/passwd /bin/sh 2>&1 | head -4' 2>&1 || echo 'exec 失败'
echo
echo '=== 7. 镜像加载时间（判断是否 chmod 前已存在） ==='
docker images --format '{{.Repository}}:{{.Tag}}\t{{.CreatedSince}}' | grep -E 'goharbor|rancher/rancher' | head -20