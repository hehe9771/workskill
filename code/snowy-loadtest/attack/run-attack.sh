#!/usr/bin/env bash
# attack/run-attack.sh — 多引擎分发（v2：controller/agent 分层）
#
# 职责变小了：只做「把代码推到各引擎 + 在本机起 controller」。
# 目标、热点 path、分级、预算、窗口、agent 清单全在 conf/init.json 里，
# controller 自己通过 SSH 拉起远端 agent，不再由 shell 拼命令行。
#
# 用法:
#   ./run-attack.sh start [--profile ramp]        # 起一次 run（前台，Ctrl-C 停）
#   ./run-attack.sh start --profile smoke --dry-run
#   ./run-attack.sh stop [RUN_DIR]                # 写哨兵：秒级停，不靠 pkill
#   ./run-attack.sh status [RUN_DIR]
#   ./run-attack.sh push                          # 只做代码分发
#
# 环境变量:
#   REMOTE_HOSTS=h1,h2,h3      init.json 里 kind=ssh 的 agent 必须与之一致
#   REMOTE_USER=root  REMOTE_PASS=***  SSH_KEY=~/.ssh/id_rsa
#   REMOTE_DIR=/opt/snowy-attack   PY=python3   LOCAL_PY=本机解释器
#   INIT=conf/init.json   OUT=out
set -uo pipefail

HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(dirname "$HERE")
PY=${PY:-python3}
LOCAL_PY=${LOCAL_PY:-$PY}
REMOTE_PY=${REMOTE_PY:-$ROOT/tools/remote.py}
[[ -f "$REMOTE_PY" ]] || REMOTE_PY="$HERE/tools/remote.py"

REMOTE_HOSTS=${REMOTE_HOSTS:-}
REMOTE_USER=${REMOTE_USER:-root}
REMOTE_DIR=${REMOTE_DIR:-/opt/snowy-attack}
INIT=${INIT:-conf/init.json}
OUT=${OUT:-out}
RUN_ID=${RUN_ID:-$(date +%Y%m%d-%H%M%S)}
RUN_DIR="$OUT/cluster-$RUN_ID"

rsh() { "$LOCAL_PY" "$REMOTE_PY" "$1" "$REMOTE_USER" "$2"; }

hosts_list() {
  if [[ -z "$REMOTE_HOSTS" ]]; then
    echo ""
  else
    tr ',' ' ' <<< "$REMOTE_HOSTS"
  fi
}

cmd_push() {
  local hosts tgz
  hosts=$(hosts_list)
  if [[ -z "$hosts" ]]; then
    echo "WARN: REMOTE_HOSTS 为空，跳过代码分发（本地单机模式）" >&2
    return 0
  fi
  tgz=/tmp/snowy-attack-$RUN_ID.tgz
  tar czf "$tgz" -C "$HERE" --exclude out --exclude __pycache__ .
  for h in $hosts; do
    echo "[push] $h"
    "$LOCAL_PY" "$REMOTE_PY" --put "$h" "$REMOTE_USER" "$tgz" "/tmp/$(basename "$tgz")" >/dev/null \
      && rsh "$h" "mkdir -p $REMOTE_DIR && tar xzf /tmp/$(basename "$tgz") -C $REMOTE_DIR && \
                   ls $REMOTE_DIR/agent.py $REMOTE_DIR/$INIT >/dev/null && echo OK"
  done
}

cmd_start() {
  local extra="$*"
  cmd_push || { echo "ERROR: 代码分发失败" >&2; return 3; }
  mkdir -p "$OUT"
  echo "run_id=$RUN_ID init=$INIT out=$RUN_DIR extra=[$extra]"
  # controller 在本机前台跑：它的日志就是这次 run 的日志
  exec "$LOCAL_PY" "$HERE/controller.py" --init "$INIT" --i-own-target \
       --out "$RUN_DIR" $extra
}

cmd_status() {
  local dir=${1:-$RUN_DIR}
  echo "=== $dir ==="
  ls -1 "$dir" 2>/dev/null | head -20
  [[ -f "$dir/state.json" ]] && { echo "--- state ---"; tail -c 1200 "$dir/state.json"; }
  [[ -f "$dir/events.jsonl" ]] && { echo "--- last events ---"; tail -5 "$dir/events.jsonl"; }
}

cmd_stop() {
  local dir=${1:-$RUN_DIR}
  mkdir -p "$dir"
  : > "$dir/STOP"
  echo "[stop] 已写 $dir/STOP（controller 每秒检查，秒级生效）"
  for h in $(hosts_list); do
    rsh "$h" "touch /var/run/snowy-attack.stop" >/dev/null 2>&1 && echo "[stop] $h 哨兵已写"
  done
}

case "${1:-}" in
  start) shift; cmd_start "$@" ;;
  push) cmd_push ;;
  status) shift; cmd_status "$@" ;;
  stop) shift; cmd_stop "$@" ;;
  *) sed -n '2,22p' "$0"; exit 2 ;;
esac