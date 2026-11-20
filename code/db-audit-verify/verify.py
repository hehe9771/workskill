# -*- coding: utf-8 -*-
"""只读核验：压测B-C采集结果文档 vs 生产库。仅执行 SELECT/SHOW/DESCRIBE。"""
import json
import sys

import pymysql

CONF = dict(
    host="rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com",
    port=3306,
    user="root",
    password="MKZGCU8mib63jeTU",
    database="ql-cloud-ent",
    charset="utf8mb4",
    connect_timeout=15,
    read_timeout=300,
)


def query(sql, params=None):
    conn = pymysql.connect(**CONF)
    try:
        with conn.cursor(pymysql.cursors.DictCursor) as cur:
            cur.execute(sql, params or ())
            return cur.fetchall()
    finally:
        conn.close()


def show_section(title, sql, params=None):
    print("\n" + "=" * 20, title, "=" * 20)
    print("SQL:", " ".join(sql.split()))
    try:
        rows = query(sql, params)
        for r in rows:
            print(json.dumps(r, ensure_ascii=False, default=str))
        if not rows:
            print("(no rows)")
    except Exception as e:  # noqa: BLE001 - report error, never swallow
        print("ERROR:", repr(e))


if __name__ == "__main__":
    task = sys.argv[1] if len(sys.argv) > 1 else "all"

    if task in ("all", "schema"):
        # 表是否存在 + 表结构
        for t in ["marketing_points_sign_log", "member_first_order_sign",
                  "finance_user_currency_account", "member_balance_log",
                  "finance_user_cash", "client_user", "client_user_password",
                  "marketing_points_sign_config"]:
            show_section("DESC " + t, "SHOW CREATE TABLE `%s`" % t)

    if task in ("all", "counts"):
        for t in ["marketing_points_sign_log", "member_first_order_sign",
                  "member_balance_log", "finance_user_cash", "client_user",
                  "client_user_password", "marketing_points_sign_config"]:
            show_section("COUNT " + t, "SELECT COUNT(*) AS cnt FROM `%s`" % t)

    if task in ("all", "sign"):
        show_section("sign remaining aggregate", """
            SELECT COUNT(*) AS rows_with_remaining,
                   COUNT(DISTINCT user_id) AS users_with_remaining,
                   SUM(total_sign_times - signed_times) AS total_remaining
            FROM member_first_order_sign
            WHERE signed_times < total_sign_times
        """)
        show_section("sign signed>=total", """
            SELECT COUNT(*) AS cnt FROM member_first_order_sign
            WHERE signed_times >= total_sign_times
        """)
        show_section("sign distinct users", """
            SELECT COUNT(DISTINCT user_id) AS users_all FROM member_first_order_sign
        """)
        show_section("sign tenant distribution", """
            SELECT tenant_id, COUNT(*) AS cnt FROM member_first_order_sign
            GROUP BY tenant_id ORDER BY cnt DESC LIMIT 10
        """)
        show_section("sign log tenant distribution", """
            SELECT tenant_id, COUNT(*) AS cnt FROM marketing_points_sign_log
            GROUP BY tenant_id ORDER BY cnt DESC LIMIT 10
        """)

    if task in ("all", "finance"):
        show_section("balance account aggregate", """
            SELECT COUNT(*) AS cnt, AVG(balance) AS avg_balance,
                   MAX(balance) AS max_balance, SUM(balance) AS sum_balance,
                   SUM(frozen_balance) AS sum_frozen
            FROM finance_user_currency_account
        """)
        show_section("balance account tenant/currency", """
            SELECT tenant_id, currency_code, COUNT(*) AS cnt
            FROM finance_user_currency_account
            GROUP BY tenant_id, currency_code ORDER BY cnt DESC LIMIT 10
        """)
        show_section("cash status distribution", """
            SELECT apply_status, pay_status, COUNT(*) AS cnt
            FROM finance_user_cash GROUP BY apply_status, pay_status
            ORDER BY cnt DESC LIMIT 30
        """)
        show_section("cash tenant distribution", """
            SELECT tenant_id, COUNT(*) AS cnt FROM finance_user_cash
            GROUP BY tenant_id ORDER BY cnt DESC LIMIT 10
        """)
        show_section("cash audit_user null ratio", """
            SELECT SUM(audit_user IS NULL) AS null_audit,
                   SUM(audit_user IS NOT NULL) AS not_null_audit,
                   SUM(create_time IS NULL) AS null_create_time
            FROM finance_user_cash
        """)

    if task in ("all", "account"):
        show_section("client_user columns", "SHOW COLUMNS FROM client_user")
        show_section("client_user tenant distribution", """
            SELECT tenant_id, COUNT(*) AS cnt FROM client_user
            GROUP BY tenant_id ORDER BY cnt DESC LIMIT 10
        """)
        show_section("client_user password sample (masked prefix)", """
            SELECT id, account, tenant_id, LEFT(password, 12) AS pwd_prefix,
                   LENGTH(password) AS pwd_len, phone, status
            FROM client_user WHERE tenant_id = -1
            ORDER BY id LIMIT 5
        """)
        show_section("client_user password length distribution", """
            SELECT LENGTH(password) AS pwd_len, COUNT(*) AS cnt
            FROM client_user GROUP BY LENGTH(password) ORDER BY cnt DESC LIMIT 10
        """)
        show_section("client_user_password sample structure", "SHOW COLUMNS FROM client_user_password")
        show_section("client_user_password rows", "SELECT COUNT(*) AS cnt FROM client_user_password")
        show_section("client_user phone null ratio", """
            SELECT SUM(phone IS NULL OR phone = '') AS no_phone,
                   COUNT(*) AS total FROM client_user
        """)

    if task in ("all", "account2"):
        show_section("client_user sample rows", """
            SELECT ID, ACCOUNT, TENANT_ID, LEFT(PASSWORD, 16) AS pwd_prefix,
                   LENGTH(PASSWORD) AS pwd_len, PHONE, USER_STATUS, DELETE_FLAG
            FROM client_user WHERE TENANT_ID = '-1' ORDER BY ID LIMIT 8
        """)
        show_section("account pattern: 11-digit mobile", """
            SELECT SUM(ACCOUNT REGEXP '^1[0-9]{10}$') AS mobile_like,
                   SUM(ACCOUNT IS NULL OR ACCOUNT = '') AS empty_account,
                   COUNT(*) AS total FROM client_user
        """)
        show_section("password prefix for len=80", """
            SELECT LEFT(PASSWORD, 8) AS prefix8, COUNT(*) AS cnt
            FROM client_user WHERE LENGTH(PASSWORD) = 80
            GROUP BY prefix8 ORDER BY cnt DESC LIMIT 10
        """)
        show_section("password prefix for len=64", """
            SELECT LEFT(PASSWORD, 8) AS prefix8, COUNT(*) AS cnt
            FROM client_user WHERE LENGTH(PASSWORD) = 64
            GROUP BY prefix8 ORDER BY cnt DESC LIMIT 10
        """)
        show_section("client_user_password content (masked)", """
            SELECT ID, TENANT_ID, USER_ID, LEFT(PASSWORD, 16) AS pwd_prefix,
                   LENGTH(PASSWORD) AS pwd_len, DELETE_FLAG, CREATE_TIME
            FROM client_user_password ORDER BY ID
        """)
        show_section("users with pwd and phone", """
            SELECT
              SUM(PASSWORD IS NOT NULL AND PASSWORD <> '' AND PHONE IS NOT NULL AND PHONE <> '') AS pwd_and_phone,
              SUM(PASSWORD IS NOT NULL AND PASSWORD <> '') AS pwd_only,
              SUM(PHONE IS NOT NULL AND PHONE <> '') AS phone_only,
              COUNT(*) AS total
            FROM client_user WHERE TENANT_ID = '-1'
        """)
        show_section("phone format sample", """
            SELECT ACCOUNT, PHONE FROM client_user
            WHERE PHONE IS NOT NULL AND PHONE <> '' LIMIT 8
        """)
        show_section("deleted users", """
            SELECT DELETE_FLAG, COUNT(*) AS cnt FROM client_user
            GROUP BY DELETE_FLAG ORDER BY cnt DESC LIMIT 10
        """)

    if task in ("all", "tables"):
        show_section("table count", """
            SELECT COUNT(*) AS cnt FROM information_schema.tables
            WHERE table_schema = 'ql-cloud-ent'
        """)