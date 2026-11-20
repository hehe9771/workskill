#!/bin/bash
set -uo pipefail
NEXUS=http://127.0.0.1:18081
NEWPASS='Nexus@2026#Adm1n'

INITPASS=$(docker exec nexus3 cat /nexus-data/admin.password 2>/dev/null | tr -d '\r\n')
echo "初始密码长度: ${#INITPASS}"

echo
echo '############ 1. 修改 admin 密码 ############'
CODE=$(curl -s -o /tmp/r1 -w '%{http_code}' -u "admin:$INITPASS" \
  -H 'Content-Type: application/json' -X PUT \
  "$NEXUS/service/rest/v1/security/users/admin/change-password" \
  -d "{\"password\":\"$NEWPASS\"}")
echo "  http=$CODE  body=$(head -c 120 /tmp/r1)"

echo
echo '############ 2. 验证新密码 ############'
CODE=$(curl -s -o /tmp/r2 -w '%{http_code}' -u "admin:$NEWPASS" "$NEXUS/service/rest/v1/status")
echo "  status http=$CODE  body=$(head -c 60 /tmp/r2)"

echo
echo '############ 3. 关闭匿名访问 ############'
CODE=$(curl -s -o /tmp/r3 -w '%{http_code}' -u "admin:$NEWPASS" \
  -H 'Content-Type: application/json' -X PUT \
  "$NEXUS/service/rest/v1/security/anonymous" \
  -d '{"enabled":false,"userId":"anonymous","realmName":"NexusAuthorizingRealm"}')
echo "  http=$CODE  body=$(head -c 120 /tmp/r3)"

echo
echo '############ 4. 创建 Blob Store ############'
CODE=$(curl -s -o /tmp/r4 -w '%{http_code}' -u "admin:$NEWPASS" \
  -H 'Content-Type: application/json' -X POST \
  "$NEXUS/service/rest/v1/blobstores/file" \
  -d '{"name":"maven-blob","path":"maven-blob"}')
echo "  http=$CODE  body=$(head -c 120 /tmp/r4)"

echo
echo '############ 5. 创建仓库 ############'
mk() {
  local name="$1" desc="$2" body="$3"
  local code
  code=$(curl -s -o /tmp/rk -w '%{http_code}' -u "admin:$NEWPASS" \
    -H 'Content-Type: application/json' -X POST \
    "$NEXUS/service/rest/v1/repositories" -d "$body")
  echo "  $name ($desc) -> http=$code $(head -c 80 /tmp/rk)"
}

mk "maven-releases" "hosted 发布" '{
  "name":"maven-releases","format":"maven2","type":"hosted","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true,"writePolicy":"ALLOW_ONCE"},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"}
}'

mk "maven-snapshots" "hosted 快照" '{
  "name":"maven-snapshots","format":"maven2","type":"hosted","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true,"writePolicy":"ALLOW"},
  "maven":{"versionPolicy":"SNAPSHOT","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"}
}'

mk "maven-central" "proxy 中央仓库" '{
  "name":"maven-central","format":"maven2","type":"proxy","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true},
  "proxy":{"remoteUrl":"https://repo1.maven.org/maven2/","contentMaxAge":1440,"metadataMaxAge":1440},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"},
  "negativeCache":{"enabled":true,"timeToLive":1440},
  "httpClient":{"blocked":false,"autoBlock":true,"connection":{"retries":0,"userAgentSuffix":"","timeout":60,"enableCircularRedirects":false,"enableCookies":false}}
}'

mk "maven-public" "group 聚合" '{
  "name":"maven-public","format":"maven2","type":"group","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true},
  "group":{"memberNames":["maven-releases","maven-snapshots","maven-central"]}
}'

echo
echo '############ 6. 仓库清单 ############'
curl -s -u "admin:$NEWPASS" "$NEXUS/service/rest/v1/repositories" 2>/dev/null \
  | python3 -c "
import sys,json
try:
    for r in json.load(sys.stdin):
        print(f\"  {r['name']:18s} {r['format']:8s} {r['type']:8s} url={r['url']}\")
except Exception as e:
    print('  解析失败', e)
"