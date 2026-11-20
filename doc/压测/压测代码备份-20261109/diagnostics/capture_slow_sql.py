#!/usr/bin/env python3
"""压测中抓取慢于阈值的完整 SQL（默认 1s），用于定位慢查询。只读。"""
import sys
import time

import pymysql

HOST = 'rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com'
USER = 'root'
PASS = 'MKZGCU8mib63jeTU'
DURATION = int(sys.argv[1]) if len(sys.argv) > 1 else 120
MIN_TIME = int(sys.argv[2]) if len(sys.argv) > 2 else 1

conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS,
                       charset='utf8mb4', connect_timeout=10, read_timeout=30)
cur = conn.cursor()
start = time.time()
seen = set()
while time.time() - start < DURATION:
    cur.execute("select INFO, TIME, STATE from information_schema.processlist "
                "where COMMAND<>'Sleep' and DB is not null and INFO is not null and TIME>=%s "
                "order by TIME desc limit 20", (MIN_TIME,))
    for info, t, state in cur.fetchall():
        key = info[:300]
        if key in seen:
            continue
        seen.add(key)
        print(f"=== time={t}s state={state}")
        print(info)
        print()
    sys.stdout.flush()
    time.sleep(2)