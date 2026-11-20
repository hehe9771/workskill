#!/bin/bash
echo '=== 包内 maven / docker 相关条目 ==='
7z l -ba /upload/all.7z 2>/dev/null | awk '{print $NF}' | grep -iE 'maven|docker' | grep -v '/' | sort -u
echo
echo '=== 已加载插件中 maven / docker 相关 ==='
python3 - <<'PY'
import json
d = json.load(open('/tmp/plugins.json'))
for p in d['plugins']:
    n = p['shortName']
    if 'maven' in n or 'docker' in n:
        print(f"  {n:32s} {p['version']} active={p['active']}")
PY
echo
echo '=== 日志插件告警 ==='
grep -iE 'Failed to load|requires Jenkins' /export/install/jenkins.log | tail -5 || echo '  无'