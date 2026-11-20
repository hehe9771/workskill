#!/usr/bin/env python3
"""采集 snowy-cloud Pod 的容器 CPU/内存/重启指标（Prometheus 只读）。

环境变量：
  PROM_URL       默认 http://127.0.0.1:9090
  K8S_NAMESPACE  默认 snowy-cloud
  QL_INFLUX_URL  可选，写入 k8s_pod 测量

用法：
  python collect_k8s_metrics.py [--out result.json]
"""
from __future__ import annotations

import argparse
import json
import os
import sys
import time
import urllib.parse
import urllib.request

PROM_URL = os.environ.get("PROM_URL", "http://127.0.0.1:9090").rstrip("/")
NAMESPACE = os.environ.get("K8S_NAMESPACE", "snowy-cloud")
POD_PREFIX = os.environ.get("POD_PREFIX", "")


def query(expr: str) -> list[dict]:
    url = f"{PROM_URL}/api/v1/query?" + urllib.parse.urlencode({"query": expr})
    with urllib.request.urlopen(url, timeout=15) as resp:
        payload = json.load(resp)
    if payload.get("status") != "success":
        raise RuntimeError(f"Prometheus query failed: {expr}: {payload}")
    return payload["data"]["result"]


def by_pod(expr: str, field: str, aggregate: str = "sum") -> dict[str, float]:
    rows = query(expr)
    result: dict[str, float] = {}
    for row in rows:
        pod = row["metric"].get("pod", "")
        if not pod:
            continue
        result[pod] = float(row["value"][1])
    return result


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", help="write JSON to this file")
    args = parser.parse_args()

    cpu = by_pod(
        f'sum(rate(container_cpu_usage_seconds_total{{namespace="{NAMESPACE}",container!=""}}[1m])) by (pod)',
        "cpu_cores",
    )
    mem = by_pod(
        f'sum(container_memory_working_set_bytes{{namespace="{NAMESPACE}",container!=""}}) by (pod)',
        "mem_bytes",
    )
    restarts = by_pod(
        f'sum(kube_pod_container_status_restarts_total{{namespace="{NAMESPACE}"}}) by (pod)',
        "restarts",
    )
    mem_limit = by_pod(
        f'max(kube_pod_container_resource_limits{{namespace="{NAMESPACE}",resource="memory"}}) by (pod)',
        "mem_limit_bytes",
    )
    cpu_limit = by_pod(
        f'max(kube_pod_container_resource_limits{{namespace="{NAMESPACE}",resource="cpu"}}) by (pod)',
        "cpu_limit_cores",
    )

    pods: dict[str, dict] = {}
    for pod in sorted(set(cpu) | set(mem) | set(restarts) | set(mem_limit) | set(cpu_limit)):
        if POD_PREFIX and not pod.startswith(POD_PREFIX):
            continue
        mem_bytes = mem.get(pod, 0.0)
        limit = mem_limit.get(pod, 0.0)
        pods[pod] = {
            "cpu_cores": round(cpu.get(pod, 0.0), 4),
            "cpu_limit_cores": round(cpu_limit.get(pod, 0.0), 4),
            "mem_bytes": int(mem_bytes),
            "mem_limit_bytes": int(limit),
            "mem_pct": round(mem_bytes / limit * 100, 2) if limit else None,
            "restarts": int(restarts.get(pod, 0)),
        }

    payload = {
        "ts": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "prom_url": PROM_URL,
        "namespace": NAMESPACE,
        "pods": pods,
    }
    text = json.dumps(payload, ensure_ascii=False, indent=2)
    if args.out:
        with open(args.out, "w", encoding="utf-8") as handle:
            handle.write(text + "\n")
    print(text)

    influx = os.environ.get("QL_INFLUX_URL", "")
    if influx and pods:
        lines = []
        for pod, row in pods.items():
            lines.append(
                f'k8s_pod,pod={pod},namespace={NAMESPACE} '
                f'cpu_cores={row["cpu_cores"]},mem_bytes={row["mem_bytes"]}i,'
                f'mem_limit_bytes={row["mem_limit_bytes"]}i,restarts={row["restarts"]}i'
            )
        data = ("\n".join(lines) + "\n").encode("utf-8")
        req = urllib.request.Request(influx, data=data, method="POST")
        with urllib.request.urlopen(req, timeout=10) as resp:
            resp.read()
    return 0


if __name__ == "__main__":
    sys.exit(main())