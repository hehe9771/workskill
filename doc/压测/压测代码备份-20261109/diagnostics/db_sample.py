#!/usr/bin/env python3
"""压测中采样本：DB processlist 状态分布 + 运行中的慢语句。只读。"""
import sys
import time
from collections import Counter

import pymysql

HOST = 'rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com'
USER = 'root'
PASS = 'MKZGCU8mib63jeTU'
DURATION = int(sys.argv[1]) if len(sys.argv) > 1 else 60
INTERVAL = float(sys.argv[2]) if len(sys.argv) > 2 else 5.0

conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS,
                       charset='utf8mb4', connect_timeout=10, read_timeout=30)
cur = conn.cursor()
start = time.time()
while time.time() - start < DURATION:
    cur.execute("select ID,USER,HOST,DB,COMMAND,TIME,STATE,INFO from information_schema.processlist")
    rows = cur.fetchall()
    states = Counter((r[4] or '') + '/' + (r[6] or '') for r in rows)
    active = [r for r in rows if r[4] != 'Sleep']
    print(f"--- t={time.time()-start:.0f}s total={len(rows)} active={len(active)}")
    print('  ', dict(states.most_common(6)))
    for r in sorted(active, key=lambda x: -(x[5] or 0))[:6]:
        info = (r[7] or '').replace('\n', ' ')[:220]
        print(f"   t={r[5]}s {r[2]} {r[3]} {r[6]}: {info}")
    sys.stdout.flush()
    time.sleep(INTERVAL)