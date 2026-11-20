#!/bin/bash
echo '=== Harbor 首页引用的资源 ==='
curl -s -H 'Host: harbor.juqinglan.com' http://127.0.0.1/ | grep -oE '(src|href)="[^"]+"' | head -6
echo
echo '=== 逐个取资源（状态码 + 大小） ==='
for u in $(curl -s -H 'Host: harbor.juqinglan.com' http://127.0.0.1/ | grep -oE 'src="[^"]+"' | sed 's/src="//;s/"//'); do
  case "$u" in
    http*) url="$u";;
    //*)   url="http:$u";;
    /*)    url="http://127.0.0.1$u";;
    *)     url="http://127.0.0.1/$u";;
  esac
  echo -n "  $u -> "
  curl -s -o /dev/null -w '%{http_code} %{size_download}B\n' -H 'Host: harbor.juqinglan.com' "$url"
done

echo
echo '=== Jenkins 登录页资源 ==='
curl -s -H 'Host: jenkins.juqinglan.com' http://127.0.0.1/login | grep -oE '(src|href)="[^"]+"' | head -6
echo '--- adoc/style 资源探测 ---'
for p in /static/ /adjuncts/ /css/style.css; do
  echo -n "  $p -> "
  curl -s -o /dev/null -w '%{http_code}\n' -H 'Host: jenkins.juqinglan.com' "http://127.0.0.1$p"
done

echo
echo '=== 通过真实域名（DNS）从本机访问 ==='
echo -n '  harbor.juqinglan.com -> '; curl -s -o /dev/null -w '%{http_code} (%{time_total}s)\n' --max-time 8 http://harbor.juqinglan.com/ 2>&1
echo -n '  jenkins.juqinglan.com/login -> '; curl -s -o /dev/null -w '%{http_code} (%{time_total}s)\n' --max-time 8 http://jenkins.juqinglan.com/login 2>&1