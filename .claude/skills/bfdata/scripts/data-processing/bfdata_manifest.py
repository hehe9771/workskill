#!/usr/bin/env python3
"""
bfdata_manifest.py - 生成每次备份的 BACKUP-MANIFEST.md。

该文件会被 bfdata.py 放进归档根目录，随归档一起上传 OSS。
内容只包含路径、数量、大小和还原步骤，不包含任何密钥值。
"""

import os
import re
import sys
import platform
import socket
from datetime import datetime
from pathlib import Path
from typing import Iterable, List, Set, Tuple

MANIFEST_FILENAME = "BACKUP-MANIFEST.md"


def human_size(num_bytes: int) -> str:
    size = float(num_bytes)
    for unit in ("B", "KiB", "MiB", "GiB", "TiB"):
        if size < 1024.0 or unit == "TiB":
            return f"{size:.1f} {unit}"
        size /= 1024.0
    return f"{size:.1f} TiB"


def archive_top_name(spec, resolved: Path) -> str:
    """归档内的顶层名：普通源取 basename，SQLite 快照取短名目录。"""
    if getattr(spec, "snapshot", ""):
        raw = getattr(spec, "name", "") or f"{resolved.stem}-snapshot"
        return re.sub(r"[^A-Za-z0-9._-]+", "_", raw)
    return resolved.name


def source_type(spec, resolved: Path) -> str:
    if getattr(spec, "snapshot", ""):
        return "SQLite 快照"
    return "目录" if resolved.is_dir() else "文件"


def measure_source(path: Path, exclude_dirs: Set[str]) -> Tuple[int, int, int, int]:
    """返回 (条目数, 文件数, 目录数, 字节数)；文件源按 1 个文件计。"""
    failed = [0]

    def _onerror(_error: OSError) -> None:
        failed[0] += 1

    if path.is_file():
        try:
            size = path.stat().st_size
        except OSError:
            failed[0] += 1
            size = 0
        if failed[0]:
            print(f"[WARN] manifest 统计 {path}: 文件大小读取失败，统计可能偏小", file=sys.stderr)
        return 1, 1, 0, size
    if not path.is_dir():
        return 0, 0, 0, 0
    files = dirs = size = 0
    for root, dirnames, filenames in os.walk(path, onerror=_onerror):
        dirnames[:] = [d for d in dirnames if d not in exclude_dirs]
        dirs += len(dirnames)
        for filename in filenames:
            files += 1
            try:
                size += os.path.getsize(os.path.join(root, filename))
            except OSError:
                failed[0] += 1
    if failed[0]:
        print(f"[WARN] manifest 统计 {path}: {failed[0]} 个条目读取失败，统计可能偏小", file=sys.stderr)
    return files + dirs, files, dirs, size


def _cell(value: object) -> str:
    return str(value).replace("|", "\\|").replace("\n", " ")


def _special_notes(sources: List[Tuple[object, Path]]) -> List[str]:
    notes: List[str] = []
    for spec, resolved in sources:
        raw = str(getattr(spec, "path", ""))
        name = getattr(spec, "name", "") or ""
        low = (raw + " " + resolved.name + " " + name).lower()
        if getattr(spec, "snapshot", "") == "sqlite":
            notes.append(
                f"- `{archive_top_name(spec, resolved)}`（SQLite 快照）：还原前先完全退出使用该数据库的程序，"
                f"删除目标目录下的 `-wal` / `-shm` 残留文件，再复制 `{resolved.name}` 到原路径 `{raw}`。"
            )
        elif ".claude.json" in low:
            notes.append(
                "- `.claude.json`：Claude Code 全局状态文件，含项目索引与敏感状态；复制回 `%USERPROFILE%\\.claude.json`。"
            )
        elif resolved.name == ".claude":
            notes.append(
                "- `.claude`：Claude Code 全局配置（settings、skills、plugins、projects（含 memory 索引）、hooks）；"
                "复制回 `%USERPROFILE%\\.claude`，注意其中可能含 API Key/Token。"
            )
        elif resolved.name == ".dsh":
            notes.append(
                "- `.dsh`：DSH Desktop 数据（profiles、skills、redteam、dsh-purge、sessions、dsh-runtimes）；"
                "复制回 `%USERPROFILE%\\.dsh`。目标机需安装匹配的 DSH Desktop 版本；若启动进入 Recovery，"
                "删除 `profiles\\desktop\\pnpm-workspace.yaml` 中含 `set this to true or false` 的非法 allowBuilds 行。"
            )
        elif resolved.name == ".agents":
            notes.append(
                "- `.agents`：共享 agents 技能根（含 `.claude/skills` 中 Junction 的目标）；复制回 `%USERPROFILE%\\.agents`。"
            )
        elif "waveterm" in low and "config" in low:
            notes.append(
                "- `waveterm`：Wave 终端配置，可能含 AI Token 与 SSH 连接；复制回 `%USERPROFILE%\\.config\\waveterm`。"
            )
    return notes


def render_manifest(
    timestamp: str,
    archive_name: str,
    oss_key: str,
    compressor: str,
    sources: List[Tuple[object, Path]],
    exclusions: Iterable[str],
    tool_version: str = "",
) -> str:
    try:
        display_time = datetime.strptime(timestamp, "%Y%m%d_%H%M%S").strftime("%Y-%m-%d %H:%M:%S UTC")
    except ValueError:
        display_time = timestamp
    exclusions = set(exclusions)
    rows = []
    total_entries = total_files = total_dirs = total_bytes = 0
    for spec, resolved in sources:
        entries, files, dirs, size = measure_source(resolved, set(exclusions))
        total_entries += entries
        total_files += files
        total_dirs += dirs
        total_bytes += size
        rows.append(
            "| `{top}` | `{raw}` | {kind} | {entries} | {files} | {size} | {desc} |".format(
                top=_cell(archive_top_name(spec, resolved)),
                raw=_cell(getattr(spec, "path", "")),
                kind=source_type(spec, resolved),
                entries=entries,
                files=files,
                size=human_size(size),
                desc=_cell(getattr(spec, "description", "") or ""),
            )
        )

    notes = _special_notes(sources)
    note_block = "\n".join(notes) if notes else "- 无特殊源；按源表把每个归档顶层复制回原始路径即可。"
    exclude_block = ", ".join(sorted(exclusions)) if exclusions else "（无）"
    row_block = "\n".join(rows)

    return f"""# bfdata 备份说明 / BACKUP MANIFEST

- 备份时间（UTC）：{display_time}
- 归档文件：`{archive_name}`
- OSS key：`{oss_key or "（未上传）"}`
- 压缩工具：{compressor}
- 生成主机：{socket.gethostname()} / {platform.platform()}
- 工具版本：{tool_version or "bfdata"}
- 本次源数量：{len(sources)}
- 未压缩统计：{total_files} 个文件 + {total_dirs} 个目录（共 {total_entries} 条目，{human_size(total_bytes)}）

> **敏感数据警告**：归档可能包含 API Key、Token、SSH 连接、会话历史等机密信息。请按机密数据保管；一旦泄露，立即轮换相关凭据。

## 1. 源清单

| 归档顶层 | 原始路径 | 类型 | 条目数 | 文件数 | 未压缩大小 | 说明 |
|---|---|---|---:|---:|---:|---|
{row_block}

## 2. 排除规则

以下目录名在任意层级都会被排除：

```text
{exclude_block}
```

## 3. 还原到其他机器

### 3.1 前置

1. 目标机安装相同或兼容版本的相关软件（Claude Code、DSH Desktop、Wave 等）。
2. 退出所有相关程序：Claude Code、DSH Desktop（托盘退出）、Wave（确认 `Wave.exe` 与 `wavesrv.x64.exe` 已结束）。
3. 准备模型凭据环境变量（如 `ANTHROPIC_AUTH_TOKEN`、`ANTHROPIC_BASE_URL`）。

### 3.2 解压

```powershell
7z t "{archive_name}"
7z x "{archive_name}" -o"<staging>"
```

### 3.3 按源表还原

把每个归档顶层目录/文件复制回其原始路径；目标机已有同名配置时先改名备份。

### 3.4 特殊源说明

{note_block}

### 3.5 验证

- 归档完整性：`7z t "{archive_name}"` 返回 0。
- 应用启动后检查关键配置、技能数量、插件状态与会话数据。
- 若从 OSS 取回，确认对象大小与本地归档一致。

## 4. 说明

本文件由 bfdata 在每次备份时自动生成，并位于归档根目录，随归档一起上传 OSS。
"""


def write_manifest(
    staging_dir: Path,
    timestamp: str,
    archive_name: str,
    oss_key: str,
    compressor: str,
    sources: List[Tuple[object, Path]],
    exclusions: Iterable[str],
    tool_version: str = "",
) -> Path:
    staging_dir.mkdir(parents=True, exist_ok=True)
    target = staging_dir / MANIFEST_FILENAME
    target.write_text(
        render_manifest(
            timestamp=timestamp,
            archive_name=archive_name,
            oss_key=oss_key,
            compressor=compressor,
            sources=sources,
            exclusions=exclusions,
            tool_version=tool_version,
        ),
        encoding="utf-8",
    )
    return target