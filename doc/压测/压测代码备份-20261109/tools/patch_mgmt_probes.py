#!/usr/bin/env python3
"""给 Spring Boot Deployment 增加独立管理端口，并把三个探针切到该端口。

用法:
  python patch_mgmt_probes.py ql-web-app ql-member-app
  python patch_mgmt_probes.py --netty ql-gateway-app
  python patch_mgmt_probes.py --no-tomcat ql-gateway-app

默认按 Tomcat 服务处理（额外设置 Tomcat 线程/accept 参数）。
"""
from __future__ import annotations

import argparse
import json
import os
import subprocess
import sys

NS = os.environ.get("K8S_NAMESPACE", "snowy-cloud")
KC = os.environ.get("KUBECONFIG", "conf/kubeconfig-snowy.yaml")
MGMT_PORT = int(os.environ.get("MGMT_PORT", "19001"))


def kubectl(args: list[str], timeout: int = 30) -> str:
    cmd = ["kubectl", "--kubeconfig", KC] + args
    proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    if proc.returncode != 0:
        raise RuntimeError(f"kubectl failed: {' '.join(cmd)}\n{proc.stderr}")
    return proc.stdout


def patch_one(name: str, tomcat: bool) -> None:
    deploy = json.loads(kubectl(["get", "deploy", name, "-n", NS, "-o", "json"]))
    container = deploy["spec"]["template"]["spec"]["containers"][0]
    env_names = {e["name"] for e in container.get("env", [])}
    ports = container.get("ports", [])

    ops: list[dict] = []
    def add_env(key: str, value: str) -> None:
        if key not in env_names:
            ops.append({"op": "add", "path": "/spec/template/spec/containers/0/env/-",
                        "value": {"name": key, "value": value}})

    add_env("MANAGEMENT_SERVER_PORT", str(MGMT_PORT))
    add_env("MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE", "health,info")
    if tomcat:
        add_env("MANAGEMENT_SERVER_TOMCAT_THREADS_MAX", "32")
        add_env("SERVER_TOMCAT_THREADS_MAX", "400")
        add_env("SERVER_TOMCAT_ACCEPT_COUNT", "1000")

    if not any(p.get("containerPort") == MGMT_PORT for p in ports):
        ops.append({"op": "add", "path": "/spec/template/spec/containers/0/ports/-",
                    "value": {"name": "management", "containerPort": MGMT_PORT, "protocol": "TCP"}})

    for probe in ("livenessProbe", "readinessProbe", "startupProbe"):
        p = container.get(probe)
        if not p or "httpGet" not in p:
            print(f"WARN: {name} {probe} missing or not httpGet; skipped", file=sys.stderr)
            continue
        base = f"/spec/template/spec/containers/0/{probe}"
        ops.append({"op": "replace", "path": base + "/httpGet/port", "value": MGMT_PORT})
        ops.append({"op": "replace", "path": base + "/timeoutSeconds", "value": 10})
        ops.append({"op": "replace", "path": base + "/failureThreshold", "value": 6})

    if not ops:
        print(f"{name}: already configured, skip")
        return
    print(f"{name}: patching ({'tomcat' if tomcat else 'netty'}), ops={len(ops)}")
    kubectl(["patch", "deploy", name, "-n", NS, "--type=json", "-p", json.dumps(ops)])
    kubectl(["rollout", "status", f"deploy/{name}", "-n", NS, "--timeout=420s"], timeout=450)
    ready = kubectl([
        "get", "pods", "-n", NS, "-l", f"app.kubernetes.io/name={name}",
        "--no-headers",
    ])
    print(ready.rstrip())


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("deployments", nargs="+")
    parser.add_argument("--no-tomcat", action="store_true", help="Netty/WebFlux 服务（如 gateway）")
    args = parser.parse_args()
    for name in args.deployments:
        patch_one(name, tomcat=not args.no_tomcat)
    return 0


if __name__ == "__main__":
    sys.exit(main())