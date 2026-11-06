#!/usr/bin/env python3
"""生产库同步验证（只读）。

对比目标：repo sql/ql-cloud-ent.sql 与生产 RDS 的表结构/关键表/数据量。
用法: python db_verify.py <host> <user> <password> [sql_ddl_file]
输出: JSON 摘要 + stdout 报告
"""
import json
import re
import sys

import pymysql

HOST, USER, PASS = sys.argv[1], sys.argv[2], sys.argv[3]
DDL = sys.argv[4] if len(sys.argv) > 4 else None
DB = "ql-cloud-ent"

conn = pymysql.connect(host=HOST, port=3306, user=USER, password=PASS, charset="utf8mb4", connect_timeout=10)
cur = conn.cursor()


def q(sql, args=None):
    cur.execute(sql, args)
    return cur.fetchall()


def cols(table):
    return q(
        "SELECT column_name, column_type, is_nullable, column_default, column_comment "
        "FROM information_schema.columns WHERE table_schema=%s AND table_name=%s ORDER BY ordinal_position",
        (DB, table),
    )


report = {"host": HOST, "db": DB}
report["table_counts"] = {
    r[0]: r[1] for r in q(
        "SELECT table_schema, COUNT(*) FROM information_schema.tables "
        "WHERE table_schema IN ('ql-cloud-ent','ql-cloud-job','nacos','xxl_job') GROUP BY table_schema")
}
keys = ["marketing_points_sign_log", "marketing_points_sign_config", "finance_user_cash",
        "client_user", "client_user_password", "member_balance_log", "dev_config", "client_user_ext"]
report["key_tables"] = {t: {"exists": bool(q("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=%s AND table_name=%s", (DB, t))[0][0]),
                            "columns": [c[0] for c in cols(t)]} for t in keys}

report["data"] = {}
for name, sql in {
    "client_user_total": "SELECT COUNT(*) FROM `{}`.client_user".format(DB),
    "sign_log_total": "SELECT COUNT(*) FROM `{}`.marketing_points_sign_log".format(DB),
    "sign_log_today": "SELECT COUNT(*) FROM `{}`.marketing_points_sign_log WHERE sign_date=CURDATE()".format(DB),
    "cash_total": "SELECT COUNT(*) FROM `{}`.finance_user_cash".format(DB),
    "balance_log_total": "SELECT COUNT(*) FROM `{}`.member_balance_log".format(DB),
}.items():
    try:
        report["data"][name] = q(sql)[0][0]
    except Exception as exc:  # noqa: BLE001
        report["data"][name] = "ERR: %s" % exc

report["sign_config"] = [list(r) for r in q(
    "SELECT id, enabled, cycle_days, reset_on_break FROM `{0}`.marketing_points_sign_config LIMIT 5".format(DB))]

report["dev_captcha"] = [list(r) for r in q(
    "SELECT CONFIG_KEY, CONFIG_VALUE FROM `{0}`.dev_config WHERE CONFIG_KEY LIKE '%%CAPTCHA%%'".format(DB))]

report["tenants"] = [list(r) for r in q(
    "SELECT TENANT_ID, COUNT(*) FROM `{0}`.client_user GROUP BY TENANT_ID LIMIT 10".format(DB))]

report["cash_status"] = [list(r) for r in q(
    "SELECT apply_status, pay_status, COUNT(*) FROM `{0}`.finance_user_cash GROUP BY apply_status, pay_status".format(DB))]

# 账号样本（密码打码）
rows = q("SELECT ID, ACCOUNT, TENANT_ID, PASSWORD FROM `{0}`.client_user LIMIT 5".format(DB))
report["account_samples"] = [[r[0], r[1], r[2], (str(r[3])[:6] + '...') if r[3] else None] for r in rows]

# 与 repo DDL 对比
if DDL:
    try:
        ddl_text = open(DDL, encoding="utf-8", errors="replace").read()
        ddl_tables = set(re.findall(r"CREATE TABLE (?:IF NOT EXISTS )?`?([A-Za-z0-9_]+)`?", ddl_text, re.I))
        db_tables = {r[0] for r in q("SELECT table_name FROM information_schema.tables WHERE table_schema=%s", (DB,))}
        report["ddl_compare"] = {
            "ddl_tables": len(ddl_tables),
            "db_tables": len(db_tables),
            "only_in_ddl": sorted(ddl_tables - db_tables)[:20],
            "only_in_db": sorted(db_tables - ddl_tables)[:20],
        }
    except Exception as exc:  # noqa: BLE001
        report["ddl_compare"] = "ERR: %s" % exc

conn.close()
print(json.dumps(report, ensure_ascii=False, indent=1))