#!/bin/bash
K=/usr/bin/kubectl
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
echo '=== ES Pod ==='
$K -n es get pods -o wide 2>&1
echo
echo '=== PVC ==='
$K -n es get pvc 2>&1 | awk '{print $1,$2,$4,$6}'
echo
echo '=== 集群健康 ==='
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/_cluster/health?pretty' 2>/dev/null | head -9
echo
echo '=== 节点 ==='
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/_cat/nodes?v&h=name,node.role,master' 2>/dev/null
echo
echo '=== Fluentd Pod ==='
$K -n kube-logging get pods -o wide 2>&1
echo
echo '=== 真实错误检查 ==='
$K -n kube-logging logs -l app=fluentd --tail=100 2>&1 | grep -iE '\[error\]|failed to (connect|send|bulk)' | head -5 || echo '  无'
echo
echo '=== 索引与 ILM ==='
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/_cat/indices/app-logs-*?v&h=index,health,docs.count,store.size' 2>/dev/null
curl -s -u "elastic:$PASS" 'http://172.28.154.37:30200/app-logs-*/_ilm/explain' 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for k,v in d['indices'].items():
    print(f'  {k}: managed={v[\"managed\"]} policy={v[\"policy\"]} phase={v[\"phase\"]}')
" 2>/dev/null