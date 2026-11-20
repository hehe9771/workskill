#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
NS=cattle-monitoring-system
G=http://127.0.0.1:13300

$K -n $NS port-forward svc/rancher-monitoring-grafana 13300:80 >/tmp/pf.log 2>&1 &
PF=$!
sleep 6

echo '############ 等待 provisioner 重载（最多 90s） ############'
FOUND=0
for i in $(seq 1 9); do
  CNT=$(curl -s --max-time 8 "$G/api/search?type=dash-db&limit=200" 2>/dev/null \
    | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    t=[x['title'] for x in d if x.get('title','').startswith('A-')]
    print(len(t))
except Exception: print(0)
")
  echo "  T+$((i*10))s  已出现 A- 开头的面板数: $CNT"
  [ "$CNT" -ge 3 ] && { FOUND=1; break; }
  sleep 10
done

echo
echo '############ 面板清单 ############'
curl -s --max-time 8 "$G/api/search?type=dash-db&limit=200" 2>/dev/null \
  | python3 -c "
import sys,json
d=json.load(sys.stdin)
for x in d:
    if x.get('title','').startswith('A-'):
        print(f\"  {x['title']:32s} uid={x['uid']}  url={x.get('url')}\")
"

echo
echo '############ 逐面板校验（面板数 / 是否 provisioned） ############'
for pair in "c8_-xuWnz:26:A-服务器监控" "uf1WYa87k:21:A-微服务监控" "PwMJtdvnz:23:A-kubernetes资源全面展示"; do
  uid=${pair%%:*}; rest=${pair#*:}; expect=${rest%%:*}; title=${rest#*:}
  curl -s --max-time 8 "$G/api/dashboards/uid/$uid" 2>/dev/null | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    dash=d['dashboard']; meta=d.get('meta',{})
    print(f\"  {dash.get('title')}: panels={len(dash.get('panels',[]))} (期望 $expect)  provisioned={meta.get('provisioned')}  version={dash.get('version')}\")
except Exception as e:
    print('  取不到 uid=$uid:', e)
"
done

echo
echo '############ Grafana 日志中的 provision 报错 ############'
$K -n $NS logs deploy/rancher-monitoring-grafana -c grafana --tail=200 2>/dev/null \
  | grep -iE 'failed|error' | grep -iE 'dashboard|provision' | tail -8 || echo '  无'

kill $PF 2>/dev/null