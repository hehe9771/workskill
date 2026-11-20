#!/usr/bin/env bash
# 用法: run-test.sh <jmx> <outdir> <total_vus> [额外 -J/-G 参数...]
# 分布式 3 引擎：每引擎线程 = ceil(total/ENGINES)；总并发 = 每引擎 × ENGINES
# 注意：分布式模式下 -J 属性不会下发远端引擎，本脚本自动将 -Jxxx=yyy 同时注入 -Gxxx=yyy
set -euo pipefail
JMETER_HOME=${JMETER_HOME:-/opt/jmeter}
JMETER_BIN="$JMETER_HOME/bin/jmeter"
JMX=${1:?jmx required}
OUT=${2:?outdir required}
TOTAL=${3:?total_vus required}
shift 3
ENGINES=${ENGINES:-3}
REMOTE_HOSTS=${REMOTE_HOSTS:-}
REMOTE_ARGS=(-r)
if [[ -n "$REMOTE_HOSTS" ]]; then
    REMOTE_ARGS=(-R "$REMOTE_HOSTS")
    HOSTS=$(awk -F, '{print NF}' <<< "$REMOTE_HOSTS")
    if [[ "$HOSTS" != "$ENGINES" ]]; then
        echo "WARN: REMOTE_HOSTS has $HOSTS hosts but ENGINES=$ENGINES" >&2
    fi
fi
[[ "$TOTAL" =~ ^[1-9][0-9]*$ ]] || { echo "ERROR: total_vus must be a positive integer" >&2; exit 2; }
PER=$(((TOTAL + ENGINES - 1) / ENGINES))
DATA_DIR=""
ARGS=()
for a in "$@"; do
    case "$a" in
        -Jthreads=*|-Gthreads=*) echo "ERROR: do not override threads; use total_vus argument" >&2; exit 2 ;;
        -Jdata_dir=*) DATA_DIR=${a#-Jdata_dir=} ;;
        -Gdata_dir=*) DATA_DIR=${a#-Gdata_dir=} ;;
    esac
    if [[ "$a" == -J*=* ]]; then ARGS+=("-G${a#-J}"); fi
    ARGS+=("$a")
done
if [[ -n "$DATA_DIR" ]]; then
    ACC="$DATA_DIR/accounts.csv"
    [[ -f "$ACC" ]] || { echo "ERROR: accounts.csv not found: $ACC" >&2; exit 3; }
    N=$(grep -cve '^[[:space:]]*$' -e '^[[:space:]]*#' "$ACC" || true)
    NEED=$((PER * ENGINES))
    if (( N < NEED )); then
        echo "WARN: accounts.csv lines=$N < per_engine*engines=$NEED; accounts will repeat" >&2
    fi
fi
mkdir -p "$OUT"
if [[ -e "$OUT/result.jtl" ]]; then echo "ERROR: $OUT/result.jtl already exists; choose a new outdir" >&2; exit 4; fi
REPORT=${REPORT:-0}
REPORT_ARGS=()
if [[ "$REPORT" == "1" ]]; then REPORT_ARGS=(-e -o "$OUT/html"); fi
echo "total_vus=$TOTAL per_engine=$PER engines=$ENGINES remote=${REMOTE_HOSTS:-all} report=$REPORT"
JVM_ARGS="${JVM_ARGS:--Xms4g -Xmx4g -XX:+UseG1GC}" "$JMETER_BIN" -n \
    -t "$JMX" -l "$OUT/result.jtl" -j "$OUT/master.log" ${REMOTE_ARGS[@]+"${REMOTE_ARGS[@]}"} ${REPORT_ARGS[@]+"${REPORT_ARGS[@]}"} \
    -Jthreads="$PER" -Gthreads="$PER" ${ARGS[@]+"${ARGS[@]}"}