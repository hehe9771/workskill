#!/bin/bash
echo '=== 实例是否挂了 RAM 角色 ==='
ROLE=$(curl -s --max-time 3 http://100.100.100.200/latest/meta-data/ram/security-credentials/ 2>/dev/null)
echo "role: [${ROLE}]"
if [ -n "$ROLE" ]; then
  echo '--- STS 凭证 ---'
  curl -s --max-time 3 "http://100.100.100.200/latest/meta-data/ram/security-credentials/${ROLE}" 2>/dev/null | head -c 600
  echo
fi
echo
echo '=== 实例基础元数据 ==='
for k in instance-id region-id zone-id vpc-id vswitch-id; do
  echo -n "$k: "; curl -s --max-time 3 "http://100.100.100.200/latest/meta-data/$k" 2>/dev/null; echo
done
echo
echo '=== 是否装了 aliyun CLI / 有无 AK 环境变量 ==='
which aliyun 2>/dev/null || echo NO_ALIYUN
env | grep -iE 'ALIBABA|ALIYUN|ACCESS_KEY' | sed 's/=.*/=<hidden>/' || echo NO_AK_ENV
ls -la ~/.aliyun 2>/dev/null || echo NO_ALIYUN_CONF