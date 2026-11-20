# -*- coding: utf-8 -*-
"""RDS 只读统计2：用户活跃度与近期业务量(用于 DAU/峰值QPS 估算)。全部 SELECT，逐条容错。"""
import sys

import pymysql

HOST = "rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com"
PORT = 3306
USER = "root"
PWD = "MKZGCU8mib63jeTU"
DB = "ql-cloud-ent"


def q(cur, sql, label):
    try:
        cur.execute(sql)
        row = cur.fetchone()
        print(f"  {label}: {row[0] if row else 'N/A'}")
    except Exception as e:
        print(f"  {label}: 查询失败({str(e)[:80]})")


def main():
    conn = pymysql.connect(host=HOST, port=PORT, user=USER, password=PWD,
                           database=DB, connect_timeout=15, read_timeout=120,
                           charset="utf8mb4")
    try:
        cur = conn.cursor()
        print("=== 1. client_user 结构中的时间字段 ===")
        try:
            cur.execute("SHOW COLUMNS FROM client_user")
            cols = [r[0] for r in cur.fetchall()]
            print(" ", [c for c in cols if "time" in c.lower() or "date" in c.lower() or "login" in c.lower()])
        except Exception as e:
            print("  失败:", str(e)[:80])

        print("=== 2. 用户活跃度(按登录时间字段) ===")
        for col in ("last_login_time", "last_login_date", "login_time"):
            try:
                cur.execute(f"SHOW COLUMNS FROM client_user LIKE '{col}'")
                if cur.fetchone():
                    q(cur, f"SELECT COUNT(*) FROM client_user WHERE `{col}` > NOW() - INTERVAL 1 DAY", "近1天登录用户")
                    q(cur, f"SELECT COUNT(*) FROM client_user WHERE `{col}` > NOW() - INTERVAL 7 DAY", "近7天登录用户")
                    q(cur, f"SELECT COUNT(*) FROM client_user WHERE `{col}` > NOW() - INTERVAL 30 DAY", "近30天登录用户")
                    break
            except Exception:
                continue

        print("=== 3. shop_order 近期业务量 ===")
        q(cur, "SELECT COUNT(*) FROM shop_order WHERE create_time > NOW() - INTERVAL 1 DAY", "近1天新订单")
        q(cur, "SELECT COUNT(*) FROM shop_order WHERE create_time > NOW() - INTERVAL 7 DAY", "近7天新订单")
        q(cur, "SELECT COUNT(*) FROM shop_order WHERE create_time > NOW() - INTERVAL 30 DAY", "近30天新订单")

        print("=== 4. 余额流水近期量(表 9900 万行, 超时即跳过) ===")
        q(cur, "SELECT COUNT(*) FROM member_balance_log WHERE create_time > NOW() - INTERVAL 1 DAY", "近1天流水")

        print("=== 5. 迁移进度参考 ===")
        q(cur, "SELECT MAX(create_time) FROM shop_order", "shop_order 最新一条时间")
        q(cur, "SELECT MAX(create_time) FROM mig_user_id_map", "mig_user_id_map 最新时间")
    finally:
        conn.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
