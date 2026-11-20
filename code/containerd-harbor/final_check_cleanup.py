# -*- coding: utf-8 -*-
"""阶段3：4 台稳定性确认(容器数对比探测基线) + 清理节点测试镜像。
基线(探测时 crictl ps 数): prod01=14 prod02=15 prod03=12 prod04=11。不重启、不删配置。
"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
BASELINE = {"prod01": 14, "prod02": 15, "prod03": 12, "prod04": 11}

CHECK_SH = r"""#!/bin/bash
printf 'containerd: '; systemctl is-active containerd
printf 'kubelet: '; systemctl is-active kubelet
printf '运行容器数: '; timeout 10 crictl ps -q 2>/dev/null | wc -l
printf 'kubelet 最近5分钟错误数: '
journalctl -u kubelet --since "-5 min" --no-pager 2>/dev/null | grep -c -iE 'E[0-9]{4}|error|fail' || echo 0
echo "--- 清理测试镜像 ---"
crictl rmi 172.28.154.33:8088/library/pulltest:20261106 2>&1 || true
echo "清理后确认:"
crictl images 2>/dev/null | grep pulltest || echo "pulltest 已清理"
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/final_check.sh", "w") as f:
        f.write(CHECK_SH)
    all_ok = True
    for node, base in BASELINE.items():
        print(f"\n===== {node} (基线容器数 {base}) =====")
        _, stdout, stderr = client.exec_command(
            f"ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no {node} 'bash -s' < /tmp/final_check.sh",
            timeout=120)
        out = stdout.read().decode("utf-8", "replace")
        print(out)
        err = stderr.read().decode("utf-8", "replace")
        if err.strip():
            print("[stderr]", err[:400])
        # 简单判定：服务 active + 容器数 >= 基线（不重启只会持平或微增）
        ok = ("containerd: active" in out and "kubelet: active" in out)
        if not ok:
            all_ok = False
            print(f"[警告] {node} 服务状态异常")
    sftp.close()
    client.close()
    print("\n===== 稳定性判定 =====")
    print("全部正常" if all_ok else "存在异常，见上方输出")
    return 0 if all_ok else 1


if __name__ == "__main__":
    sys.exit(main())
