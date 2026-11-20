#!/usr/bin/env bash
# 在不修改镜像/不重启 Pod 的前提下，用 jattach + jcmd/JFR 采集 JVM 指标。
# 用法:
#   jvm_capture.sh <service> probe
#   jvm_capture.sh <service> heap
#   jvm_capture.sh <service> histo
#   jvm_capture.sh <service> thread
#   jvm_capture.sh <service> jfr-start [duration_seconds]
#   jvm_capture.sh <service> jfr-check
#   jvm_capture.sh <service> jfr-dump
#   jvm_capture.sh <service> jfr-stop
#   jvm_capture.sh <service> copy <remote_path>
#   jvm_capture.sh <service> cleanup
# 环境变量: NS=snowy-cloud KC=conf/kubeconfig-snowy.yaml JATTACH=tmp/jattach OUTDIR=tmp/jvm
set -euo pipefail
export MSYS2_ARG_CONV_EXCL='*'

NS=${NS:-snowy-cloud}
KC=${KC:-conf/kubeconfig-snowy.yaml}
JATTACH=${JATTACH:-tmp/jattach}
OUTDIR=${OUTDIR:-tmp/jvm}
SVC=${1:?service required}
ACTION=${2:?action required}
DURATION=${3:-14400}

[[ -f "$JATTACH" ]] || { echo "ERROR: jattach not found: $JATTACH" >&2; exit 2; }
mkdir -p "$OUTDIR"

POD=$(kubectl --kubeconfig "$KC" get pods -n "$NS" \
  -l "app.kubernetes.io/name=$SVC" -o jsonpath='{.items[0].metadata.name}')
[[ -n "$POD" ]] || { echo "ERROR: no pod for $SVC" >&2; exit 3; }

ensure_jattach() {
  if ! kubectl --kubeconfig "$KC" exec -n "$NS" "$POD" -c "$SVC" -- test -x /tmp/jattach >/dev/null 2>&1; then
    base64 -w0 "$JATTACH" | kubectl --kubeconfig "$KC" exec -i -n "$NS" "$POD" -c "$SVC" -- \
      sh -c 'base64 -d > /tmp/jattach && chmod +x /tmp/jattach'
  fi
}

jcmd_run() {
  kubectl --kubeconfig "$KC" exec -n "$NS" "$POD" -c "$SVC" -- /tmp/jattach 1 jcmd "$1"
}

case "$ACTION" in
  probe)      ensure_jattach; jcmd_run "VM.version" ;;
  heap)       ensure_jattach; jcmd_run "GC.heap_info" ;;
  histo)
    ensure_jattach
    TS=$(date +%Y%m%d-%H%M%S)
    jcmd_run "GC.class_histogram" > "$OUTDIR/$SVC-histo-$TS.txt"
    echo "saved $OUTDIR/$SVC-histo-$TS.txt"
    ;;
  thread)
    ensure_jattach
    TS=$(date +%Y%m%d-%H%M%S)
    jcmd_run "Thread.print" > "$OUTDIR/$SVC-thread-$TS.txt"
    echo "saved $OUTDIR/$SVC-thread-$TS.txt"
    ;;
  jfr-start)
    ensure_jattach
    jcmd_run "JFR.start name=lt-$SVC settings=profile maxsize=2g duration=${DURATION}s filename=/app/logs/lt-$SVC.jfr"
    ;;
  jfr-check)  ensure_jattach; jcmd_run "JFR.check name=lt-$SVC" ;;
  jfr-dump)
    ensure_jattach
    TS=$(date +%Y%m%d-%H%M%S)
    jcmd_run "JFR.dump name=lt-$SVC filename=/app/logs/lt-$SVC-dump-$TS.jfr"
    echo "remote: /app/logs/lt-$SVC-dump-$TS.jfr"
    ;;
  jfr-stop)   ensure_jattach; jcmd_run "JFR.stop name=lt-$SVC" ;;
  copy)
    REMOTE=${3:?remote path required}
    kubectl --kubeconfig "$KC" cp -c "$SVC" "$NS/$POD:$REMOTE" "$OUTDIR/"
    echo "copied $REMOTE -> $OUTDIR/"
    ;;
  cleanup)
    # 停止 recording（可能已自然结束，失败不阻断）
    kubectl --kubeconfig "$KC" exec -n "$NS" "$POD" -c "$SVC" -- /tmp/jattach 1 jcmd "JFR.stop name=lt-$SVC" >/dev/null 2>&1 || true
    # 删除明确的临时文件，不使用通配符
    kubectl --kubeconfig "$KC" exec -n "$NS" "$POD" -c "$SVC" -- rm -f /tmp/jattach
    kubectl --kubeconfig "$KC" exec -n "$NS" "$POD" -c "$SVC" -- rm -f "/app/logs/lt-$SVC.jfr"
    echo "cleaned $SVC"
    ;;
  *)
    echo "ERROR: unknown action $ACTION" >&2
    exit 4
    ;;
esac