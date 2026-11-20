#!/bin/bash
echo '=== 镜像元数据 ==='
docker inspect sonatype/nexus3:latest --format 'Labels={{json .Config.Labels}}
Created={{.Created}}
Env={{json .Config.Env}}' 2>&1

echo
echo '=== 镜像内 Nexus 版本 ==='
docker run --rm --entrypoint sh sonatype/nexus3:latest -c '
  ls /opt/sonatype/ 2>/dev/null
  cat /opt/sonatype/nexus/lib/nexus-bootstrap-*.jar 2>/dev/null | head -c 0
  ls /opt/sonatype/nexus/lib/ 2>/dev/null | grep -E "^nexus-(bootstrap|core)" | head -3
  find /opt/sonatype -maxdepth 3 -name "*.jar" 2>/dev/null | grep -E "nexus-bootstrap|nexus-core" | head -3
' 2>&1 | head -12

echo
echo '=== 所有 nexus 镜像 ==='
docker images --format '{{.Repository}}:{{.Tag}}  {{.ID}}  {{.CreatedSince}}' | grep -i nexus