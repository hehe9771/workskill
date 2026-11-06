#!/usr/bin/env bash
# Task 1.2: 安装 JMeter 5.6.3（阿里云 apache 镜像；幂等）
set -uo pipefail

URL="https://mirrors.aliyun.com/apache/jmeter/binaries/apache-jmeter-5.6.3.tgz"
STAMP="/opt/jmeter/.installed-5.6.3"

echo "== jmeter install start: $(date) =="

if [ -f "$STAMP" ] && [ -x /opt/jmeter/bin/jmeter ]; then
    echo "already installed, skip"
else
    echo "downloading $URL"
    curl -fL --retry 2 -o /tmp/apache-jmeter-5.6.3.tgz "$URL"
    echo "download done: $(ls -lh /tmp/apache-jmeter-5.6.3.tgz | awk '{print $5}')"
    tar -xzf /tmp/apache-jmeter-5.6.3.tgz -C /opt
    ln -sfn /opt/apache-jmeter-5.6.3 /opt/jmeter
    touch "$STAMP"
    rm -f /tmp/apache-jmeter-5.6.3.tgz
fi

cat > /etc/profile.d/jmeter.sh <<'EOF'
export JMETER_HOME=/opt/jmeter
export PATH=$JMETER_HOME/bin:$PATH
EOF

echo "== verify =="
/opt/jmeter/bin/jmeter -v 2>&1 | head -6
echo "== jmeter install done: $(date) =="