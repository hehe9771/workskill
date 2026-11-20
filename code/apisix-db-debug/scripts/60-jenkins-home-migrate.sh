#!/bin/bash
set -uo pipefail
OLD=/root/.jenkins
NEW=/data/.jenkins
LOG=/export/install/jenkins.log

echo '############ 0. 迁移前状态 ############'
OLD_SIZE=$(du -sm "$OLD" 2>/dev/null | awk '{print $1}')
echo "旧目录: $OLD  ${OLD_SIZE}MB"
echo "新目录: $NEW  $(du -sm "$NEW" 2>/dev/null | awk '{print $1}')MB"
ls -A "$NEW" | wc -l | xargs echo "新目录文件数(迁移前):"
PID=$(pgrep -f 'jenkins.war' || true)
echo "Jenkins PID: ${PID:-none}"
[ -z "$PID" ] && { echo 'Jenkins 未运行，直接用当前进程信息启动'; }

echo
echo '############ 1. 停止 Jenkins（SIGTERM 优雅退出） ############'
if [ -n "$PID" ]; then
  kill "$PID"
  for i in $(seq 1 30); do
    if ! kill -0 "$PID" 2>/dev/null; then echo "  已退出（${i}s）"; break; fi
    sleep 2
  done
  kill -0 "$PID" 2>/dev/null && { echo '  优雅退出超时，强制 kill -9'; kill -9 "$PID"; sleep 2; }
fi
pgrep -f 'jenkins.war' >/dev/null && echo '仍在运行！' || echo '确认已停止'

echo
echo '############ 2. 复制数据（保留权限/时间戳） ############'
cp -a "$OLD/." "$NEW/"
echo "源文件数: $(find "$OLD" -type f | wc -l)"
echo "目标文件数: $(find "$NEW" -type f | wc -l)"
echo "源大小: $(du -sm "$OLD" | awk '{print $1}')MB  目标大小: $(du -sm "$NEW" | awk '{print $1}')MB"

echo
echo '############ 3. 带 JENKINS_HOME 启动 ############'
cd /export/install || exit 1
JENKINS_HOME="$NEW" setsid nohup java -jar /export/install/jenkins.war --httpPort=8000 \
  >> "$LOG" 2>&1 < /dev/null &
sleep 3
NEWPID=$(pgrep -f 'jenkins.war' || true)
echo "新 PID: ${NEWPID:-启动失败}"
[ -z "$NEWPID" ] && { echo '启动失败，查看日志：'; tail -30 "$LOG"; exit 1; }
echo '--- 进程环境确认 ---'
tr '\0' '\n' < "/proc/${NEWPID}/environ" | grep -E '^JENKINS_HOME=' || echo 'JENKINS_HOME 未设置！'

echo
echo '############ 4. 等待 Jenkins 就绪（最多 90s） ############'
OK=0
for i in $(seq 1 18); do
  CODE=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 http://127.0.0.1:8000/login || true)
  echo "  T+$((i*5))s  /login -> ${CODE:-timeout}"
  [ "$CODE" = "200" ] && { OK=1; break; }
  sleep 5
done

if [ "$OK" = "1" ]; then
  echo
  echo '############ 5. 验证数据落点与页面 ############'
  ls "$NEW" | head -8
  echo "--- 新目录大小: $(du -sm "$NEW" | awk '{print $1}')MB ---"
  echo "--- 初始密码文件: $(ls -l "$NEW/secrets/initialAdminPassword" 2>/dev/null || echo 缺失) ---"
  echo -n '  经 nginx（域名）: '; curl -s -o /dev/null -w '%{http_code}\n' --max-time 8 -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login
  echo
  echo '############ 6. 释放系统盘（旧数据挪到数据盘留档） ############'
  BK="/data/jenkins-old-home-$(date +%Y%m%d-%H%M%S)"
  mv "$OLD" "$BK" && echo "旧数据已移至: $BK"
  df -h / /data | tail -3
else
  echo
  echo '!!! Jenkins 未在 90s 内就绪，不做删除，旧数据保留在 /root/.jenkins'
  tail -40 "$LOG"
fi