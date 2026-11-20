#!/bin/bash
cd /upload/harbor || exit 1
echo '=== 1. 容器状态 ==='
docker ps -a --format '{{.Names}}\t{{.Status}}\t{{.Ports}}' | grep -E 'harbor|registry|redis|nginx|portal|jobservice' || echo 'NO HARBOR CONTAINERS'
echo
echo '=== 2. 1514 端口监听情况 ==='
ss -lntp | grep 1514 || echo '1514 NOT LISTENING'
echo
echo '=== 3. compose 里的日志驱动配置 ==='
grep -n -A4 'logging:' docker-compose.yml | head -40
echo
echo '=== 4. harbor-log 容器日志 ==='
docker logs harbor-log --tail 30 2>&1
echo
echo '=== 5. localhost 解析 ==='
getent ahosts localhost | head -6
echo '--- /etc/hosts ---'
grep -n 'localhost' /etc/hosts
echo
echo '=== 6. IPv6 状态 ==='
cat /proc/sys/net/ipv6/conf/all/disable_ipv6 2>/dev/null || echo 'no ipv6 sysctl'
ip -6 addr show lo 2>/dev/null | head -5
echo
echo '=== 7. compose 版本来源 ==='
which docker-compose; docker-compose --version 2>&1 | head -2; file $(which docker-compose) 2>/dev/null | head -2