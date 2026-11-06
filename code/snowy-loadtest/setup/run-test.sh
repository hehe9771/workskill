#!/usr/bin/env bash
# 用法: run-test.sh <jmx> <outdir> <total_vus> [额外 -J 参数...]
# 分布式 3 引擎：每引擎线程 = ceil(total/3)，实际总并发 = 每引擎 × 3
set -euo pipefail
JMX=${1:?jmx required}
OUT=${2:?outdir required}
TOTAL=${3:?total_vus required}
shift 3
ENGINES=3
PER=$(((TOTAL + ENGINES - 1) / ENGINES))
mkdir -p "$OUT"
echo "total_vus=$TOTAL per_engine=$PER engines=$ENGINES"
JVM_ARGS="${JVM_ARGS:--Xms4g -Xmx4g -XX:+UseG1GC}" /opt/jmeter/bin/jmeter -n \
    -t "$JMX" -l "$OUT/result.jtl" -j "$OUT/master.log" -r -e -o "$OUT/html" \
    -Jthreads="$PER" "$@"