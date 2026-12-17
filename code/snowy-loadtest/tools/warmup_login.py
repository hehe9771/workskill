#!/usr/bin/env python3
"""登录预热：把 5000 个账号的登录 IP 固定为施压机 IP，避免首次登录触发换 IP 锁。

只发 HTTP，不连数据库。两阶段：
  1) 所有账号各登录一次（首次通常因换 IP 被锁 90s）
  2) 等待 95s 后再登录一次（同一 IP，锁已过期，应成功）

用法:
  python warmup_login.py --accounts data/accounts.csv --host xxx.fh-lease.com \
      --ip 198.51.100.10 --concurrency 20
"""
from __future__ import annotations

import argparse
import csv
import json
import sys
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed

DEFAULT_PORT = 80
DEFAULT_SCHEME = "http"


def login(host: str, target: str, port: int, scheme: str, account: str, password: str, ip: str) -> tuple[str, str]:
    url = f"{scheme}://{target}:{port}/api/webapp/auth/c/doLogin"
    body = json.dumps({
        "account": account,
        "password": password,
        "device": "PC",
        "validCode": None,
        "validCodeReqNo": None,
    }).encode("utf-8")
    req = urllib.request.Request(url, data=body, method="POST")
    req.add_header("Host", host)
    req.add_header("Content-Type", "application/json")
    req.add_header("X-Forwarded-For", ip)
    req.add_header("X-Real-IP", ip)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            payload = json.loads(resp.read().decode("utf-8", "replace"))
    except urllib.error.HTTPError as exc:
        try:
            payload = json.loads(exc.read().decode("utf-8", "replace"))
        except Exception:
            return "error", f"HTTP {exc.code}"
    except Exception as exc:  # noqa: BLE001 - 单账号失败不影响整体，记录后继续
        return "error", str(exc)
    code = str(payload.get("code", ""))
    msg = str(payload.get("msg", ""))
    if code == "200":
        return "ok", msg
    return "biz" if ("90秒" in msg or "频繁" in msg) else "fail", f"{code}:{msg}"


def run_phase(rows: list[dict], args, phase: str) -> dict:
    results = {"ok": 0, "biz": 0, "fail": 0, "error": 0}
    with ThreadPoolExecutor(max_workers=args.concurrency) as pool:
        futures = {
            pool.submit(login, args.host, args.target or args.host, args.port, args.scheme,
                        row["account"], row["password"], args.ip): row["account"]
            for row in rows
        }
        for future in as_completed(futures):
            status, _ = future.result()
            results[status] = results.get(status, 0) + 1
    print(f"[{phase}] {results}")
    return results


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--accounts", required=True)
    parser.add_argument("--host", default="xxx.fh-lease.com")
    parser.add_argument("--target", default="", help="连接 IP；默认与 host 相同")
    parser.add_argument("--port", type=int, default=DEFAULT_PORT)
    parser.add_argument("--scheme", default=DEFAULT_SCHEME)
    parser.add_argument("--ip", default="198.51.100.10", help="X-Forwarded-For 占位符（RFC 5737 文档地址），运行时用 --ip 覆盖")
    parser.add_argument("--concurrency", type=int, default=20)
    parser.add_argument("--wait", type=int, default=95)
    args = parser.parse_args()

    rows = []
    with open(args.accounts, encoding="utf-8") as handle:
        for line in handle:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split(",", 2)
            rows.append({"account": parts[0], "password": parts[1]})
    print(f"accounts={len(rows)} ip={args.ip} concurrency={args.concurrency}")

    first = run_phase(rows, args, "phase1")
    print(f"wait {args.wait}s for the 90s lock to expire...")
    time.sleep(args.wait)
    second = run_phase(rows, args, "phase2")

    rate = second["ok"] / len(rows) * 100 if rows else 0
    print(f"phase2 success={second['ok']}/{len(rows)} ({rate:.2f}%)")
    return 0 if rate >= 95 else 1


if __name__ == "__main__":
    sys.exit(main())