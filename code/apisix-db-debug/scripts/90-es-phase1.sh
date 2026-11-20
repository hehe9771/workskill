#!/bin/bash
set -uo pipefail
K=/usr/bin/kubectl
CERT_DIR=/export/install/es-cluster/certs
IMG=docker.elastic.co/elasticsearch/elasticsearch:7.17.3

echo '############ 1. 命名空间 ############'
$K get ns es >/dev/null 2>&1 && echo '  es 已存在' || { $K create namespace es && echo '  已创建'; }

echo
echo '############ 2. Helm 仓库 ############'
helm repo list 2>/dev/null | grep -q '^elastic' && echo '  elastic 仓库已存在' || helm repo add elastic https://helm.elastic.co
helm repo update elastic >/dev/null 2>&1
echo '  --- chart 版本核对 ---'
helm search repo elastic/elasticsearch --version 7.17.3 2>&1 | head -3
helm search repo elastic/kibana --version 7.17.3 2>&1 | head -3

echo
echo '############ 3. 生成证书（10 年） ############'
mkdir -p "$CERT_DIR"
if [ -f "$CERT_DIR/elastic-certificates.p12" ]; then
  echo '  证书已存在，跳过生成'
else
  echo '  拉取镜像...'
  docker pull "$IMG" >/tmp/es-pull.log 2>&1 && echo '  拉取完成' || { echo '  拉取失败'; tail -5 /tmp/es-pull.log; }
  docker run --rm --user root --entrypoint /bin/bash -v "$CERT_DIR":/certs "$IMG" -c "
    bin/elasticsearch-certutil ca --out /certs/elastic-stack-ca.p12 --pass '' --days 3650 &&
    bin/elasticsearch-certutil cert --name security-master --dns security-master \
      --ca /certs/elastic-stack-ca.p12 --pass '' --ca-pass '' \
      --out /certs/elastic-certificates.p12 --days 3650" 2>&1 | tail -5
fi
ls -l "$CERT_DIR"/*.p12 2>&1
echo '  --- 有效期 ---'
openssl pkcs12 -in "$CERT_DIR/elastic-certificates.p12" -nodes -passin pass:'' 2>/dev/null | openssl x509 -noout -dates 2>&1

echo
echo '############ 4. 创建 Secret ############'
$K -n es delete secret elastic-certificates elastic-credentials --ignore-not-found >/dev/null 2>&1
$K -n es create secret generic elastic-certificates --from-file=elastic-certificates.p12="$CERT_DIR/elastic-certificates.p12" 2>&1
$K -n es create secret generic elastic-credentials --from-literal=username=elastic --from-literal='password=elasticX@1S*2331#94610' 2>&1
echo '  --- 核对 ---'
$K -n es get secret 2>&1