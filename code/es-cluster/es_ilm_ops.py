# -*- coding: utf-8 -*-
"""ES ILM 保留期 7d -> 30d：只读探测 / 变更 / 验证。

经服务器 A（公网 121.41.221.253）跳转访问集群内 ES NodePort 30200。
用法：
    python es_ilm_ops.py probe     # 只读：策略、模板、索引、ILM 状态
    python es_ilm_ops.py apply     # 将 7d-delete 的 delete.min_age 改为 30d
    python es_ilm_ops.py verify    # 变更后回读验证
"""
from __future__ import annotations

import json
import os
import sys

import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "")
ES_URL = os.environ.get("ES_URL", "http://172.28.154.37:30200")
ES_USER = os.environ.get("ES_USER", "elastic")
ES_PASSWORD = os.environ.get("ES_PASSWORD", "")
LOCAL_DIR = os.environ.get("ES_LOCAL_DIR", r"D:\mydoc\workskill\code\es-cluster")
REMOTE_DIR = os.environ.get("ES_REMOTE_DIR", "/export/install/es-cluster")
POLICY_FILE = "ilm-policy-7d-delete.json"
TEMPLATE_FILE = "index-template-app-logs.json"


def run(remote_cmd: str, timeout: int = 60) -> tuple[int, str, str]:
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, username=USER, password=PASSWORD, timeout=20)
    try:
        stdin, stdout, stderr = client.exec_command(remote_cmd, timeout=timeout)
        out = stdout.read().decode("utf-8", "replace")
        err = stderr.read().decode("utf-8", "replace")
        return stdout.channel.recv_exit_status(), out, err
    finally:
        client.close()


def curl_es(method: str, path: str, body: dict | None = None,
            body_file: str | None = None) -> tuple[int, str]:
    """在 A 机上执行 curl，凭据经环境变量传入远端，避免落入命令行历史。"""
    data = ""
    if body_file is not None:
        data = f" -d @{body_file}"
    elif body is not None:
        payload = json.dumps(body, ensure_ascii=False).replace("'", "'\\''")
        data = f" -d '{payload}'"
    cmd = (
        f"curl -sS -m 30 -w '\\n__HTTP__%{{http_code}}' -X {method} "
        f"-u \"$ESU:$ESP\" -H 'Content-Type: application/json'{data} "
        f"'{ES_URL}{path}'"
    )
    prefix = f"export ESU='{ES_USER}'; export ESP='{ES_PASSWORD}'; "
    code, out, err = run(prefix + cmd)
    if err.strip():
        print(f"[stderr] {err.strip()}", file=sys.stderr)
    http_code = -1
    if "__HTTP__" in out:
        body_text, _, tail = out.rpartition("__HTTP__")
        http_code = int(tail.strip() or -1)
        out = body_text
    return (code, http_code), out.strip()


def probe() -> None:
    print("=== 1. ILM 策略 7d-delete ===")
    _, body = curl_es("GET", "/_ilm/policy/7d-delete?pretty")
    print(body)

    print("\n=== 2. 索引模板 app-logs-7d（settings 部分）===")
    _, body = curl_es("GET", "/_index_template/app-logs-7d?pretty")
    print(body)

    print("\n=== 3. app-logs-* 索引 ===")
    _, body = curl_es("GET", "/_cat/indices/app-logs-*?v&h=index,health,status,docs.count,store.size,creation.date.string")
    print(body or "(无匹配索引)")

    print("\n=== 4. ILM explain（app-logs-*）===")
    _, body = curl_es("GET", "/app-logs-*/_ilm/explain?pretty")
    print(body or "(无匹配索引)")


def upload_source_files() -> None:
    """把本地源文件同步到 A 机 /export/install/es-cluster/，保证文件与集群状态同源。"""
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, username=USER, password=PASSWORD, timeout=20)
    try:
        sftp = client.open_sftp()
        for name in (POLICY_FILE, TEMPLATE_FILE):
            sftp.put(os.path.join(LOCAL_DIR, name), f"{REMOTE_DIR}/{name}")
            print(f"[sync] {name} -> {REMOTE_DIR}/{name}")
        sftp.close()
        for name in (POLICY_FILE, TEMPLATE_FILE):
            _, out, _ = client.exec_command(f"md5sum {REMOTE_DIR}/{name}")
            print("[md5 ] " + out.read().decode().strip())
    finally:
        client.close()


def apply_30d() -> None:
    upload_source_files()
    (code, http_code), body = curl_es("PUT", "/_ilm/policy/7d-delete", body=None,
                                     body_file=f"{REMOTE_DIR}/{POLICY_FILE}")
    print(f"[apply policy] exit={code} http={http_code}")
    print(body)

    (code, http_code), body = curl_es("PUT", "/_index_template/app-logs-7d", body=None,
                                     body_file=f"{REMOTE_DIR}/{TEMPLATE_FILE}")
    print(f"[apply template] exit={code} http={http_code}")
    print(body)


def verify() -> None:
    print("=== 1. 策略回读（应 delete.min_age=30d）===")
    _, body = curl_es("GET", "/_ilm/policy/7d-delete?pretty")
    print(body)

    print("\n=== 2. 各索引 ILM 状态 ===")
    _, body = curl_es("GET", "/app-logs-*/_ilm/explain?pretty")
    print(body or "(无匹配索引)")

    print("\n=== 3. 模板指向的策略 ===")
    _, body = curl_es("GET", "/_index_template/app-logs-7d?pretty")
    print(body)


if __name__ == "__main__":
    action = sys.argv[1] if len(sys.argv) > 1 else "probe"
    if not PASSWORD or not ES_PASSWORD:
        print("缺少 SERVER_A_PASSWORD / ES_PASSWORD 环境变量", file=sys.stderr)
        sys.exit(2)
    {"probe": probe, "apply": apply_30d, "verify": verify}[action]()