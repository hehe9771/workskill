#!/bin/bash
echo '=== 1. 压缩包 ==='
ls -lh /upload/all.7z 2>&1
file /upload/all.7z 2>&1

echo
echo '=== 2. 解压工具 ==='
for t in 7z 7za 7zr p7zip unar; do command -v $t >/dev/null 2>&1 && echo "  $t: $(command -v $t)"; done
[ -z "$(command -v 7z 7za 7zr 2>/dev/null)" ] && echo '  未安装 7z 系工具'

echo
echo '=== 3. 压缩包内容概览 ==='
if command -v 7z >/dev/null 2>&1; then
  7z l /upload/all.7z 2>&1 | head -30
elif command -v 7za >/dev/null 2>&1; then
  7za l /upload/all.7z 2>&1 | head -30
fi

echo
echo '=== 4. Jenkins 状态 ==='
ss -lntp | grep ':8000' || echo '  8000 未监听'
echo -n '  /login -> '; curl -s -o /dev/null -w '%{http_code}\n' --max-time 5 http://127.0.0.1:8000/login
echo -n '  JENKINS_HOME: '; P=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1); [ -n "$P" ] && tr '\0' '\n' < /proc/$P/environ | grep '^JENKINS_HOME=' || echo 'unknown'

echo
echo '=== 5. Jenkins 配置状态（是否已完成初始化向导） ==='
ls /data/.jenkins/users/ 2>/dev/null | head -5 || echo '  无 users 目录（可能仍是初始向导）'
grep -oE '<useSecurity>[^<]*</useSecurity>|<hudson.security.[A-Za-z]+>' /data/.jenkins/config.xml 2>/dev/null | head -5 || echo '  config.xml 无安全配置'
ls /data/.jenkins/plugins 2>/dev/null | wc -l | xargs echo '  现有插件数:'

echo
echo '=== 6. 磁盘 ==='
df -h /data | tail -1