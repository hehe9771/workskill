#!/bin/bash
NEXUS=http://127.0.0.1:18081
P='Nexus@2026#Adm1n'
echo '=== 列表接口返回的 maven-releases 完整对象 ==='
curl -s -u "admin:$P" "$NEXUS/service/rest/v1/repositories" 2>/dev/null | python3 -c "
import sys,json
d=json.load(sys.stdin)
for r in d:
    if r['name']=='maven-releases':
        print(json.dumps(r, indent=2, ensure_ascii=False))
"
echo
echo '=== blob store 目录 ==='
ls -l /data/nexus/data/blobs/ 2>&1
echo
echo '=== blob store 列表 ==='
curl -s -u "admin:$P" "$NEXUS/service/rest/v1/blobstores" 2>/dev/null | python3 -c "
import sys,json
for b in json.load(sys.stdin):
    print('  ', b['name'], 'blobCount=', b['blobCount'], 'size=', b['totalSizeInBytes'])
"