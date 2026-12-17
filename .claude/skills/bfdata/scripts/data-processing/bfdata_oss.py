#!/usr/bin/env python3
"""bfdata_oss.py - 归档上传 OSS：优先 oss2，缺失时回退 oss-helper.js。"""

import os
import shutil
import subprocess
import sys
import traceback
from pathlib import Path

SKILL_ROOT = Path(__file__).resolve().parents[2]


def _find_node() -> str:
    for name in ("node", "node.exe"):
        found = shutil.which(name)
        if found:
            return found
    return ""


def upload_to_oss(archive_path: str, oss_key: str) -> bool:
    """上传归档文件到 OSS。"""
    required_vars = ["OSS_ENDPOINT", "OSS_ACCESS_KEY_ID", "OSS_ACCESS_KEY_SECRET", "OSS_BUCKET"]
    missing = [v for v in required_vars if not os.environ.get(v)]
    if missing:
        print(f"[WARN] OSS 配置缺失，跳过上传: {', '.join(missing)}", file=sys.stderr)
        return False

    try:
        import oss2
    except ImportError:
        print("[WARN] oss2 库未安装，尝试使用 oss-helper.js", file=sys.stderr)
        return _upload_via_oss_helper(archive_path, oss_key)

    try:
        auth = oss2.Auth(os.environ["OSS_ACCESS_KEY_ID"], os.environ["OSS_ACCESS_KEY_SECRET"])
        endpoint = os.environ["OSS_ENDPOINT"]
        if not endpoint.startswith(("http://", "https://")):
            endpoint = f"https://{endpoint}"
        bucket = oss2.Bucket(auth, endpoint, os.environ["OSS_BUCKET"])

        file_size = os.path.getsize(archive_path)
        file_size_mb = round(file_size / (1024 * 1024), 1)
        print(f"[INFO] 上传到 OSS: {oss_key} ({file_size_mb} MB)")

        # OSS 单次 PutObject 上限 5GB，超过必须走分片上传；
        # ResumableStore 落在归档同目录，中断后重跑可断点续传
        store = oss2.ResumableStore(root=os.path.join(os.path.dirname(archive_path), ".oss-resume"))
        last_pct = {"value": -1}

        def _progress(consumed: int, total: int) -> None:
            pct = int(consumed * 100 / total) if total else 0
            if pct >= last_pct["value"] + 5:
                last_pct["value"] = pct
                print(f"[INFO] OSS 上传进度: {pct}% ({consumed // (1024 * 1024)}/{total // (1024 * 1024)} MB)", flush=True)

        oss2.resumable_upload(bucket, oss_key, archive_path, store=store, progress_callback=_progress)
        print(f"[OK] OSS 上传成功: {oss_key}")
        return True
    except (oss2.exceptions.OssError, oss2.exceptions.RequestError, OSError) as e:
        print(f"[ERROR] OSS 上传失败: {e}", file=sys.stderr)
        traceback.print_exc(file=sys.stderr)
        return False


def _upload_via_oss_helper(archive_path: str, oss_key: str) -> bool:
    """通过 oss-helper.js 上传到 OSS。"""
    oss_helper = os.environ.get("BFDATA_OSS_HELPER", str(SKILL_ROOT.parent / "config" / "oss-helper.js"))
    if not Path(oss_helper).exists():
        print(f"[ERROR] OSS helper 不存在: {oss_helper}", file=sys.stderr)
        return False

    node = _find_node()
    if not node:
        print("[ERROR] Node.js 未安装，无法使用 OSS helper", file=sys.stderr)
        return False

    try:
        result = subprocess.run(
            [node, oss_helper, "upload", archive_path, oss_key],
            capture_output=True,
            text=True,
            timeout=600,
        )
        if result.returncode != 0:
            print(f"[ERROR] OSS helper 上传失败:\n{result.stderr}", file=sys.stderr)
            return False
        print(f"[OK] OSS helper 上传成功: {oss_key}")
        return True
    except (OSError, subprocess.TimeoutExpired) as e:
        print(f"[ERROR] OSS helper 异常: {e}", file=sys.stderr)
        traceback.print_exc(file=sys.stderr)
        return False