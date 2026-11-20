# -*- coding: utf-8 -*-
"""阶段1预备：A 上准备拉通测试镜像并推入 Harbor library 项目。
逻辑：找本地小镜像(alpine/busybox 优先) -> 无则公网 pull -> tag 为 library/pulltest:20261106 -> push -> API 验证。
"""
import os
import sys
import paramiko

HOST = os.environ.get("SERVER_A_HOST", "121.41.221.253")
USER = os.environ.get("SERVER_A_USER", "root")
PASSWORD = os.environ.get("SERVER_A_PASSWORD", "oRzfPylFb5gpYIlA")
TEST_REF = "172.28.154.33:8088/library/pulltest:20261106"

PREP_SH = r"""#!/bin/bash
set -e
SRC="registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-mirrored-library-nginx-1.21.1-alpine"
echo "源镜像: $SRC"
docker tag "$SRC" """ + TEST_REF + r"""
echo "--- push ---"
docker push """ + TEST_REF + r"""
echo "--- API 验证 ---"
curl -s -o /dev/null -w 'pulltest 仓库存在性: HTTP %{http_code}\n' --max-time 8 \
  -u 'admin:Harbor@12345#' \
  'http://172.28.154.33:8088/api/v2.0/projects/library/repositories/pulltest'
echo "--- library 项目 public 状态 ---"
curl -s --max-time 8 -u 'admin:Harbor@12345#' \
  'http://172.28.154.33:8088/api/v2.0/projects/library' | grep -o '"public":"[a-z]*"' || true
echo DONE
"""


def main():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=20)
    sftp = client.open_sftp()
    with sftp.file("/tmp/prep_pulltest.sh", "w") as f:
        f.write(PREP_SH)
    _, stdout, stderr = client.exec_command("bash /tmp/prep_pulltest.sh", timeout=300)
    out = stdout.read().decode("utf-8", "replace")
    err = stderr.read().decode("utf-8", "replace")
    print(out)
    if err.strip():
        print("[stderr]", err[:1500])
    sftp.close()
    client.close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
