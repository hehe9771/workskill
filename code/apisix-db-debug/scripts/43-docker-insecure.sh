#!/bin/bash
set -uo pipefail
BK=/root/daemon.json.bak-$(date +%Y%m%d-%H%M%S)
cp /etc/docker/daemon.json "$BK"
echo "备份: $BK"

python3 - <<'PY'
import json
p = '/etc/docker/daemon.json'
with open(p) as f:
    d = json.load(f)
regs = d.setdefault('insecure-registries', [])
for r in ('172.28.154.33:8088',):
    if r not in regs:
        regs.append(r)
with open(p, 'w') as f:
    json.dump(d, f, indent=2)
print(json.dumps(d, indent=2, ensure_ascii=False))
PY

echo
echo '=== 热加载 docker（SIGHUP，不重启容器） ==='
systemctl reload docker 2>&1 || kill -HUP "$(pidof dockerd)" 2>&1
sleep 4

echo
echo '=== 生效确认 ==='
docker info 2>/dev/null | grep -A4 'Insecure Registries'

echo
echo '=== 既有容器是否受影响（Rancher） ==='
docker ps --format '{{.Names}}\t{{.Status}}' | grep -E 'inspiring_sammet|nginx-web'

echo
echo '=== docker login 复测 ==='
echo 'Harbor@12345#' | docker login 172.28.154.33:8088 -u admin --password-stdin 2>&1 | tail -3

echo
echo '=== Harbor 容器状态 ==='
cd /upload/harbor && docker-compose ps --format 'table {{.Name}}\t{{.Status}}' 2>/dev/null