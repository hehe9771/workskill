#!/usr/bin/env python3
"""压测中采样：按归一化 SQL 聚合活跃会话，定位大结果集查询。只读。"""
import re
import sys
import time
from collections import Counter, defaultdict

import pymysql

HOST = 'rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com'
USER = 'root'
PASS = 'MKZGCU8mib63jeTU'
DURATION = int(sys.argv[1]) if len(sys.argv) > 1 else 90
INTERVAL = float(sys.argv[2]) if len(sys.argv) > 2 else 5.0

conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS,
                       charset='utf8mb4', connect_timeout=10, read_timeout=30)
cur = conn.cursor()

def norm(sql: str) -> str:
    s = re.sub(r"'[^']*'", "'?'", sql)
    s = re.sub(r'\b\d+\b', '?', s)
    s = re.sub(r'\s+', ' ', s).strip()
    return s[:150]

start = time.time()
while time.time() - start < DURATION:
    cur.execute("select DB,COMMAND,TIME,STATE,INFO from information_schema.processlist "
                "where COMMAND<>'Sleep' and DB is not null and INFO is not null")
    rows = cur.fetchall()
    agg = defaultdict(lambda: [0, 0, Counter()])
    for db, cmd, t, state, info in rows:
        key = norm(info)
        entry = agg[key]
        entry[0] += 1
        entry[1] = max(entry[1], t or 0)
        entry[2][state or ''] += 1
    print(f"=== t={time.time()-start:.0f}s active={len(rows)} distinct={len(agg)}")
    for sql, (cnt, maxt, st) in sorted(agg.items(), key=lambda kv: -kv[1][0])[:10]:
        print(f"  n={cnt:3d} max={maxt:4d}s {dict(st)} | {sql}")
    sys.stdout.flush()
    time.sleep(INTERVAL)