#!/bin/bash
K=/usr/bin/kubectl
PV=nas-87b2a87d-7f16-4ccf-868a-836a01d048b8
NEW=002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com
cat > /tmp/pv-test.json <<'EOF'
[{"op":"replace","path":"/spec/csi/volumeAttributes/server","value":"002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com"}]
EOF
echo '=== dry-run 改 server ==='
$K patch pv $PV --type=json --patch-file /tmp/pv-test.json --dry-run=server 2>&1 | head -5
echo
echo '=== 当前 server ==='
$K get pv $PV -o jsonpath='{.spec.csi.volumeAttributes.server}{"\n"}'