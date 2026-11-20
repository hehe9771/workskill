#!/bin/bash
P='Nexus@2026#Adm1n'
N=http://127.0.0.1:18081
echo -n '删除 maven-blob -> '
curl -s -o /dev/null -w '%{http_code}\n' -u "admin:$P" -X DELETE "$N/service/rest/v1/blobstores/maven-blob"
echo '--- 剩余 blob store ---'
curl -s -u "admin:$P" "$N/service/rest/v1/blobstores" | python3 -c "
import sys, json
for b in json.load(sys.stdin):
    print('  ', b['name'], 'blobCount=', b['blobCount'])
"
echo '--- 容器 ---'
docker ps --filter name=nexus3 --format '{{.Names}}  {{.Status}}  {{.Ports}}'
echo '--- 数据目录 ---'
du -sh /data/nexus/data 2>/dev/null