#!/usr/bin/env python3
"""
bfdata.py - 跨平台数据备份脚本

从 .env 和 backup-config 读取配置，备份指定目录为 7z/tar 归档，
可选上传到 OSS。零硬编码，全环境变量驱动。
"""

import os
import re
import sys
import json
import shutil
import sqlite3
import subprocess
import tarfile
import tempfile
import traceback
from dataclasses import dataclass
from pathlib import Path
from datetime import datetime, timezone
from typing import Optional, List, Tuple, Literal, Set, Dict

from dotenv import load_dotenv

# ---------------------------------------------------------------------------
# 默认排除目录（不会被备份）
# 可通过环境变量 BFDATA_EXCLUDE 覆盖（逗号分隔的目录名列表）
# ---------------------------------------------------------------------------
DEFAULT_EXCLUDE_DIRS = [
    "node_modules",
    ".tmp",
    ".git",
    "__pycache__",
    ".venv",
    "venv",
    ".tox",
    ".mypy_cache",
    ".pytest_cache",
    ".idea",
    ".vscode",
    "dist",
    "build",
    ".next",
    ".nuxt",
    ".cache",
]


@dataclass(frozen=True)
class SourceSpec:
    """备份源描述。snapshot 为空表示直接归档；"sqlite" 表示先做一致性快照。"""

    path: str
    name: str = ""
    snapshot: str = ""


def get_exclude_patterns() -> Set[str]:
    """获取排除目录名集合，合并默认值和环境变量 BFDATA_EXCLUDE。"""
    patterns = set(DEFAULT_EXCLUDE_DIRS)
    env_exclude = os.environ.get("BFDATA_EXCLUDE", "")
    if env_exclude:
        patterns.update(p.strip() for p in env_exclude.split(",") if p.strip())
    return patterns

# ---------------------------------------------------------------------------
# 路径推断：从脚本自身位置推导技能根目录，支持跨平台
# ---------------------------------------------------------------------------
SCRIPT_DIR = Path(__file__).resolve().parent
SKILL_ROOT = SCRIPT_DIR.parent.parent

# 默认配置文件路径（相对技能根目录）
DEFAULT_ENV_PATH = SKILL_ROOT / "assets" / "static" / ".env"
DEFAULT_CONFIG_PATH = SKILL_ROOT / "assets" / "configs" / "backup-config.json"

# ---------------------------------------------------------------------------
# 加载配置
# ---------------------------------------------------------------------------

def load_env():
    """加载环境变量，优先使用 BFDATA_ENV_PATH 环境变量指定的路径。"""
    env_path = os.environ.get("BFDATA_ENV_PATH")
    if env_path and Path(env_path).exists():
        load_dotenv(env_path, override=True)
    elif DEFAULT_ENV_PATH.exists():
        load_dotenv(DEFAULT_ENV_PATH, override=True)

def load_backup_config():
    """加载备份配置 JSON。"""
    config_path = os.environ.get("BFDATA_CONFIG_PATH", str(DEFAULT_CONFIG_PATH))
    if not Path(config_path).exists():
        print(f"[WARN] 备份配置文件不存在: {config_path}，使用默认配置", file=sys.stderr)
        return {"sources": [], "compress_cmd": "auto"}
    try:
        with open(config_path, "r", encoding="utf-8") as f:
            return json.load(f)
    except json.JSONDecodeError as e:
        print(f"[ERROR] 配置文件 JSON 格式错误: {e}", file=sys.stderr)
        sys.exit(1)

# ---------------------------------------------------------------------------
# 工具函数
# ---------------------------------------------------------------------------

def find_executable(name: str) -> Optional[str]:
    """在 PATH 中查找可执行文件；Windows 下额外检查 7-Zip 默认安装目录。"""
    path = shutil.which(name)
    if path:
        return path
    # Windows: 尝试 .exe 后缀
    if sys.platform == "win32":
        path = shutil.which(f"{name}.exe")
        if path:
            return path
        # 7-Zip 安装后默认不进 PATH，这里补上常见安装位置
        for base in (r"C:\Program Files\7-Zip", r"C:\Program Files (x86)\7-Zip"):
            candidate = Path(base) / f"{name}.exe"
            if candidate.is_file():
                return str(candidate)
    return None

VALID_COMPRESSORS: Tuple[str, ...] = ("7z", "tar")

def get_compressor() -> Literal["7z", "tar"]:
    """根据可用工具自动选择压缩命令。"""
    cfg_cmd = os.environ.get("BFDATA_COMPRESS_CMD", "auto")
    if cfg_cmd != "auto":
        if cfg_cmd not in VALID_COMPRESSORS:
            print(f"[ERROR] 不支持的压缩工具: {cfg_cmd}，可选: {', '.join(VALID_COMPRESSORS)}", file=sys.stderr)
            sys.exit(1)
        exe = find_executable(cfg_cmd)
        if exe:
            return cfg_cmd
        print(f"[ERROR] 指定的压缩工具 '{cfg_cmd}' 不可用", file=sys.stderr)
        sys.exit(1)

    if find_executable("7z"):
        return "7z"
    if find_executable("tar"):
        return "tar"
    print("[ERROR] 未找到 7z 或 tar，请安装其中之一", file=sys.stderr)
    sys.exit(1)

def build_source_specs(config: dict) -> List[SourceSpec]:
    """合并配置文件和 BFDATA_SOURCES 环境变量中的备份源。"""
    specs: List[SourceSpec] = []
    for src in config.get("sources", []):
        if isinstance(src, dict):
            path = src.get("path", "")
            if path:
                specs.append(
                    SourceSpec(
                        path=path,
                        name=src.get("name", ""),
                        snapshot=src.get("snapshot", ""),
                    )
                )
        elif isinstance(src, str):
            specs.append(SourceSpec(path=src))

    env_sources = os.environ.get("BFDATA_SOURCES", "")
    if not env_sources:
        return specs

    try:
        parsed = json.loads(env_sources)
    except json.JSONDecodeError:
        parsed = [s.strip() for s in env_sources.split(",") if s.strip()]
    if isinstance(parsed, str):
        parsed = [parsed]
    for src in parsed:
        if isinstance(src, str) and src:
            specs.append(SourceSpec(path=src))
    return specs


def resolve_sources(specs: List[SourceSpec]) -> List[Tuple[SourceSpec, Path]]:
    """展开、验证并去重源路径；同一路径优先保留带 snapshot 的配置。"""
    by_path: Dict[Path, SourceSpec] = {}
    for spec in specs:
        # 在展开前检查原始路径中的遍历字符
        if ".." in spec.path:
            print(f"[ERROR] 拒绝路径遍历尝试: {spec.path}", file=sys.stderr)
            sys.exit(1)
        expanded = os.path.expandvars(os.path.expanduser(spec.path))
        p = Path(expanded)
        if not p.exists():
            print(f"[WARN] 源路径不存在，跳过: {expanded}", file=sys.stderr)
            continue
        resolved = p.resolve()
        existing = by_path.get(resolved)
        if existing is None or (spec.snapshot and not existing.snapshot):
            by_path[resolved] = spec
    return [(spec, path) for path, spec in by_path.items()]


def snapshot_sqlite(src: Path, dest: Path) -> None:
    """用 SQLite backup API 生成一致性快照，包含 WAL 中已提交的数据。"""
    dest.parent.mkdir(parents=True, exist_ok=True)
    src_conn = sqlite3.connect(f"{src.as_uri()}?mode=ro", uri=True)
    try:
        dst_conn = sqlite3.connect(str(dest))
        try:
            src_conn.backup(dst_conn)
        finally:
            dst_conn.close()
    finally:
        src_conn.close()
    if not dest.is_file() or dest.stat().st_size == 0:
        raise OSError(f"SQLite 快照为空: {dest}")
    print(f"[INFO] SQLite 快照: {src} -> {dest}")


def cleanup_staging(staging_root: Optional[Path]) -> None:
    """清理快照临时目录；清理失败只告警，不改变备份结果。"""
    if staging_root is None or not staging_root.exists():
        return
    try:
        shutil.rmtree(staging_root)
    except OSError as e:
        print(f"[WARN] 清理临时快照目录失败: {staging_root}: {e}", file=sys.stderr)


def prepare_snapshot_sources(
    valid_sources: List[Tuple[SourceSpec, Path]],
) -> Tuple[List[str], Optional[Path]]:
    """为 snapshot 源创建临时归档目录，返回待归档目录列表和临时根目录。"""
    snapshot_sources = [(spec, path) for spec, path in valid_sources if spec.snapshot]
    if not snapshot_sources:
        return [], None

    staging_root = Path(tempfile.mkdtemp(prefix="bfdata-snap-"))
    archive_dirs: List[str] = []
    try:
        for spec, path in snapshot_sources:
            if spec.snapshot != "sqlite":
                raise ValueError(f"不支持的快照类型: {spec.snapshot} (源: {path})")
            if not path.is_file():
                raise ValueError(f"SQLite 快照源不是文件: {path}")
            group = re.sub(r"[^A-Za-z0-9._-]+", "_", spec.name or f"{path.stem}-snapshot")
            dest_dir = staging_root / group
            snapshot_sqlite(path, dest_dir / path.name)
            if str(dest_dir) not in archive_dirs:
                archive_dirs.append(str(dest_dir))
    except (OSError, sqlite3.Error, ValueError) as e:
        print(f"[ERROR] 创建 SQLite 快照失败: {e}", file=sys.stderr)
        traceback.print_exc(file=sys.stderr)
        cleanup_staging(staging_root)
        sys.exit(1)
    return archive_dirs, staging_root

# ---------------------------------------------------------------------------
# 核心功能
# ---------------------------------------------------------------------------

def create_archive(compressor: Literal["7z", "tar"], sources: List[str], output_dir: str, timestamp: str) -> Optional[str]:
    """创建压缩包，返回归档文件路径。"""
    os.makedirs(output_dir, exist_ok=True)
    ext = "7z" if compressor == "7z" else "tar.gz"
    archive_name = f"bfdata-backup-{timestamp}.{ext}"
    archive_path = os.path.join(output_dir, archive_name)

    print(f"[INFO] 创建归档: {archive_name}")
    print(f"[INFO] 压缩工具: {compressor}")
    print(f"[INFO] 源数量: {len(sources)}")

    if compressor == "tar":
        return _create_tar(sources, archive_path)
    else:
        return _create_7z(sources, archive_path)

def _create_tar(sources: List[str], archive_path: str) -> Optional[str]:
    """使用 Python 内置 tarfile 模块创建归档（跨平台，无需 shell）。"""
    exclude_dirs = get_exclude_patterns()
    if exclude_dirs:
        print(f"[INFO] 排除目录: {', '.join(sorted(exclude_dirs))}")

    def _filter(tarinfo: tarfile.TarInfo):
        """过滤掉排除目录中的文件/目录。"""
        parts = set(tarinfo.name.replace("\\", "/").split("/"))
        if parts & exclude_dirs:
            return None
        return tarinfo

    try:
        with tarfile.open(archive_path, "w:gz") as tar:
            for src in sources:
                src_path = Path(src)
                arcname = src_path.name
                print(f"[INFO] 添加: {src}")
                tar.add(src, arcname=arcname, recursive=True, filter=_filter)
        print(f"[OK] 归档已创建: {archive_path}")
        return archive_path
    except (OSError, tarfile.TarError) as e:
        print(f"[ERROR] 压缩异常: {e}", file=sys.stderr)
        traceback.print_exc(file=sys.stderr)
        return None

def _create_7z(sources: List[str], archive_path: str) -> Optional[str]:
    """使用 7z 创建归档。"""
    exe = find_executable("7z")
    if not exe:
        print("[ERROR] 7z 可执行文件未找到", file=sys.stderr)
        return None

    exclude_dirs = get_exclude_patterns()
    cmd = [exe, "a", "-t7z", "-mx=5"]
    if exclude_dirs:
        print(f"[INFO] 排除目录: {', '.join(sorted(exclude_dirs))}")
        for d in sorted(exclude_dirs):
            # 7z 要求 -xr!<pattern> 是同一个参数，拆成两个会被解析成空的 r! 开关
            cmd.append(f"-xr!{d}")
    cmd.append(archive_path)
    cmd.extend(sources)
    try:
        result = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            timeout=3600,
        )
        # 7z 退出码：0=成功；1=有警告但归档可用（如文件被占用、扫描期间文件被删除）
        if result.returncode > 1:
            print(f"[ERROR] 压缩失败:\n{result.stderr}", file=sys.stderr)
            return None
        if result.returncode == 1:
            print("[WARN] 7z 报告警告（部分文件被占用或已消失），归档仍已生成：", file=sys.stderr)
            print(result.stderr, file=sys.stderr)
        print(f"[OK] 归档已创建: {archive_path}")
        return archive_path
    except subprocess.TimeoutExpired:
        print("[ERROR] 压缩超时 (3600s)", file=sys.stderr)
        return None
    except OSError as e:
        print(f"[ERROR] 压缩异常: {e}", file=sys.stderr)
        return None

def upload_to_oss(archive_path: str, oss_key: str) -> bool:
    """上传归档文件到 OSS。"""
    required_vars = ["OSS_ENDPOINT", "OSS_ACCESS_KEY_ID", "OSS_ACCESS_KEY_SECRET", "OSS_BUCKET"]
    missing = [v for v in required_vars if not os.environ.get(v)]
    if missing:
        print(f"[WARN] OSS 配置缺失，跳过上传: {', '.join(missing)}", file=sys.stderr)
        return False

    # 尝试使用 Python oss2 库
    try:
        import oss2
    except ImportError:
        print("[WARN] oss2 库未安装，尝试使用 oss-helper.js", file=sys.stderr)
        return _upload_via_oss_helper(archive_path, oss_key)

    try:
        auth = oss2.Auth(os.environ["OSS_ACCESS_KEY_ID"], os.environ["OSS_ACCESS_KEY_SECRET"])
        endpoint = os.environ["OSS_ENDPOINT"]
        # 如果 endpoint 没有 http(s):// 前缀，自动添加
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

    node = find_executable("node")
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

# ---------------------------------------------------------------------------
# 主流程
# ---------------------------------------------------------------------------

def main():
    load_env()
    config = load_backup_config()

    # 确定压缩工具
    compressor = get_compressor()

    # 构建备份源列表（配置文件 + BFDATA_SOURCES 环境变量）
    specs = build_source_specs(config)
    if not specs:
        print("[ERROR] 没有配置任何备份源", file=sys.stderr)
        sys.exit(1)

    # 验证路径 + 去重（保留首次出现顺序）
    valid_sources = resolve_sources(specs)
    if not valid_sources:
        print("[ERROR] 所有备份源路径均无效", file=sys.stderr)
        sys.exit(1)

    # SQLite 源先生成一致性快照，避免直接拷贝运行中的 WAL 数据库
    snapshot_dirs, staging_root = prepare_snapshot_sources(valid_sources)
    archive_sources = [
        str(path) for spec, path in valid_sources if not spec.snapshot
    ] + snapshot_dirs
    if not archive_sources:
        print("[ERROR] 没有可归档的备份源", file=sys.stderr)
        cleanup_staging(staging_root)
        sys.exit(1)

    # 确定输出目录
    output_dir = os.environ.get("BFDATA_OUTPUT_DIR", str(SKILL_ROOT.parent / "backup"))

    # 生成时间戳 (UTC)
    timestamp = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")

    # 创建归档；无论成功失败都清理临时快照目录
    try:
        archive_path = create_archive(compressor, archive_sources, output_dir, timestamp)
    finally:
        cleanup_staging(staging_root)
    if not archive_path:
        print("[ERROR] 归档创建失败", file=sys.stderr)
        sys.exit(1)

    # 上传到 OSS
    oss_key_prefix = os.environ.get("BFDATA_OSS_KEY_PREFIX", "bfdata")
    oss_key = f"{oss_key_prefix}/bfdata-backup-{timestamp}.{'7z' if compressor == '7z' else 'tar.gz'}"
    upload_success = upload_to_oss(archive_path, oss_key)

    # 清理策略
    cleanup = os.environ.get("BFDATA_CLEANUP", "keep_on_upload_fail")
    if upload_success and cleanup == "remove_on_upload_success":
        print(f"[INFO] 清理本地归档: {archive_path}")
        os.remove(archive_path)
    elif not upload_success:
        print(f"[INFO] OSS 上传失败，保留本地归档: {archive_path}")

    print(f"[OK] 备份完成: {archive_path}")

if __name__ == "__main__":
    # Windows 控制台编码修复
    if sys.platform == "win32":
        try:
            sys.stdout.reconfigure(encoding="utf-8")
            sys.stderr.reconfigure(encoding="utf-8")
        except AttributeError:
            pass  # stdout/stderr 被重定向到不支持 reconfigure 的对象
    main()
