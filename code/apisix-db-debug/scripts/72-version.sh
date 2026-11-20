#!/bin/bash
echo '=== Jenkins war 版本 ==='
unzip -p /export/install/jenkins.war META-INF/MANIFEST.MF 2>/dev/null | grep -iE 'Implementation-Version|Jenkins-Version' | head -3
echo '=== Java 版本 ==='
java -version 2>&1 | head -3
echo
echo '=== 当前运行中的 Jenkins 版本（日志） ==='
grep -oE 'Jenkins version [0-9.]+|Jenkins [0-9]+\.[0-9]+' /export/install/jenkins.log 2>/dev/null | tail -3
grep -oE 'hudson.util.VersionNumber|Started Jenkins [0-9.]+' /export/install/jenkins.log 2>/dev/null | tail -2
ls -lh /export/install/jenkins.war