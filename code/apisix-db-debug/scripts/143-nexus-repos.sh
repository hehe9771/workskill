#!/bin/bash
set -uo pipefail
NEXUS=http://127.0.0.1:18081
P='Nexus@2026#Adm1n'

code() { curl -s -o /tmp/nx.out -w '%{http_code}' -u "admin:$P" "$@"; }

echo '############ 1. 关闭匿名访问 ############'
echo -n '  http='
code -H 'Content-Type: application/json' -X PUT "$NEXUS/service/rest/v1/security/anonymous" \
  -d '{"enabled":false,"userId":"anonymous","realmName":"NexusAuthorizingRealm"}'
echo "  $(head -c 120 /tmp/nx.out 2>/dev/null)"

echo
echo '############ 2. Blob Store ############'
echo -n '  http='
code -H 'Content-Type: application/json' -X POST "$NEXUS/service/rest/v1/blobstores/file" \
  -d '{"name":"maven-blob","path":"maven-blob"}'
echo "  $(head -c 120 /tmp/nx.out 2>/dev/null)"

echo
echo '############ 3. 仓库 ############'
mk() {
  local name="$1" body="$2"
  echo -n "  $name -> http="
  code -H 'Content-Type: application/json' -X POST "$NEXUS/service/rest/v1/repositories" -d "$body"
  echo "  $(head -c 100 /tmp/nx.out 2>/dev/null)"
}

mk maven-releases '{
  "name":"maven-releases","format":"maven2","type":"hosted","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true,"writePolicy":"ALLOW_ONCE"},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"}
}'

mk maven-snapshots '{
  "name":"maven-snapshots","format":"maven2","type":"hosted","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true,"writePolicy":"ALLOW"},
  "maven":{"versionPolicy":"SNAPSHOT","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"}
}'

mk maven-central '{
  "name":"maven-central","format":"maven2","type":"proxy","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true},
  "proxy":{"remoteUrl":"https://repo1.maven.org/maven2/","contentMaxAge":1440,"metadataMaxAge":1440},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"STRICT","contentDisposition":"ATTACHMENT"},
  "negativeCache":{"enabled":true,"timeToLive":1440},
  "httpClient":{"blocked":false,"autoBlock":true,"connection":{"retries":0,"userAgentSuffix":"","timeout":60,"enableCircularRedirects":false,"enableCookies":false}}
}'

mk maven-public '{
  "name":"maven-public","format":"maven2","type":"group","online":true,
  "storage":{"blobStoreName":"maven-blob","strictContentTypeValidation":true},
  "group":{"memberNames":["maven-releases","maven-snapshots","maven-central"]}
}'

echo
echo '############ 4. 仓库清单 ############'
curl -s -u "admin:$P" "$NEXUS/service/rest/v1/repositories" 2>/dev/null \
  | python3 -c "
import sys,json
try:
    for r in json.load(sys.stdin):
        print(f\"  {r['name']:18s} {r['format']:8s} {r['type']:8s} {r['url']}\")
except Exception as e:
    print('  解析失败:', e)
"
echo
echo '############ 5. Blob Store 清单 ############'
curl -s -u "admin:$P" "$NEXUS/service/rest/v1/blobstores" 2>/dev/null | head -c 400; echo