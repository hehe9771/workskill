#!/usr/bin/env bash
# Task 1.1 基线：时区/chrony/limits/sysctl/JDK17（幂等，可重复执行）
set -uo pipefail

echo "== timezone =="
timedatectl set-timezone Asia/Shanghai 2>/dev/null || true
systemctl enable --now chronyd >/dev/null 2>&1 || true
chronyc -a makestep >/dev/null 2>&1 || true
timedatectl | grep 'Time zone' || true

echo "== limits =="
cat > /etc/security/limits.d/jmeter.conf <<'EOF'
* soft nofile 65535
* hard nofile 65535
EOF

echo "== sysctl =="
cat > /etc/sysctl.d/99-jmeter.conf <<'EOF'
net.ipv4.ip_local_port_range = 10240 65000
net.ipv4.tcp_tw_reuse = 1
net.core.somaxconn = 65535
EOF
sysctl --system >/dev/null
sysctl net.ipv4.ip_local_port_range net.ipv4.tcp_tw_reuse net.core.somaxconn

echo "== java =="
if command -v java >/dev/null 2>&1; then
    echo "existing java: $(java -version 2>&1 | head -1)"
else
    FILE=""
    LIST=$(curl -s -m 25 "https://mirrors.tuna.tsinghua.edu.cn/Adoptium/17/jdk/x64/linux/" || true)
    FILE=$(echo "$LIST" | grep -oE 'OpenJDK17U-jdk_x64_linux_hotspot_[A-Za-z0-9._]+\.tar\.gz' | sort -u | tail -1 || true)
    if [ -n "$FILE" ]; then
        echo "downloading from TUNA: $FILE"
        if curl -fLo /tmp/jdk17.tgz "https://mirrors.tuna.tsinghua.edu.cn/Adoptium/17/jdk/x64/linux/${FILE}"; then
            mkdir -p /opt/jdk17
            tar -xzf /tmp/jdk17.tgz -C /opt/jdk17 --strip-components=1
            cat > /etc/profile.d/jdk17.sh <<'EOF'
export JAVA_HOME=/opt/jdk17
export PATH=$JAVA_HOME/bin:$PATH
EOF
            export JAVA_HOME=/opt/jdk17
            export PATH=/opt/jdk17/bin:$PATH
        else
            echo "WARN: TUNA download failed, fallback to yum java-11"
            yum install -y java-11-openjdk-devel
        fi
    else
        echo "WARN: TUNA listing unavailable, fallback to yum java-11"
        yum install -y java-11-openjdk-devel
    fi
fi

echo "== verify =="
java -version 2>&1 | head -2 || true
echo "== done =="