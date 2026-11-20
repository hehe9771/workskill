#!/usr/bin/env bash
# 启动/停止 3 个本地 JMeter server JVM（端口 1099/1098/1097，数据口 60000~60002）
set -uo pipefail
JMETER_HOME=${JMETER_HOME:-/opt/jmeter}
SERVER_HEAP=${SERVER_HEAP:--Xms10g -Xmx10g -XX:+UseG1GC}
PIDDIR=/var/run/jmeter-servers
LOGDIR=/var/log/jmeter
mkdir -p "$PIDDIR" "$LOGDIR"
ulimit -n 65535 2>/dev/null || true

start_one() {
    local port=$1 data_port=$2 engine_id=$3
    if [ -f "$PIDDIR/server-$port.pid" ] && kill -0 "$(cat "$PIDDIR/server-$port.pid")" 2>/dev/null; then
        echo "server $port already running"
        return
    fi
    cd "$JMETER_HOME/bin"
    JVM_ARGS="$SERVER_HEAP" nohup "$JMETER_HOME/bin/jmeter-server" \
        -Dserver_port="$port" -Dserver.rmi.localport="$data_port" -Dserver.rmi.ssl.disable=true \
        -Dengine_id="$engine_id" \
        -Djmeter.logfile="$LOGDIR/server-$port.log" >"$LOGDIR/server-$port.out" 2>&1 &
    echo $! >"$PIDDIR/server-$port.pid"
    echo "server $port (engine $engine_id) started pid $!"
}

case "${1:-start}" in
start)
    start_one 1099 60000 1
    start_one 1098 60001 2
    start_one 1097 60002 3
    sleep 4
    for p in 1099 1098 1097; do
        if ss -lnt 2>/dev/null | grep -q ":$p "; then
            echo "OK $p"
        elif kill -0 "$(cat "$PIDDIR/server-$p.pid" 2>/dev/null)" 2>/dev/null; then
            echo "OK $p (pid)"
        else
            echo "FAIL $p"
        fi
    done
    ;;
stop)
    for p in 1099 1098 1097; do
        if [ -f "$PIDDIR/server-$p.pid" ]; then
            kill "$(cat "$PIDDIR/server-$p.pid")" 2>/dev/null || true
            rm -f "$PIDDIR/server-$p.pid"
        fi
    done
    # 兜底清理游离/旧版本 server 进程（bracket 防自匹配）
    pkill -f 'ApacheJMeter.jar.*server_port=109[789]' 2>/dev/null || true
    sleep 2
    echo stopped
    ;;
*)
    echo "usage: $0 start|stop"
    exit 2
    ;;
esac