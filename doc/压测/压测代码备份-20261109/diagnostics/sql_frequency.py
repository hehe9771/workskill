#!/usr/bin/env python3
"""高频采样 processlist，统计每条 SQL 在采样中出现的次数（近似并发占用）。只读。"""
import re
import sys
import time
from collections import defaultdict

import pymysql

HOST = 'rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com'
USER = 'root'
PASS = 'MKZGCU8mib63jeTU'
DURATION = int(sys.argv[1]) if len(sys.argv) > 1 else 60

conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS, database='ql-cloud-ent',
                       charset='utf8mb4', connect_timeout=10, read_timeout=30)
cur = conn.cursor()

def norm(sql: str) -> str:
    s = re.sub(r"'[^']*'", "'?'", sql)
    s = re.sub(r'\b\d+\b', '?', s)
    s = re.sub(r'\s+', ' ', s).strip()
    return s

start = time.time()
hits = defaultdict(int)
maxt = defaultdict(int)
states = defaultdict(lambda: defaultdict(int))
while time.time() - start < DURATION:
    try:
        cur.execute("select INFO, TIME, STATE from information_schema.processlist "
                    "where COMMAND<>'Sleep' and DB is not null and INFO is not null")
        rows = cur.fetchall()
    except Exception as exc:  # noqa: BLE001
        print('sample failed', exc)
        time.sleep(1)
        continue
    for info, t, state in rows:
        key = norm(info)[:220]
        hits[key] += 1
        maxt[key] = max(maxt[key], t or 0)
        states[key][state or ''] += 1
    time.sleep(0.5)

print(f"=== samples done, distinct={len(hits)}")
for sql, cnt in sorted(hits.items(), key=lambda kv: -kv[1])[:15]:
    print(f"n={cnt:4d} max={maxt[sql]:3d}s {dict(states[sql])}\n   {sql}\n")