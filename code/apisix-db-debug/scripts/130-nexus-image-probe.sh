#!/bin/bash
echo '=== 现有镜像中是否已有 nexus ==='
docker images | grep -i nexus || echo '  无'

echo
echo '=== 逐个测试镜像源（每个 60s 超时） ==='
try() {
  local img="$1"
  echo -n "  $img -> "
  if timeout 90 docker pull "$img" >/tmp/pull.log 2>&1; then
    echo 'OK'
    return 0
  else
    echo "FAIL ($(tail -1 /tmp/pull.log | cut -c1-80))"
    return 1
  fi
}
for img in \
  "docker.m.daocloud.io/sonatype/nexus3:3.58.0" \
  "dockerproxy.net/sonatype/nexus3:3.58.0" \
  "hub.rat.dev/sonatype/nexus3:3.58.0" \
  "registry.cn-hangzhou.aliyuncs.com/library/nexus3:3.58.0" ; do
  try "$img" && break
done

echo
echo '=== 最终镜像列表 ==='
docker images | grep -i nexus || echo '  仍然没有'