#!/bin/bash
echo '=== 1. 认证探测 ==='
for path in /api/json /pluginManager/api/json?depth=1; do
  echo -n "  -u admin:$path -> "
  curl -s -o /dev/null -w '%{http_code}\n' --max-time 8 -u 'admin:Harbor@12345#' "http://127.0.0.1:8000$path"
done
echo -n '  匿名 /api/json -> '
curl -s -o /dev/null -w '%{http_code}\n' --max-time 8 http://127.0.0.1:8000/api/json

echo
echo '=== 2. 用户与安全配置 ==='
ls /data/.jenkins/users/ 2>/dev/null
grep -oE '<useSecurity>[^<]*</useSecurity>|<securityRealm[^>]*class="[^"]*"' /data/.jenkins/config.xml 2>/dev/null | head -3
grep -oE '<authorizationStrategy[^>]*class="[^"]*"' /data/.jenkins/config.xml 2>/dev/null | head -2

echo
echo '=== 3. 插件文件核对 ==='
echo "  已安装 .jpi: $(ls /data/.jenkins/plugins/*.jpi 2>/dev/null | wc -l)"
echo "  disabled: $(ls /data/.jenkins/plugins/*.disabled 2>/dev/null | wc -l)"
echo "  暂存区: $(ls /data/jenkins-plugins-staging/*.jpi 2>/dev/null | wc -l)"
echo '  --- 差集（包里有、没装上的） ---'
comm -23 <(cd /data/jenkins-plugins-staging && ls *.jpi | sort) <(cd /data/.jenkins/plugins && ls *.jpi | sort) | head -10

echo
echo '=== 4. 启动日志里的插件信息 ==='
grep -iE 'plugin|已加载|Started Jenkins|Jenkins is fully up' /export/install/jenkins.log | tail -20

echo
echo '=== 5. 最后 30 行日志 ==='
tail -30 /export/install/jenkins.log