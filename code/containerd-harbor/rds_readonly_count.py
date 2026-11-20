# -*- coding: utf-8 -*-
"""RDS 只读统计：全库表行数概况(信息schema估算) + 用户/订单相关表精确 count。零写入。"""
import sys

import pymysql

HOST = "rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com"
PORT = 3306
USER = "root"
PWD = "MKZGCU8mib63jeTU"
DB = "ql-cloud-ent"


def main():
    conn = pymysql.connect(host=HOST, port=PORT, user=USER, password=PWD,
                           database=DB, connect_timeout=15, read_timeout=30,
                           charset="utf8mb4")
    try:
        cur = conn.cursor()
        print("=== 1. 全库表行数概况(information_schema 估算, TOP 30) ===")
        cur.execute(
            "SELECT table_name, table_rows FROM information_schema.tables "
            "WHERE table_schema=%s ORDER BY table_rows DESC LIMIT 30", (DB,))
        for name, rows in cur.fetchall():
            print(f"  {name}: ~{rows}")
        print("=== 2. 用户相关表精确 count ===")
        cur.execute(
            "SELECT table_name FROM information_schema.tables "
            "WHERE table_schema=%s AND (table_name LIKE '%%user%%' OR table_name LIKE '%%member%%') "
            "AND table_type='BASE TABLE'", (DB,))
        cand = [r[0] for r in cur.fetchall()]
        for t in cand:
            cur.execute(f"SELECT COUNT(*) FROM `{t}`")
            print(f"  {t}: {cur.fetchone()[0]}")
        print("=== 3. 业务活跃度参考表精确 count(订单/支付/签到) ===")
        cur.execute(
            "SELECT table_name FROM information_schema.tables "
            "WHERE table_schema=%s AND (table_name LIKE '%%order%%' OR table_name LIKE '%%pay%%' "
            "OR table_name LIKE '%%sign%%' OR table_name LIKE '%%invest%%') AND table_type='BASE TABLE' "
            "AND table_rows > 0", (DB,))
        for (t,) in cur.fetchall():
            cur.execute(f"SELECT COUNT(*) FROM `{t}`")
            print(f"  {t}: {cur.fetchone()[0]}")
    finally:
        conn.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
