#!/bin/bash
echo '=== 1. 顶层条目（前 40） ==='
7z l -ba /upload/all.7z 2>/dev/null | awk '{print $NF}' | awk -F/ 'NF>0{print $1}' | sort -u | head -40
echo '--- 顶层条目总数 ---'
7z l -ba /upload/all.7z 2>/dev/null | awk '{print $NF}' | awk -F/ 'NF>0{print $1}' | sort -u | wc -l

echo
echo '=== 2. 是否已包含 .jpi / .hpi 文件 ==='
7z l -ba /upload/all.7z 2>/dev/null | grep -cE '\.(jpi|hpi)$' || true
7z l -ba /upload/all.7z 2>/dev/null | grep -E '\.(jpi|hpi)$' | head -5

echo
echo '=== 3. 打包工具 ==='
for t in zip jar python3; do command -v $t >/dev/null 2>&1 && echo "  $t: $(command -v $t)" || echo "  $t: 缺失"; done

echo
echo '=== 4. Jenkins 版本 ==='
P=$(ss -lntp | sed -n 's/.*:8000 .*pid=\([0-9]*\).*/\1/p' | head -1)
echo "  PID=$P"
grep -oE 'Jenkins ver\. [0-9.]+|jenkins-war-[0-9.]+' /export/install/jenkins.log 2>/dev/null | tail -2
curl -s --max-time 5 http://127.0.0.1:8000/login 2>/dev/null | grep -oE 'Jenkins [0-9.]+' | head -2

echo
echo '=== 5. 现有 plugins 目录 ==='
ls -la /data/.jenkins/plugins 2>&1 | head -10

echo
echo '=== 6. 抽样：ace-editor 目录内容 ==='
7z l -ba /upload/all.7z 2>/dev/null | grep -E '^\s*[0-9]{4}-' | grep 'ace-editor/' | head -8