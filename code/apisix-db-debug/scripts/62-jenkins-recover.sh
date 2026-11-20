#!/bin/bash
set -uo pipefail
OLD_PID=5967
ARCHIVE=$(ls -d /data/jenkins-old-home-* 2>/dev/null | head -1)
NEWHOME=/data/.jenkins
LOG=/export/install/jenkins.log

echo '=== 1. 优雅停止旧 Jenkins (PID '"$OLD_PID"') ==='
kill "$OLD_PID" 2>/dev/null
for i in $(seq 1 30); do
  kill -0 "$OLD_PID" 2>/dev/null || { echo "  已退出（$((i*2))s）"; break; }
  sleep 2
done
if kill -0 "$OLD_PID" 2>/dev/null; then
  echo '  超时，强制终止'; kill -9 "$OLD_PID"; sleep 2
fi
echo -n '  8000 端口: '; ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/占用 pid=\1/p' | head -1 || true
ss -lntp | grep -q ':8000' && echo '  端口仍被占用' || echo '  端口已释放'

echo
echo '=== 2. 用留档目录做一次最终同步 ==='
if [ -n "$ARCHIVE" ]; then
  echo "  留档: $ARCHIVE"
  if command -v rsync >/dev/null 2>&1; then
    rsync -a --delete "$ARCHIVE"/ "$NEWHOME"/ && echo '  rsync 完成'
  else
    cp -a "$ARCHIVE"/. "$NEWHOME"/ && echo '  cp 完成（无 rsync）'
  fi
fi
echo "  文件数: $(find "$NEWHOME" -type f | wc -l)  大小: $(du -sm "$NEWHOME" | awk '{print $1}')MB"
echo "  initialAdminPassword: $(ls -l "$NEWHOME/secrets/initialAdminPassword" 2>/dev/null || echo 缺失)"

echo
echo '=== 3. 带 JENKINS_HOME 启动 ==='
cd /export/install || exit 1
JENKINS_HOME="$NEWHOME" setsid nohup java -jar /export/install/jenkins.war --httpPort=8000 \
  >> "$LOG" 2>&1 < /dev/null &
sleep 8

NEWPID=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
echo "  8000 端口持有者: ${NEWPID:-无}"
if [ -z "$NEWPID" ]; then echo '  启动失败，日志：'; tail -30 "$LOG"; exit 1; fi
echo '  --- 进程环境 ---'
tr '\0' '\n' < "/proc/$NEWPID/environ" | grep -E '^JENKINS_HOME=' || echo '  JENKINS_HOME 未设置！'

echo
echo '=== 4. 等待就绪 ==='
OK=0
for i in $(seq 1 18); do
  CODE=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 http://127.0.0.1:8000/login || true)
  echo "  T+$((i*5))s /login -> ${CODE:-timeout}"
  [ "$CODE" = "200" ] && { OK=1; break; }
  sleep 5
done

echo
echo '=== 5. 结果 ==='
if [ "$OK" = "1" ]; then
  echo "  Jenkins 正常，PID=$NEWPID，JENKINS_HOME=$NEWHOME"
  echo -n '  经 nginx 域名: '; curl -s -o /dev/null -w '%{http_code}\n' --max-time 8 -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login
  echo -n '  系统盘: '; df -h / | tail -1 | awk '{print $3"/"$2" ("$5")"}'
  echo -n '  数据盘: '; df -h /data | tail -1 | awk '{print $3"/"$2" ("$5")"}'
else
  echo '  !!! 未就绪'; tail -40 "$LOG"
fi