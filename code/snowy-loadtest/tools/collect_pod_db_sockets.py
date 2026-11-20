#!/usr/bin/env python3
"""按 Pod 统计到 MySQL 的 TCP 连接数（只读，不改应用）。

原理：读取每个 Pod 内 /proc/net/tcp6 与 /proc/net/tcp，统计 remote 为
RDS_IP:3306 且状态为 ESTABLISHED 的 socket。用于 Druid 连接池的每 Pod 使用率。

环境变量：
  QL_DB_HOST      RDS 主机名（用于解析 IP；也可用 --rds-ip 直接指定）
  QL_DB_PORT      默认 3306
  K8S_NAMESPACE   默认 snowy-cloud
  KUBECONFIG      默认 conf/kubeconfig-snowy.yaml
  QL_INFLUX_URL   可选，写入 db_pod_sockets 测量

用法：
  python collect_pod_db_sockets.py [--rds-ip IP] [--out result.json]
"""
from __future__ import annotations

import argparse
import json
import os
import socket
import subprocess
import sys
import time
import urllib.request

NAMESPACE = os.environ.get("K8S_NAMESPACE", "snowy-cloud")
KUBECONFIG = os.environ.get("KUBECONFIG", "conf/kubeconfig-snowy.yaml")


def kubectl(args: list[str], timeout: int = 20) -> str:
    cmd = ["kubectl", "--kubeconfig", KUBECONFIG] + args
    proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    if proc.returncode != 0:
        raise RuntimeError(f"kubectl failed: {' '.join(cmd)}: {proc.stderr.strip()}")
    return proc.stdout


def resolve(host: str) -> str:
    return socket.gethostbyname(host)


def decode_ipv4(hex_addr: str) -> str:
    """把 /proc/net/tcp(6) 的 8 位/32 位十六进制地址转成点分 IPv4。"""
    tail = hex_addr[-8:]
    octets = [int(tail[i:i + 2], 16) for i in range(0, 8, 2)]
    return ".".join(str(x) for x in reversed(octets))


def count_sockets(pod: str, container: str, rds_ip: str, port: int) -> dict:
    script = (
        "for f in /proc/net/tcp /proc/net/tcp6; do "
        "[ -r $f ] && cat $f; done"
    )
    out = kubectl(["exec", "-n", NAMESPACE, pod, "-c", container, "--", "sh", "-c", script], timeout=25)
    established = time_wait = close_wait = 0
    for line in out.splitlines()[1:]:
        parts = line.split()
        if len(parts) < 4:
            continue
        remote, state = parts[2], parts[3]
        if ":" not in remote:
            continue
        addr, port_hex = remote.rsplit(":", 1)
        try:
            if int(port_hex, 16) != port:
                continue
            if decode_ipv4(addr) != rds_ip:
                continue
        except ValueError:
            continue
        if state == "01":
            established += 1
        elif state == "06":
            time_wait += 1
        elif state == "08":
            close_wait += 1
    return {"pod": pod, "service": container,
            "established": established, "time_wait": time_wait, "close_wait": close_wait}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--rds-ip", help="RDS IP；默认从 QL_DB_HOST 解析")
    parser.add_argument("--out", help="write JSON to this file")
    args = parser.parse_args()

    host = os.environ.get("QL_DB_HOST", "")
    rds_ip = args.rds_ip or (resolve(host) if host else "")
    if not rds_ip:
        raise SystemExit("ERROR: --rds-ip or QL_DB_HOST is required")
    port = int(os.environ.get("QL_DB_PORT", "3306"))

    pods_json = json.loads(kubectl([
        "get", "pods", "-n", NAMESPACE, "-o", "json",
    ], timeout=30))
    rows = []
    for item in pods_json.get("items", []):
        if item.get("status", {}).get("phase") != "Running":
            continue
        containers = item.get("spec", {}).get("containers", [])
        if not containers:
            continue
        pod = item["metadata"]["name"]
        container = containers[0]["name"]
        try:
            rows.append(count_sockets(pod, container, rds_ip, port))
        except Exception as exc:  # noqa: BLE001 - 单个 Pod 失败不影响其他 Pod
            print(f"WARN: {pod}: {exc}", file=sys.stderr)
            rows.append({"pod": pod, "service": container, "error": str(exc)})

    payload = {
        "ts": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "rds_ip": rds_ip,
        "port": port,
        "pods": rows,
        "total_established": sum(r.get("established", 0) for r in rows),
    }
    text = json.dumps(payload, ensure_ascii=False, indent=2)
    if args.out:
        with open(args.out, "w", encoding="utf-8") as handle:
            handle.write(text + "\n")
    print(text)

    influx = os.environ.get("QL_INFLUX_URL", "")
    if influx:
        lines = [
            f'db_pod_sockets,pod={r["pod"]},service={r["service"]} '
            f'established={r.get("established", 0)}i,time_wait={r.get("time_wait", 0)}i,'
            f'close_wait={r.get("close_wait", 0)}i'
            for r in rows if "error" not in r
        ]
        if lines:
            req = urllib.request.Request(
                influx, data=("\n".join(lines) + "\n").encode("utf-8"), method="POST"
            )
            with urllib.request.urlopen(req, timeout=10) as resp:
                resp.read()
    return 0


if __name__ == "__main__":
    sys.exit(main())