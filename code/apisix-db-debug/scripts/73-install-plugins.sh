#!/bin/bash
set -uo pipefail
STAGE=/data/jenkins-plugins-staging
PHOME=/data/.jenkins/plugins
LOG=/export/install/jenkins.log
JAR=/export/install/jenkins.war

echo '############ 1. 解压 .jpi（只取文件，不解展开目录） ############'
rm -rf "$STAGE"; mkdir -p "$STAGE"
7z x /upload/all.7z -o"$STAGE" '*.jpi' -y >/tmp/7z-extract.log 2>&1
echo "  解压退出码: $?"
echo "  .jpi 数量: $(ls "$STAGE"/*.jpi 2>/dev/null | wc -l)"
echo "  总大小: $(du -sh "$STAGE" | awk '{print $1}')"
echo '  --- 抽样校验是否为合法 zip ---'
for f in $(ls "$STAGE"/*.jpi | head -3); do
  printf '    %-45s ' "$(basename "$f")"
  unzip -l "$f" >/dev/null 2>&1 && echo 'OK' || echo 'BROKEN'
done

echo
echo '############ 2. 停止 Jenkins ############'
PID=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
if [ -n "$PID" ]; then
  kill "$PID"
  for i in $(seq 1 30); do kill -0 "$PID" 2>/dev/null || { echo "  已退出（$((i*2))s）"; break; }; sleep 2; done
  kill -0 "$PID" 2>/dev/null && { kill -9 "$PID"; echo '  强制终止'; }
else
  echo '  Jenkins 未运行'
fi
ss -lntp | grep -q ':8000' && echo '  端口仍占用' || echo '  端口已释放'

echo
echo '############ 3. 安装插件 ############'
BK=/data/jenkins-plugins-backup-$(date +%Y%m%d-%H%M%S)
cp -a "$PHOME" "$BK" 2>/dev/null; echo "  原目录备份: $BK"
cp -f "$STAGE"/*.jpi "$PHOME"/
chown -R root:root "$PHOME"
echo "  已放入: $(ls "$PHOME"/*.jpi 2>/dev/null | wc -l) 个 .jpi"

echo
echo '############ 4. 启动 Jenkins ############'
cd /export/install || exit 1
JENKINS_HOME=/data/.jenkins setsid nohup java -jar "$JAR" --httpPort=8000 >> "$LOG" 2>&1 < /dev/null &
sleep 5
NEWPID=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
echo "  PID: ${NEWPID:-未启动}"

echo
echo '############ 5. 等待就绪（最多 240s） ############'
OK=0
for i in $(seq 1 48); do
  CODE=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 http://127.0.0.1:8000/login || true)
  if [ "$i" -le 6 ] || [ $((i % 4)) -eq 0 ]; then echo "  T+$((i*5))s -> ${CODE:-timeout}"; fi
  if [ "$CODE" = "200" ]; then OK=1; break; fi
  sleep 5
done

echo
echo '############ 6. 结果 ############'
if [ "$OK" != "1" ]; then
  echo '  !!! 启动失败，回滚'
  P=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1); [ -n "$P" ] && kill -9 "$P"
  rm -f "$PHOME"/*.jpi
  cd /export/install && JENKINS_HOME=/data/.jenkins setsid nohup java -jar "$JAR" --httpPort=8000 >> "$LOG" 2>&1 < /dev/null &
  echo '  已回滚为空插件状态'
  tail -30 "$LOG"
  exit 1
fi

echo '  Jenkins 已就绪'
echo
echo '  --- 加载失败 / 版本不满足的插件 ---'
grep -E 'Failed to load|requires Jenkins|is disabled|Deprecated' "$LOG" | tail -15 || echo '  无'
echo
echo '  --- 插件加载统计 ---'
echo "    .jpi 文件数: $(ls "$PHOME"/*.jpi 2>/dev/null | wc -l)"
echo "    已禁用: $(ls "$PHOME"/*.disabled 2>/dev/null | wc -l)"
echo
echo '  --- API 核验（admin） ---'
curl -s -u 'admin:Harbor@12345#' 'http://127.0.0.1:8000/pluginManager/api/json?depth=1&tree=plugins[shortName,version,active]' \
  | head -c 600; echo
echo
echo '  --- 经 nginx 域名 ---'
curl -s -o /dev/null -w '  jenkins.juqinglan.com/login -> %{http_code}\n' --max-time 8 -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login