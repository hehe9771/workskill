# -*- coding: utf-8 -*-
"""同步 Rancher 系统 chart 所需镜像：A 机本地镜像 -> ACR -> Rancher local k3s + prod01-04。

只处理缺失的镜像；已存在则跳过。凭据全部来自环境变量。
用法：
    SERVER_A_PASSWORD=... ACR_PASSWORD=... python sync_rancher_system_images.py
"""
from __future__ import annotations

import os
import sys

import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "")
ACR_HOST = os.environ.get("ACR_HOST", "registry.cn-beijing.aliyuncs.com")
ACR_REPO = os.environ.get("ACR_REPO", "fhzb-hubdocker/hubdocker")
ACR_USER = os.environ.get("ACR_USER", "hnfhzb")
ACR_PASS = os.environ.get("ACR_PASSWORD", "")
NODES = ["prod01", "prod02", "prod03", "prod04"]
K3S_CTR = "docker exec inspiring_sammet ctr -n k8s.io --address /run/k3s/containerd/containerd.sock"

# (A 机本地源镜像, 目标 docker.io 原名, ACR tag)
IMAGES = [
    ("registry.cn-hangzhou.aliyuncs.com/rancher/fleet:v0.12.2",
     "docker.io/rancher/fleet:v0.12.2", "rancher-fleet-v0.12.2"),
    ("registry.cn-hangzhou.aliyuncs.com/rancher/fleet-agent:v0.12.2",
     "docker.io/rancher/fleet-agent:v0.12.2", "rancher-fleet-agent-v0.12.2"),
    ("registry.cn-hangzhou.aliyuncs.com/rancher/mirrored-cluster-api-controller:v1.9.5",
     "docker.io/rancher/mirrored-cluster-api-controller:v1.9.5",
     "rancher-mirrored-cluster-api-controller-v1.9.5"),
    ("docker.m.daocloud.io/rancher/remotedialer-proxy:v0.4.7",
     "docker.io/rancher/remotedialer-proxy:v0.4.7", "rancher-remotedialer-proxy-v0.4.7"),
    ("registry.cn-hangzhou.aliyuncs.com/rancher/system-upgrade-controller:v0.15.2",
     "docker.io/rancher/system-upgrade-controller:v0.15.2",
     "rancher-system-upgrade-controller-v0.15.2"),
    ("registry.cn-hangzhou.aliyuncs.com/rancher/kubectl:v1.32.2",
     "docker.io/rancher/kubectl:v1.32.2", "rancher-kubectl-v1.32.2"),
    # ACR 已有，无需再推，仅同步到节点/本地
    ("", "docker.io/rancher/rancher-webhook:v0.7.1", "rancher-rancher-webhook-v0.7.1"),
    ("", "docker.io/rancher/rancher-agent:v2.11.1", "rancher-rancher-agent-v2.11.1"),
]


def run(client: paramiko.SSHClient, cmd: str, timeout: int) -> str:
    _, stdout, stderr = client.exec_command(cmd, timeout=timeout)
    out = stdout.read().decode("utf-8", "replace")
    err = stderr.read().decode("utf-8", "replace")
    return (out + err).strip()


def push_to_acr(client: paramiko.SSHClient) -> None:
    print("\n===== 1. A 机 -> ACR =====", flush=True)
    login = f"echo '{ACR_PASS}' | docker login {ACR_HOST} -u {ACR_USER} --password-stdin 2>&1 | tail -1"
    print(run(client, login, 60), flush=True)
    for src, _, tag in IMAGES:
        ref = f"{ACR_HOST}/{ACR_REPO}:{tag}"
        if not src:
            print(f"[skip] {tag}（ACR 已有，无需推送）", flush=True)
            continue
        exists = run(client, f"docker image inspect '{src}' >/dev/null 2>&1 && echo YES || echo NO", 30)
        if exists != "YES":
            print(f"[skip] {tag}（A 机无源镜像 {src}）", flush=True)
            continue
        print(f"[push] {src} -> {ref}", flush=True)
        out = run(client, f"docker tag '{src}' '{ref}' && docker push '{ref}' 2>&1 | tail -2", 900)
        print("  " + out.replace("\n", "\n  "), flush=True)
    run(client, f"docker logout {ACR_HOST} >/dev/null 2>&1; echo done", 30)


def sync_target(client: paramiko.SSHClient, ctr_cmd: str, label: str, host: str | None) -> list[str]:
    """在目标 containerd 中拉取 ACR 镜像并打 docker.io 原名 tag。返回失败列表。"""
    failed = []
    print(f"\n===== 同步到 {label} =====", flush=True)
    for _, target, tag in IMAGES:
        ref = f"{ACR_HOST}/{ACR_REPO}:{tag}"
        cmd = f"{ctr_cmd} images pull --user '{ACR_USER}:{ACR_PASS}' '{ref}' >/dev/null 2>&1; {ctr_cmd} images ls -q name=='{target}'"
        if host:
            cmd = (f"ssh -o StrictHostKeyChecking=no -o ConnectTimeout=8 {host} "
                   f"\"ctr -n k8s.io images pull --user '{ACR_USER}:{ACR_PASS}' '{ref}' >/dev/null 2>&1; "
                   f"ctr -n k8s.io images ls -q name=={target}\"")
        out = run(client, cmd + " 2>&1 | tail -1", 600)
        if target in out:
            print(f"  [ok] {target}", flush=True)
            continue
        # 拉取成功但未打 tag，或拉取失败：尝试打 tag 后再判断
        if host:
            tag_cmd = (f"ssh -o StrictHostKeyChecking=no -o ConnectTimeout=8 {host} "
                       f"\"ctr -n k8s.io images tag '{ref}' '{target}' >/dev/null 2>&1; "
                       f"ctr -n k8s.io images ls -q name=={target}\"")
        else:
            tag_cmd = f"{ctr_cmd} images tag '{ref}' '{target}' >/dev/null 2>&1; {ctr_cmd} images ls -q name=='{target}'"
        out2 = run(client, tag_cmd + " 2>&1 | tail -1", 120)
        if target in out2:
            print(f"  [ok] {target}", flush=True)
        else:
            print(f"  [FAIL] {target}  (pull+tag 未成功, 输出: {out2[:120]})", flush=True)
            failed.append(target)
    return failed


def main() -> int:
    if not PASSWORD or not ACR_PASS:
        print("缺少 SERVER_A_PASSWORD / ACR_PASSWORD 环境变量", file=sys.stderr)
        return 2
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    try:
        push_to_acr(client)
        failed = sync_target(client, K3S_CTR, "Rancher local 集群 (k3s)", None)
        for n in NODES:
            failed += sync_target(client, "", n, n)
    finally:
        client.close()
    print("\n===== 结果 =====", flush=True)
    if failed:
        print("未完成:", failed)
        return 1
    print("全部镜像已就位")
    return 0


if __name__ == "__main__":
    sys.exit(main())