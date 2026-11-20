#!/bin/bash
HOST=172.28.154.33:8088
USER=admin
PASS='Harbor@12345#'

SRC=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep -E '^(busybox|alpine)(:.*)?$' | head -1)
[ -z "$SRC" ] && SRC=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep -E 'goharbor/prepare' | head -1)
echo "测试用源镜像: $SRC"

docker tag "$SRC" "$HOST/library/smoke-test:1.0"
echo '=== push ==='
docker push "$HOST/library/smoke-test:1.0" 2>&1 | tail -6

echo
echo '=== API 核验 ==='
curl -s -u "$USER:$PASS" "http://$HOST/api/v2.0/projects/library/repositories/smoke-test/artifacts" \
  | head -c 400; echo

echo
echo '=== 清理测试镜像 ==='
curl -s -o /dev/null -w 'delete repo -> HTTP %{http_code}\n' -u "$USER:$PASS" -X DELETE \
  "http://$HOST/api/v2.0/projects/library/repositories/smoke-test"
docker rmi "$HOST/library/smoke-test:1.0" >/dev/null 2>&1
echo done