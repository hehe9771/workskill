#!/bin/bash
echo '=== 1. java 进程 ==='
ps -eo pid,ppid,etime,args | grep '[j]ava' || echo 'no java'
echo
echo '=== 2. 8000 端口归属 ==='
ss -lntp | grep ':8000' || echo '8000 未监听'
echo
echo '=== 3. /root/.jenkins 是否还在 ==='
ls -ld /root/.jenkins 2>&1
echo '=== 4. /data/.jenkins ==='
ls -A /data/.jenkins | head -6; echo "文件数=$(find /data/.jenkins -type f | wc -l)"
echo '=== 5. 留档目录 ==='
ls -ld /data/jenkins-old-home-* 2>&1; du -sm /data/jenkins-old-home-* 2>/dev/null
echo
echo '=== 6. jenkins.log 尾部 ==='
tail -25 /export/install/jenkins.log 2>&1