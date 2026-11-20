#!/bin/bash
PASS=$(/usr/bin/kubectl -n es get secret elastic-credentials -o jsonpath='{.data.password}' | base64 -d)
echo '--- 带认证 ---'
curl -s --max-time 15 -u "elastic:$PASS" http://172.28.154.37:30601/api/status | head -c 600; echo
echo '--- 无认证 http code ---'
curl -s -o /dev/null -w '%{http_code}\n' --max-time 10 http://172.28.154.37:30601/api/status