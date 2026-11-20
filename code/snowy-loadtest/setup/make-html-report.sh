#!/usr/bin/env bash
# 从已有 JTL 生成 HTML 报告（含 Active Threads Over Time 图）。
# 用法: make-html-report.sh <result.jtl> <output_dir>
set -euo pipefail
JMETER_HOME=${JMETER_HOME:-/opt/jmeter}
JTL=${1:?jtl required}
OUT=${2:?output dir required}
[[ -f "$JTL" ]] || { echo "ERROR: JTL not found: $JTL" >&2; exit 2; }
[[ -e "$OUT" ]] && { echo "ERROR: output exists: $OUT" >&2; exit 3; }
"$JMETER_HOME/bin/jmeter" -g "$JTL" -o "$OUT"
echo "HTML report: $OUT/index.html"