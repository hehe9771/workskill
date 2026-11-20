#!/bin/bash
NEXUS=http://127.0.0.1:18081
P='Nexus@2026#Adm1n'

echo '=== 尝试 internal UI 接口（含完整配置） ==='
curl -s -o /tmp/ui.json -w 'http=%{http_code}\n' -u "admin:$P" "$NEXUS/service/rest/internal/ui/repositories"
python3 - <<'PY'
import json
try:
    d=json.load(open('/tmp/ui.json'))
    for r in d:
        if r['name'].startswith('maven'):
            print(f"  {r['name']:16s} type={r['type']:7s} blob={r.get('blobStoreName','?')} "
                  f"write={r.get('writePolicy','?')} ver={r.get('versionPolicy','?')} "
                  f"remote={r.get('remoteUrl','-')} members={r.get('memberNames','-')}")
except Exception as e:
    print('  解析失败:', e)
PY

echo
echo '=== 从 nexus.log 查仓库创建记录 ==='
docker exec nexus3 sh -c 'grep -iE "created.*repository|maven-public|maven-releases" /nexus-data/log/nexus.log 2>/dev/null | tail -8' 2>&1

echo
echo '=== 当前时间 / 容器启动时间 ==='
date '+  现在: %Y-%m-%d %H:%M:%S'
docker inspect nexus3 --format '  容器启动: {{.State.StartedAt}}'