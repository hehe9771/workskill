#!/bin/bash
K=/usr/bin/kubectl
PASS=$($K -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
ES="http://172.28.154.37:30200"

echo '=== 索引 ==='
curl -s -u "elastic:$PASS" "$ES/_cat/indices/app-logs-*?v&h=index,health,pri,rep,docs.count,store.size" 2>/dev/null
echo
echo '=== 文档抽样 ==='
curl -s -u "elastic:$PASS" "$ES/app-logs-*/_search?size=2&pretty" 2>/dev/null | head -50
echo
echo '=== ILM ==='
curl -s -u "elastic:$PASS" "$ES/app-logs-*/_ilm/explain?pretty" 2>/dev/null | head -30
echo
echo '=== 分片分配 ==='
curl -s -u "elastic:$PASS" "$ES/_cat/shards/app-logs-*?v&h=index,shard,prirep,state,node" 2>/dev/null