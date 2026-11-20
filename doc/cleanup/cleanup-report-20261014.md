# C盘/D盘清理报告 — 2026-10-14

## 结果总览

| 磁盘 | 清理前 | 清理后 | 释放 |
|------|--------|--------|------|
| C (731GB) | 14.9 GB（2%） | **241.6 GB（33.1%）** | **+226.7 GB** |
| D (200GB) | 13.4 GB（6.7%） | **46.2 GB（23.1%）** | **+32.8 GB** |
| E (1863GB) | 976.9 GB | 未动 | — |

另：pagefile.sys 已从 64.24GB 收缩至 51.06GB（系统自动），注册表固定 24GB 设置已生效待重启，**重启后再释放 ~27GB**。

## Phase A — Tier 0 零风险（纯缓存/临时文件）

| 项目 | 结果 |
|------|------|
| pip cache purge | 释放 4.0 GB |
| npm cache clean | 释放 ~0.7 GB（_cacache；_npx 5.6GB 被 46 个 MCP 进程占用**跳过**） |
| uv cache clean | **跳过**（18 个 uv/uvx 常驻 MCP 进程持有缓存锁，强清有风险） |
| conda clean --all | 无可清（pkgs 仅 0.34GB） |
| 用户 Temp 模式清理 | 8.33 → 4.47 GB，释放 3.86 GB（安装包残留/remotion/lv 临时目录/日志/ETL；swap.vhdx 运行中跳过） |
| Windows Update 缓存 | 释放 1.3 GB（提权执行） |
| D:\tmp\docker-repair | 删除 9.45 GB（10-08 Docker 修复中间产物：overlay.tar 4.4G、镜像 blob 3.75G、安装器 0.6G） |
| D:\temp\OllamaSetup.exe | 删除 1.47 GB（安装包残留） |

## Phase B — Tier 1 低风险（可再生）

| 项目 | 结果 |
|------|------|
| .cache\whisper | 删除 3.4 GB（转写任务用时自动重下） |
| .cache\huggingface | 删除 2.4 GB（同上） |
| ms-playwright 浏览器 | 删除 4.0 GB（下次 E2E 自动重装） |
| Doubao/Quark 应用缓存 | 清空 Cache/Code Cache/pip cache ≈ 1.9 GB（应用数据未动） |
| Feishu（4.0GB） | 无标准缓存目录，**未动** |
| .claude\projects（3.25GB 旧会话） | **未执行**（涉及会话历史丢失，用户未确认；如需清理可后续做） |
| .claude\plugins、skills | 按组件变更约束**未动** |

## Phase C — Docker（最大单项）

| 项目 | 结果 |
|------|------|
| builder prune（两轮） | 释放 13.31 + 3.55 = 16.9 GB |
| image prune -af（用户确认"全删"） | **释放 138.9 GB**；剩余 13 个镜像全部为容器在用（RECLAIMABLE 0B），14 个容器无影响 |
| 未使用卷 prune | **跳过**（可回收仅 2.3GB，且 mysaas_postgres_data 疑似项目数据，风险收益不成比） |
| docker_data.vhdx compact | 223.5 GB → **31.7 GB**（C 盘净释放 ~192 GB） |
| 重启验证 | Docker 引擎 29.8.2 就绪，13 个在用镜像完好，`hello-world` 冒烟通过 |

## Phase D — pagefile

- 注册表 PagingFiles 已设为 `C:\pagefile.sys 24576 24576`（提权执行，已验证写入）
- 重启后 pagefile.sys 从 64.24GB 缩至 24GB，C 盘再释放 ~40GB
- 依据：64GB 物理内存，实测页面文件峰值 16.2GB，24GB 留有 48% 余量

## Phase E — D:\mydoc 大文件（用户确认"直接删除"）

| 项目 | 结果 |
|------|------|
| onto-intro-video timeline 导出 .mov | 删除 73 个（10-05~10-14 导出产物，含当天 9 个；可由工程重新导出） |
| onto-intro-video tmp | 删除 openchatcut-v1.tar 1.9G、os13.tar 1.5G、torch whl 0.78G |
| anly NVIDIA 驱动安装包 | 删除 0.89 GB |
| anly\mineru\models_tmp | 删除 1.9 GB（MinerU 模型缓存） |
| **明确保留** | anly\an\风电附件 zip（业务资料）、workskill\.git\lfs、mysaas 等工程目录 |

## Phase F — Ubuntu WSL vhdx

- ext4.vhdx 7.62 → 7.60 GB（数据本身占满，无压缩空间，符合预期）

## 禁止清单执行情况

未触碰：C:\Windows\Installer、WinSxS、Package Cache、微信/企微文件（Documents 下 11GB+）、.conda\envs（picproject）、Desktop/Downloads、E 盘。

## 遗留建议（本次未做）

1. `.claude\projects` 3.25GB 旧会话 — 确认后可清（丢 /resume 历史）
2. `npm-cache\_npx` 5.6GB — 关闭 Claude Code 全部会话后可清，MCP 自动重装
3. `uv cache` 0.95GB — 同上，需 uv 进程全部退出
4. 卸载重复 AI 编辑器（Trae/Windsurf/Kiro/Warp/waveterm 合计 ~4GB）— 需用户逐个确认
5. D:\mydoc\anly 51GB（风电业务数据）— 建议归档到 E 盘而非删除
6. chn（D:\mydoc 顶层）之外：`D:\arrange` 10.7GB 未评估
7. Windows 磁盘清理的"系统文件"（WinSxS StartComponentCleanup）可由 cleanmgr 图形界面做，本次未涉及
