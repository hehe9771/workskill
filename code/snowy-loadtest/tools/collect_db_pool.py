#!/usr/bin/env python3
"""采集 MySQL 连接池/慢 SQL 指标（只读）。

环境变量：
  QL_DB_HOST / QL_DB_PORT / QL_DB_USER / QL_DB_PASSWORD / QL_DB_NAME
可选：
  QL_DB_POD_MAP   JSON 文件，{"<pod_ip>": "<pod/service>"}，用于把 IP 映射成服务
  QL_INFLUX_URL   例如 http://127.0.0.1:8086/write?db=jmeter，写入 db_pool 测量

用法：
  python collect_db_pool.py [--out result.json]
"""
from __future__ import annotations

import argparse
import json
import os
import sys
import time
import urllib.request

import pymysql


def _env(name: str, default: str | None = None, required: bool = False) -> str:
    value = os.environ.get(name, default)
    if required and not value:
        raise SystemExit(f"ERROR: environment variable {name} is required")
    return value or ""


def _fetch_processlist(cur) -> list[dict]:
    cur.execute(
        """
        SELECT SUBSTRING_INDEX(host, ':', 1) AS pod_ip,
               COUNT(*) AS conns,
               SUM(command <> 'Sleep') AS active_conns,
               MAX(time) AS max_idle_sec
        FROM information_schema.processlist
        WHERE id <> CONNECTION_ID()
        GROUP BY pod_ip
        ORDER BY conns DESC
        """
    )
    return [
        {"pod_ip": row[0], "conns": int(row[1]), "active_conns": int(row[2] or 0),
         "max_idle_sec": int(row[3] or 0)}
        for row in cur.fetchall()
    ]


def _fetch_global_status(cur) -> dict:
    wanted = {
        "Threads_connected", "Threads_running", "Max_used_connections",
        "Aborted_connects", "Questions", "Com_select", "Com_insert",
        "Com_update", "Com_delete", "Innodb_row_lock_waits", "Innodb_deadlocks",
    }
    cur.execute("SHOW GLOBAL STATUS")
    return {name: value for name, value in cur.fetchall() if name in wanted}


def _fetch_slow_sql(cur) -> list[dict]:
    try:
        cur.execute(
            """
            SELECT DIGEST_TEXT,
                   COUNT_STAR,
                   ROUND(AVG_TIMER_WAIT / 1e12, 3) AS avg_sec,
                   SUM_ROWS_EXAMINED
            FROM performance_schema.events_statements_summary_by_digest
            WHERE DIGEST_TEXT IS NOT NULL
            ORDER BY SUM_TIMER_WAIT DESC
            LIMIT 20
            """
        )
    except Exception as exc:  # noqa: BLE001 - performance_schema 可能未开启，记录后继续
        print(f"WARN: performance_schema query failed: {exc}", file=sys.stderr)
        return []
    return [
        {"digest": row[0], "count": int(row[1]), "avg_sec": float(row[2] or 0),
         "rows_examined": int(row[3] or 0)}
        for row in cur.fetchall()
    ]


def _load_pod_map(path: str | None) -> dict[str, str]:
    if not path:
        return {}
    with open(path, encoding="utf-8") as handle:
        return json.load(handle)


def _write_influx(url: str, payload: dict, pod_map: dict[str, str]) -> None:
    if not url:
        return
    lines: list[str] = []
    for row in payload["processlist"]:
        pod_ip = row["pod_ip"]
        name = pod_map.get(pod_ip, pod_ip).replace(" ", "_").replace(",", "_")
        lines.append(
            f'db_pool,pod_ip={pod_ip},pod={name} '
            f'conns={row["conns"]}i,active_conns={row["active_conns"]}i,'
            f'max_idle_sec={row["max_idle_sec"]}i'
        )
    for name, value in payload["global_status"].items():
        lines.append(f"db_global,metric={name} value={int(value)}i")
    data = ("\n".join(lines) + "\n").encode("utf-8")
    req = urllib.request.Request(url, data=data, method="POST")
    with urllib.request.urlopen(req, timeout=10) as resp:
        resp.read()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", help="write JSON to this file")
    args = parser.parse_args()

    conn = pymysql.connect(
        host=_env("QL_DB_HOST", required=True),
        port=int(_env("QL_DB_PORT", "3306")),
        user=_env("QL_DB_USER", required=True),
        password=_env("QL_DB_PASSWORD", required=True),
        database=_env("QL_DB_NAME", "ql-cloud-ent"),
        charset="utf8mb4",
        connect_timeout=10,
        read_timeout=30,
    )
    try:
        with conn.cursor() as cur:
            payload = {
                "ts": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
                "host": _env("QL_DB_HOST"),
                "processlist": _fetch_processlist(cur),
                "global_status": _fetch_global_status(cur),
                "slow_sql": _fetch_slow_sql(cur),
            }
    finally:
        conn.close()

    pod_map = _load_pod_map(os.environ.get("QL_DB_POD_MAP"))
    for row in payload["processlist"]:
        row["pod"] = pod_map.get(row["pod_ip"], "")

    text = json.dumps(payload, ensure_ascii=False, indent=2)
    if args.out:
        with open(args.out, "w", encoding="utf-8") as handle:
            handle.write(text + "\n")
    print(text)
    _write_influx(os.environ.get("QL_INFLUX_URL", ""), payload, pod_map)
    return 0


if __name__ == "__main__":
    sys.exit(main())