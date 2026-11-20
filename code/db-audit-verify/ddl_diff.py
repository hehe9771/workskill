# -*- coding: utf-8 -*-
"""只读核验：DDL 表集合 vs 生产库表集合。"""
import json
import re
from pathlib import Path

import pymysql

DDL = Path(r"D:\mydoc\workskill\code\snowy-loadtest\src\zips\extracted\sql\ql-cloud-ent.sql")
CONF = dict(
    host="rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com",
    port=3306,
    user="root",
    password="MKZGCU8mib63jeTU",
    database="ql-cloud-ent",
    charset="utf8mb4",
    connect_timeout=15,
    read_timeout=120,
)


def ddl_tables() -> set:
    text = DDL.read_text(encoding="utf-8", errors="replace")
    names = set()
    for m in re.finditer(r"CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`?([A-Za-z0-9_$]+)`?", text, re.I):
        names.add(m.group(1))
    return names


def db_tables() -> set:
    conn = pymysql.connect(**CONF)
    try:
        with conn.cursor() as cur:
            cur.execute(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'ql-cloud-ent'"
            )
            return {r[0] for r in cur.fetchall()}
    finally:
        conn.close()


if __name__ == "__main__":
    d = ddl_tables()
    b = db_tables()
    only_ddl = sorted(d - b)
    only_db = sorted(b - d)
    print(json.dumps({
        "ddl_count": len(d),
        "db_count": len(b),
        "common": len(d & b),
        "only_in_ddl_count": len(only_ddl),
        "only_in_db_count": len(only_db),
        "only_in_ddl": only_ddl,
        "only_in_db_sample": only_db,
    }, ensure_ascii=False, indent=2))