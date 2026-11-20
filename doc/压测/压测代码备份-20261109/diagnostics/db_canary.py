#!/usr/bin/env python3
"""压测期间外部探针：周期执行两条代表性查询，判断 RDS 是否被压垮。只读。"""
import sys
import time

import pymysql

HOST = 'rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com'
USER = 'root'
PASS = 'MKZGCU8mib63jeTU'
DURATION = int(sys.argv[1]) if len(sys.argv) > 1 else 150

Q_CAP = ("SELECT id, money FROM finance_user_cash WHERE delete_flag='NOT_DELETE' "
         "AND apply_status IN ('PENDING','APPROVED') AND create_time >= '2026-11-09 00:00:00' "
         "AND TENANT_ID='-1'")
Q_SMALL = "SELECT COUNT(*) FROM client_user WHERE ID = 27646415321780373"

start = time.time()
conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS, database='ql-cloud-ent',
                       charset='utf8mb4', connect_timeout=10, read_timeout=60)
cur = conn.cursor()
while time.time() - start < DURATION:
    t0 = time.time()
    try:
        cur.execute(Q_CAP)
        n = len(cur.fetchall())
        cap_s = time.time() - t0
    except Exception as exc:  # noqa: BLE001 - 探针失败也要记录
        cap_s, n = -1, str(exc)[:80]
    t1 = time.time()
    try:
        cur.execute(Q_SMALL)
        cur.fetchall()
        small_s = time.time() - t1
    except Exception as exc:  # noqa: BLE001
        small_s = -1
    print(f"t={time.time()-start:5.0f}s cap_rows={n} cap={cap_s:.2f}s small={small_s:.3f}s")
    sys.stdout.flush()
    time.sleep(3)