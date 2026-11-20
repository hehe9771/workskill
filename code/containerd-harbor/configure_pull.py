# -*- coding: utf-8 -*-
"""阶段1：逐台写入 containerd hosts.toml（免重启路径）+ crictl pull 拉通测试。
用法: python configure_pull.py prod01 prod02 ...  （不传参数则报错退出，防误跑全部）
config_path 已存在生效中(探测确认)，写目录文件免重启；若 crictl pull 验证目录未热加载，仅作报告，等待人工决策再重启。
"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
TEST_IMAGE = "172.28.154.33:8088/library/pulltest:20261106"

PROVISION_SH = r"""#!/bin/bash
HOST_DIR='/etc/containerd/certs.d/172.28.154.33:8088'
echo "--- 写入 hosts.toml ---"
mkdir -p "$HOST_DIR"
cat > "$HOST_DIR/hosts.toml" <<'EOF'
server = "http://172.28.154.33:8088"

[host."http://172.28.154.33:8088"]
  capabilities = ["pull", "resolve"]
EOF
echo "hosts.toml 内容:"
cat "$HOST_DIR/hosts.toml"
echo "--- crictl pull(匿名, library 为 public 项目) ---"
if crictl pull "172.28.154.33:8088/library/pulltest:20261106" 2>&1; then
  echo "PULL_OK_ANON"
else
  echo "[fallback] 匿名失败, 带凭据重试:"
  if crictl pull --creds 'admin:Harbor@12345#' "172.28.154.33:8088/library/pulltest:20261106" 2>&1; then
    echo "PULL_OK_CREDS"
  else
    echo "PULL_FAILED"
  fi
fi
echo "--- 本机镜像确认 ---"
crictl images 2>/dev/null | grep pulltest || echo "未在 crictl images 中找到 pulltest"
"""


def main():
    nodes = sys.argv[1:]
    if not nodes:
        print("必须显式指定节点，如: configure_pull.py prod01")
        return 1
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/provision_hosts_toml.sh", "w") as f:
        f.write(PROVISION_SH)
    results = {}
    for node in nodes:
        print(f"\n{'=' * 25} {node} {'=' * 25}")
        _, stdout, stderr = client.exec_command(
            f"ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no {node} 'bash -s' "
            f"< /tmp/provision_hosts_toml.sh", timeout=180)
        out = stdout.read().decode("utf-8", "replace")
        err = stderr.read().decode("utf-8", "replace")
        print(out)
        if err.strip():
            print("[stderr]", err[:600])
        results[node] = ("PULL_FAILED" not in out) and ("PULL_OK" in out)
        if not results[node]:
            print(f"[中止规则] {node} 拉通失败，停止后续节点。")
            break
    sftp.close()
    client.close()
    print("\n===== 汇总 =====")
    for n, ok in results.items():
        print(f"{n}: {'拉通成功' if ok else '失败'}")
    return 0 if all(results.values()) else 1


if __name__ == "__main__":
    sys.exit(main())
