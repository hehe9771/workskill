#!/bin/bash
K=/usr/bin/kubectl
NS=es
PASS=$($K -n $NS get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
ES="http://172.28.154.37:30200"
KB="http://172.28.154.37:30601"

echo '=== 集群信息 ==='
curl -s -u "elastic:$PASS" "$ES/?pretty" 2>/dev/null | head -14
echo
echo '=== 健康 ==='
curl -s -u "elastic:$PASS" "$ES/_cluster/health?pretty" 2>/dev/null | head -8
echo
echo '=== Kibana 状态 ==='
curl -s --max-time 15 "$KB/api/status" 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
print('  level:', d['status']['overall']['level'])
print('  summary:', d['status']['overall']['summary'])
" 2>/dev/null || echo '  解析失败'
echo
echo '=== Kibana 登录页 ==='
curl -s -o /dev/null -w '  GET /login -> %{http_code}\n' --max-time 10 "$KB/login"
echo
echo '=== 已存在的索引 ==='
curl -s -u "elastic:$PASS" "$ES/_cat/indices?v&h=index,health,pri,rep,docs.count,store.size" 2>/dev/null | head -10
echo
echo '=== 四个 NodePort ==='
$K -n $NS get svc -o custom-columns=NAME:.metadata.name,TYPE:.spec.type,PORTS:.spec.ports[*].nodePort 2>&1 | grep -E 'NodePort|NAME'
echo
echo '=== 节点内网 IP（SLB 后端用） ==='
$K get nodes -o jsonpath='{range .items[*]}{.status.addresses[?(@.type=="InternalIP")].address}{"\n"}{end}' 2>&1