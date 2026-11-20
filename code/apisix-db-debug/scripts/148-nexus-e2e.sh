#!/bin/bash
P='Nexus@2026#Adm1n'
BASE=http://repo.juqinglan.com
AUTH="admin:$P"

echo '############ 1. 上传测试构件到 maven-releases ############'
echo 'dummy jar for nexus smoke test' > /tmp/demo-1.0.jar
CODE=$(curl -s -o /tmp/up.out -w '%{http_code}' -u "$AUTH" \
  --upload-file /tmp/demo-1.0.jar \
  -H 'Content-Type: application/octet-stream' \
  "$BASE/repository/maven-releases/com/test/demo/1.0/demo-1.0.jar")
echo "  PUT -> http=$CODE"

echo
echo '############ 2. 通过 group 仓库下载 ############'
CODE=$(curl -s -o /tmp/dl.jar -w '%{http_code}' -u "$AUTH" \
  "$BASE/repository/maven-public/com/test/demo/1.0/demo-1.0.jar")
echo "  GET maven-public -> http=$CODE  size=$(stat -c%s /tmp/dl.jar 2>/dev/null)"
echo "  内容: $(cat /tmp/dl.jar 2>/dev/null)"

echo
echo '############ 3. 代理仓库（从中央仓库拉取真实构件） ############'
CODE=$(curl -s -o /tmp/slf4j.pom -w '%{http_code}' -u "$AUTH" \
  "$BASE/repository/maven-central/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.pom")
echo "  GET maven-central -> http=$CODE  size=$(stat -c%s /tmp/slf4j.pom 2>/dev/null)"
head -3 /tmp/slf4j.pom 2>/dev/null

echo
echo '############ 4. 匿名访问应被拒绝 ############'
curl -s -o /dev/null -w '  无认证 GET -> %{http_code}（期望 401）\n' \
  "$BASE/repository/maven-public/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.pom"

echo
echo '############ 5. 清理测试构件 ############'
CODE=$(curl -s -o /dev/null -w '%{http_code}' -u "$AUTH" -X DELETE \
  "$BASE/repository/maven-releases/com/test/demo/1.0/demo-1.0.jar")
echo "  DELETE -> http=$CODE"

echo
echo '############ 6. 组件统计 ############'
curl -s -u "$AUTH" "$BASE/service/rest/v1/search/assets?repository=maven-central" 2>/dev/null \
  | python3 -c "
import sys,json
try:
    d=json.load(sys.stdin); print('  maven-central 已缓存组件数:', len(d.get('items',[])))
except Exception as e: print('  n/a')
"