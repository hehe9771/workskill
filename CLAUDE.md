# 项目规则

## 文件输出约束

- 所有生成的 md 文件必须放到 `doc/` 目录下，禁止放在项目根目录或其他位置
- 所有临时文件必须放到 `doc/` 目录下，用完及时清理
- 任务过程中生成的代码文件统一存到 `code/` 目录下，按任务名新建子文件夹
  - 示例：`code/neo4j-etl/main_etl.py`、`code/smart-table/app.py`
  - 禁止将任务代码散放在项目根目录

## 组件变更约束

- **禁止在无任何明确指令时对组件进行升级或降级**（CLI、插件、npm 包、uv 工具、skills、marketplace 等）
- 只有用户明确要求更新/升级/降级/安装/卸载时才执行；不得以"修复/优化/清理"名义擅自变更，判断需要时必须先说明并征得同意
- 背景：2026-07-07 daemon 自动更新 claude-mem 留下残缺版本，hook 选错版本 + worker 不可达 + exit 1 阻断一切，环境完全崩溃

## 插件安装经验

- 插件安装/迁移/补装的操作记录与踩坑教训见 `doc/claude-code/插件安装与迁移记录.md`；防坑清单（市场撞名、commands 不随插件分发、启用≠安装、安装≠会话可见、清单对账）见 `.claude/skills/update-all/references/plugin-pitfalls.md`——安装类任务执行前先读，避免重复踩坑

## 远程控制其他电脑（默认方式：paramiko + SSH）

- **默认一律用 paramiko + SSH 控制远程 Windows/Linux 机器**，不要依赖远程桌面或临时工具
- 凭据只从环境变量读取，禁止写进代码：`SSH_HOST` / `SSH_USER` / `SSH_PASS`（或 `SSH_KEY`）
- 现成脚本：`D:\mydoc\workskill\code\workbuddy-laptop\remote.py`，支持三种操作：
  - `python remote.py exec "<命令>"` —— 远程执行命令并回显 stdout/stderr/exit code
  - `python remote.py put <本地路径> <远程路径>` —— SFTP 上传
  - `python remote.py get <远程路径> <本地路径>` —— SFTP 下载
- 复杂远程操作不要拼一长串引号：**本地写 `.ps1` 脚本 → `put` 上传 → `powershell -NoProfile -ExecutionPolicy Bypass -File` 执行**，避免多层引号被 SSH/默认 shell 吃掉
- 远程命令含中文时先 `chcp 65001` 或用 PowerShell 设置 `[Console]::OutputEncoding`；GBK 机器的中文输出在本地会乱码，属显示问题不影响执行
- 长传输用 SFTP（脚本内超时 1800s）；大批量文件先在本地打包（`tar -czf`）再单文件传输，避免逐文件往返

## 青蓝集群（prod）运维速查

集群完整信息（凭据、地址、账号）以 `docs/集群.md` 为准；操作细节文档在 `doc/harbor/`。

- **集群**：ACK 托管版，节点 prod01-04（172.28.154.37-40，containerd v2.3.4）；控制面入口 = 服务器 A 上的 Rancher（`https://rancher.juqinglan.com`，admin / ROAOwIHmZyMsbAMf），kubeconfig 经 Rancher API `POST /v3/clusters/c-cldj6?action=generateKubeconfig` 生成，用完必须删除
- **跳板链**：本机 → 服务器 A（121.41.221.253 / 172.28.154.33，root / oRzfPylFb5gpYIlA，paramiko）→ A 免密 ssh prod01-04；**prod 节点互相不通**（无 hosts 条目），跨节点操作一律从 A 发起
- **Harbor（集群私有库）**：172.28.154.33:8088（HTTP，admin / Harbor@12345#），节点已配 `certs.d/172.28.154.33:8088/hosts.toml`，library 项目 public 匿名可拉
- **阿里云 ACR（镜像中转库）**：`registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker`，用户 hnfhzb，固定密码曾为 `10246211@Abc`（**2026-11-07 实测 401，密码已再次轮换，需到 ACR 控制台重置后更新此处**）；节点拉取模式：`ctr -n k8s.io images pull --user 'hnfhzb:<密码>' <ACR引用>` + `ctr -n k8s.io images tag <ACR引用> docker.io/<原名>`
- **docker.io 直连不通**：节点与本机到 registry-1.docker.io 均 DNS 污染/超时，docker.io 镜像一律经 daocloud（`docker.m.daocloud.io/<原路径>`，本机拉取可用）或 ACR 中转
- **APISIX**：ingress-apisix ns，强制 HTTPS 跳转路由（force-https-*）与证书见 `doc/harbor/APISIX强制HTTPS跳转配置-20261106.md`；dashboard 已暴露 NodePort 32244（admin / GYgMjbBBaZA9）
