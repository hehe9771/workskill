#!/bin/bash
NEXUS=http://127.0.0.1:18081
P='Nexus@2026#Adm1n'
for r in maven-releases maven-snapshots maven-central maven-public; do
  echo "=== $r ==="
  curl -s -u "admin:$P" "$NEXUS/service/rest/v1/repositories/$r" 2>/dev/null | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin)
    print('  type      :', d.get('type'))
    print('  blobStore :', d.get('storage',{}).get('blobStoreName'))
    print('  writePol  :', d.get('storage',{}).get('writePolicy'))
    print('  versionPol:', d.get('maven',{}).get('versionPolicy'))
    if d.get('type')=='proxy': print('  remoteUrl :', d.get('proxy',{}).get('remoteUrl'))
    if d.get('type')=='group': print('  members   :', d.get('group',{}).get('memberNames'))
except Exception as e:
    print('  解析失败:', e)
"
done