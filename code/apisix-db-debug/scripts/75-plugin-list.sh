#!/bin/bash
echo '=== 1. 包内 .jpi 与已装 .jpi 的差集 ==='
7z l -ba /upload/all.7z 2>/dev/null | grep -E '\.(jpi|hpi)$' | awk '{print $NF}' | sort > /tmp/arch.txt
cd /data/.jenkins/plugins && ls *.jpi 2>/dev/null | sort > /tmp/inst.txt
echo "  包内: $(wc -l < /tmp/arch.txt)  已装: $(wc -l < /tmp/inst.txt)"
echo '  --- 包内有、目录中没有 ---'
comm -23 /tmp/arch.txt /tmp/inst.txt

echo
echo '=== 2. 插件目录里除了 .jpi 还有什么 ==='
ls -la /data/.jenkins/plugins | head -8
echo "  目录数: $(find /data/.jenkins/plugins -maxdepth 1 -type d | wc -l)"

echo
echo '=== 3. pluginManager API（长超时） ==='
curl -sS --max-time 30 -u 'admin:Harbor@12345#' \
  'http://127.0.0.1:8000/pluginManager/api/json?depth=1&tree=plugins[shortName,version,active,enabled]' \
  -o /tmp/plugins.json -w 'http=%{http_code} size=%{size_download}\n' 2>&1
echo "--- 已加载插件数 ---"
python3 - <<'PY'
import json
try:
    d = json.load(open('/tmp/plugins.json'))
    ps = d.get('plugins', [])
    print('total:', len(ps))
    print('active:', sum(1 for p in ps if p.get('active')))
    print('inactive:', sum(1 for p in ps if not p.get('active')))
    bad = [p['shortName'] for p in ps if not p.get('active')]
    print('inactive list:', ', '.join(bad[:20]) if bad else '无')
except Exception as e:
    print('解析失败:', e)
    print(open('/tmp/plugins.json').read()[:300])
PY

echo
echo '=== 4. 关键插件抽查 ==='
for p in git workflow-aggregator pipeline-model-definition blueocean credentials maven-plugin nodejs kubernetes docker-workflow; do
  v=$(python3 -c "
import json
try:
    d=json.load(open('/tmp/plugins.json'))
    m=[x for x in d['plugins'] if x['shortName']=='$p']
    print(m[0]['version']+' active='+str(m[0]['active'])) if m else print('未加载')
except Exception as e: print('n/a')
")
  printf '  %-32s %s\n' "$p" "$v"
done

echo
echo '=== 5. 启动耗时与内存占用 ==='
P=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
echo "  PID=$P  内存: $(ps -o rss= -p $P | awk '{printf "%.0fMB", $1/1024}')"
echo "  进程启动: $(ps -o lstart= -p $P)"