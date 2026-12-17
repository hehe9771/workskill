#!/usr/bin/env bash
# validate-backup.sh - 验证备份归档完整性
# 检查归档文件是否存在、大小合理、可解压。

set -euo pipefail

ARCHIVE_PATH="${1:-}"

if [ -z "$ARCHIVE_PATH" ]; then
    SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
    SKILL_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

    # 环境变量未设置时，从 .env 读取 BFDATA_OUTPUT_DIR（与 bfdata.py 的配置源保持一致）
    if [ -z "${BFDATA_OUTPUT_DIR:-}" ]; then
        ENV_FILE="${BFDATA_ENV_PATH:-$SKILL_ROOT/assets/static/.env}"
        if [ -f "$ENV_FILE" ]; then
            BFDATA_OUTPUT_DIR="$(grep -E '^BFDATA_OUTPUT_DIR=' "$ENV_FILE" | tail -1 | cut -d= -f2- | tr -d '\r')"
        fi
    fi
    BACKUP_DIR="${BFDATA_OUTPUT_DIR:-$SKILL_ROOT/../backup}"

    LATEST=$(find "$BACKUP_DIR" -name "bfdata-backup-*" -type f 2>/dev/null | sort -r | head -1)
    if [ -z "$LATEST" ]; then
        echo "[ERROR] 未找到备份归档" >&2
        exit 1
    fi
    ARCHIVE_PATH="$LATEST"
fi

# 通过环境变量传递路径（避免 Windows 路径转义问题）
export _BFDATA_ARCHIVE_PATH="$ARCHIVE_PATH"
PYTHON_CMD="${BFDATA_PYTHON:-python}"

$PYTHON_CMD -c "
import os, sys, shutil, subprocess, tarfile

path = os.environ['_BFDATA_ARCHIVE_PATH']

if not os.path.isfile(path):
    print(f'[FAIL] 文件不存在: {path}')
    sys.exit(1)

size = os.path.getsize(path)
if size == 0:
    print('[FAIL] 归档为空')
    sys.exit(1)

mb = round(size / 1048576, 1)
print(f'[OK] 文件大小: {mb} MB')


def find_7z():
    exe = os.environ.get('BFDATA_7Z') or shutil.which('7z') or shutil.which('7z.exe')
    if exe:
        return exe
    for c in (r'C:\Program Files\7-Zip\7z.exe', r'C:\Program Files (x86)\7-Zip\7z.exe'):
        if os.path.isfile(c):
            return c
    return None


MANIFEST = 'BACKUP-MANIFEST.md'

if path.lower().endswith('.7z'):
    exe = find_7z()
    if not exe:
        print('[FAIL] 未找到 7z 可执行文件，无法验证 7z 归档')
        sys.exit(1)
    # 7z t 会完整解压校验（固实归档较慢，但能真正验证可解压）
    r = subprocess.run([exe, 't', path], capture_output=True, text=True, errors='replace')
    if r.returncode != 0:
        print('[FAIL] 归档损坏:')
        print((r.stdout or '')[-1500:])
        sys.exit(1)
    summary = [ln for ln in (r.stdout or '').splitlines() if 'files' in ln and 'folders' in ln]
    if summary:
        print(f'[OK] {\" \".join(summary[-1].split())}')
    print('[OK] 7z 完整性校验通过')

    # 检查归档根目录的备份说明文件
    lr = subprocess.run([exe, 'l', '-ba', '-slt', path], capture_output=True, text=True, errors='replace')
    if lr.returncode != 0:
        print('[FAIL] 无法列出归档条目')
        sys.exit(1)
    paths = {ln.strip() for ln in (lr.stdout or '').splitlines()}
    if f'Path = {MANIFEST}' not in paths:
        print(f'[FAIL] 归档缺少 {MANIFEST}')
        sys.exit(1)
    print(f'[OK] 说明文件: {MANIFEST}')
else:
    try:
        with tarfile.open(path, 'r:gz') as t:
            members = t.getmembers()
            names = [m.name for m in members]
            print(f'[OK] 归档条目: {len(members)} 个文件')
            top = sorted(set(n.split('/')[0] for n in names if n != MANIFEST))
            print(f'[OK] 归档顶层: {\", \".join(top)}')
            if MANIFEST not in names:
                print(f'[FAIL] 归档缺少 {MANIFEST}')
                sys.exit(1)
            print(f'[OK] 说明文件: {MANIFEST}')
    except SystemExit:
        raise
    except Exception as e:
        print(f'[FAIL] 归档损坏: {e}')
        sys.exit(1)

print(f'[OK] 备份验证通过: {path}')
" 2>&1
