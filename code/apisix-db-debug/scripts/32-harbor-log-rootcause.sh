#!/bin/bash
cd /upload/harbor || exit 1
echo '=== A. 宿主机 sudo 文件权限 ==='
ls -l /etc/sudo.conf /usr/lib/sudo/sudoers.so 2>&1
echo
echo '=== B. harbor-log 服务定义 ==='
awk '/^  log:/,/^  [a-z]+:$/' docker-compose.yml | head -30
echo
echo '=== C. harbor-log 挂载点 ==='
docker inspect harbor-log --format '{{range .Mounts}}{{.Source}} -> {{.Destination}} ({{.Mode}}){{"\n"}}{{end}}' 2>&1
echo
echo '=== D. harbor-log 完整启动日志（首次） ==='
docker inspect harbor-log --format '{{.State.Status}} restarts={{.RestartCount}} exit={{.State.ExitCode}}' 2>&1
echo
echo '=== E. harbor-log 镜像里的 sudo 权限 ==='
docker run --rm --entrypoint sh goharbor/harbor-log:v2.4.1 -c 'ls -l /etc/sudo.conf /usr/lib/sudo/sudoers.so 2>&1; ls -ld /usr/lib/sudo 2>&1' 2>&1
echo
echo '=== F. harbor-log 入口脚本 ==='
docker run --rm --entrypoint cat goharbor/harbor-log:v2.4.1 /usr/local/bin/docker-entrypoint.sh 2>&1 | head -30