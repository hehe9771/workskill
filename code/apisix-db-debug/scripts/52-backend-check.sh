#!/bin/bash
echo '=== Jenkins 根路径响应 ==='
curl -sI --max-time 8 http://127.0.0.1:8000/ | head -6
echo '--- /login ---'
curl -sI --max-time 8 http://127.0.0.1:8000/login | head -6
echo '--- body 片段 ---'
curl -s --max-time 8 http://127.0.0.1:8000/ | head -c 400; echo
echo '--- 用内网 IP 访问 ---'
curl -s -o /dev/null -w '172.28.154.33:8000 -> %{http_code}\n' --max-time 8 http://172.28.154.33:8000/

echo
echo '=== Jenkins 是否还在初始化 ==='
tail -20 /export/install/nohup.out 2>/dev/null || tail -20 /root/nohup.out 2>/dev/null

echo
echo '=== nginx 容器内能否访问后端 ==='
docker exec nginx-web sh -c 'wget -q -O /dev/null --timeout=5 http://172.28.154.33:8088/ && echo "harbor backend OK" || echo "harbor backend FAIL"'
docker exec nginx-web sh -c 'wget -q -O /dev/null --timeout=5 http://172.28.154.33:8000/ && echo "jenkins backend OK" || echo "jenkins backend FAIL"'