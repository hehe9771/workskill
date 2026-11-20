#!/bin/bash
STAGE=/data/jenkins-plugins-staging
PHOME=/data/.jenkins/plugins
LOG=/export/install/jenkins.log
JAR=/export/install/jenkins.war

echo '=== 1. 包内非 .jpi 的单文件（防止再漏） ==='
7z l -ba /upload/all.7z 2>/dev/null | grep -vE '^\s*[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9:]+ D\.' \
  | awk '{print $NF}' | grep -vE '\.jpi$' | grep -v '/' | head -10

echo
echo '=== 2. 补齐 .hpi ==='
7z x /upload/all.7z -o"$STAGE" '*.hpi' -y >/dev/null 2>&1
ls -l "$STAGE"/*.hpi 2>/dev/null
cp -f "$STAGE"/*.hpi "$PHOME"/ 2>/dev/null && echo '  已复制 .hpi'
echo "  plugins 中 .jpi=$(ls $PHOME/*.jpi 2>/dev/null | wc -l)  .hpi=$(ls $PHOME/*.hpi 2>/dev/null | wc -l)"

echo
echo '=== 3. 重启 Jenkins ==='
PID=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
[ -n "$PID" ] && { kill "$PID"; for i in $(seq 1 30); do kill -0 "$PID" 2>/dev/null || break; sleep 2; done; }
kill -0 "$PID" 2>/dev/null && kill -9 "$PID"
ss -lntp | grep -q ':8000' && echo '  端口仍占用' || echo '  已停止'

cd /export/install || exit 1
JENKINS_HOME=/data/.jenkins setsid nohup java -jar "$JAR" --httpPort=8000 >> "$LOG" 2>&1 < /dev/null &
for i in $(seq 1 48); do
  CODE=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 http://127.0.0.1:8000/login || true)
  [ $((i % 4)) -eq 0 ] && echo "  T+$((i*5))s -> ${CODE:-timeout}"
  [ "$CODE" = "200" ] && break
  sleep 5
done

echo
echo '=== 4. 插件清单（API，关闭 globbing） ==='
curl -gsS --max-time 30 -u 'admin:Harbor@12345#' \
  'http://127.0.0.1:8000/pluginManager/api/json?depth=1&tree=plugins[shortName,version,active,enabled]' \
  -o /tmp/plugins.json -w '  http=%{http_code} size=%{size_download}\n'
python3 - <<'PY'
import json
try:
    d = json.load(open('/tmp/plugins.json'))
    ps = d.get('plugins', [])
    act = [p for p in ps if p.get('active')]
    ina = [p for p in ps if not p.get('active')]
    print(f"  已加载总数: {len(ps)}    active: {len(act)}    inactive: {len(ina)}")
    if ina:
        print('  inactive:', ', '.join(f"{p['shortName']}({p['version']})" for p in ina[:15]))
except Exception as e:
    print('  解析失败:', e)
    try: print(open('/tmp/plugins.json').read()[:200])
    except Exception: pass
PY

echo
echo '=== 5. 关键插件抽查 ==='
python3 - <<'PY'
import json
try:
    d = json.load(open('/tmp/plugins.json'))
    m = {p['shortName']: p for p in d['plugins']}
    for k in ['git','workflow-aggregator','pipeline-model-definition','blueocean','credentials',
              'maven-plugin','nodejs','kubernetes','docker-workflow','pipeline-maven']:
        p = m.get(k)
        print(f"  {k:32s} {p['version']+' active='+str(p['active']) if p else '未加载'}")
except Exception as e:
    print('  n/a', e)
PY

echo
echo '=== 6. 域名与资源 ==='
curl -s -o /dev/null -w '  jenkins.juqinglan.com/login -> %{http_code}\n' --max-time 8 -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login
P=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
echo "  PID=$P 内存=$(ps -o rss= -p $P | awk '{printf "%.0fMB",$1/1024}')"
echo "  plugins 目录大小: $(du -sh $PHOME | awk '{print $1}')"