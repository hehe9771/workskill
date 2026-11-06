# snowy-cloud 5000 并发稳定性压测实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 47.93.113.97（32c128G，集群外）部署 JMeter 单机分布式施压环境，对 snowy-cloud 业务系统执行登录/浏览/签到/提现（10/35/35/20）5000 并发稳定性压测，产出推荐副本表与调优报告。

**Architecture:** 施压机本地 RMI 组网（1 master + 3 server JVM × ~1700 线程）驱动一个「加权动作循环」测试计划；JMeter → InfluxDB → Grafana 实时观测；按 R0 冒烟 → R1 阶梯（找拐点）→ 扩容迭代 → R2 稳态（2h→4h）推进；每轮之间重置签到状态并检查余额水位（B 方案）。

**Tech Stack:** JMeter 5.6.3、JDK 17、InfluxDB 1.8、Grafana、Python 3（数据准备工具）、Rancher/kubectl（集群侧采集）。

**Spec:** `D:\mydoc\workskill\doc\压测设计-snowy-cloud-5000并发-2026-11-06.md`（执行前必读，本计划的依据）

## Global Constraints

以下约束来自设计文档 §2，逐条生效（违反任何一条即返工）：
- 流量配比 **登录 10% / 浏览 35% / 签到 35% / 提现 20%**；5000 并发在线恒定（线程循环 forever，动作失败不退出线程）
- 思考时间 **3~8s 随机均匀**，禁止固定值；每档/每轮 **ramp-up 2~5 min**，禁止同秒全量
- 登录：用户名+密码，**验证码/短信任意值 mock**；压测中登录失败率>5% 即停轮归因
- 签到：**每账号每天仅一次成功**，其余请求走"已签到"幂等路径（两码都算通过、分别打标）；每轮前重置签到记录**（DB + Redis 缓存标记）**
- 提现：**固定 10.00 元/笔**（B 方案）+ 保留 ≤余额×20% 兜底断言；**每账号余额一次性设 5000 万（5000 账号共约 2500 亿），不逐轮重置、余额不可能耗尽**；每轮前只读抽查作为可选 sanity；资金对账按时间窗分轮核对 Σ扣减=Σ成功提现，容差 0
- 施压机：**47.93.113.97（32c128G，root）**，凭据见 `docs/集群.md`；1 master + 3 server JVM，heap 10G/个，G1GC
- 施压机自证：**对空响应桩 ≥1800 RPS 且 CPU<70%** 才允许进生产压测
- 扩容手段：**副本数 + 应用参数**（JVM 堆/连接池/limit），不含慢 SQL/索引；压测迭代期间**暂停 HPA**；每轮变更记录在案
- 商品数据：**只用现有真实数据，不造数**；量少按"缓存全命中口径"标注
- 开工门槛：**用户确认基线冻结**（相关服务就绪）后才执行 R1；A0 冒烟全绿才开压
- 所有 md 文档写入 `D:\mydoc\workskill\doc\`；任务代码写入 `D:\mydoc\workskill\code\snowy-loadtest\`；账号/令牌等敏感文件不入 Git

## Review Focus

- **签到 35% 份额是"幂等请求风暴"**：若服务端对重复签到返回错误而非幂等码，300 RPS 会全变错误——R0 冒烟必须逐项核对两种业务码，否则整轮数据作废
- **登录 86 RPS 高频重登**：若登录接口有 IP 防刷/验证码强校验，预登录批量会先被拦——施压机单源 IP 必须提前加白名单（Phase 0 #10）
- **提现 170 RPS × 10 元/笔：每账号余额 5000 万 → 全计划每账号消耗约 1~5 万元（<0.1%）**：余额非约束（用户确认每账号口径）；只读抽查仅作配置 sanity
- **token 中途失效**：重登兜底必须内置且计数；掉 token 的 VU 表现为"在线但全失败"，会被误判为服务端故障
- **线程衰减**：错误率升高时若有任何 `return`/异常导致线程退出，5000 在线会静默缩水——activeThreads 必须进监控并在掉出目标值时告警停轮

---

## 阶段 0：启动前输入收集（不写代码，收到即勾）

- [ ] 收到：5000 账号文件（用户名+密码，格式确认）
- [ ] 收到：登录接口契约（path/请求体/验证码字段/token 返回位置）
- [ ] 收到：浏览/签到/提现接口契约与业务码表（含"已签到"幂等码、余额不足码）
- [ ] 收到：集群访问方式（Rancher kubectl 或 kubeconfig）+ 服务清单/副本/limit/ingress
- [ ] 收到：DB 写权限账号（重置脚本用）+ 签到/提现/余额相关表名
- [ ] 收到：入口 IP 限流/WAF/防刷确认（施压机 IP 白名单，或明确无限制）

## 阶段 1：JMeter 施压机部署（**可立即启动，不依赖集群部署状态**）

### Task 1.1: 服务器接入与系统基线

**Files:**
- Create: `code/snowy-loadtest/setup/01-baseline.sh`

**Interfaces:**
- Produces: 可复用的基线脚本；后续任务假设 JDK 17 已装、`ulimit -n=65535`、系统时区 Asia/Shanghai

- [ ] **Step 1: SSH 连通性与硬件核实**

```bash
ssh root@47.93.113.97 "nproc; free -g | head -2; cat /etc/os-release | head -3; timedatectl | grep 'Time zone'"
```

Expected: `nproc` = 32（用户调整后）、内存 ≈128G、输出 OS 发行版与 `Asia/Shanghai`（时区不是则 `timedatectl set-timezone Asia/Shanghai`）

- [ ] **Step 2: 写基线脚本**（`01-baseline.sh` 内容：时区/chrony 校时、`/etc/security/limits.d/jmeter.conf` 写 `* soft nofile 65535` 与 `hard`、sysctl `ip_local_port_range=10240 65000`+`tcp_tw_reuse=1`+`somaxconn=65535`、JDK17 安装（yum/dnf 或 apt 分支）、校验）

- [ ] **Step 3: 执行并验证**

```bash
scp code/snowy-loadtest/setup/01-baseline.sh root@47.93.113.97:/tmp/ && ssh root@47.93.113.97 "bash /tmp/01-baseline.sh && java -version && ulimit -n && sysctl net.ipv4.ip_local_port_range"
```

Expected: `openjdk version "17...`、`65535`、`net.ipv4.ip_local_port_range = 10240 65000`

- [ ] **Step 4: Commit**

```bash
git add code/snowy-loadtest/setup/01-baseline.sh && git commit -m "chore: add loadtest server baseline script"
```

### Task 1.2: JMeter 5.6.3 安装

**Files:**
- Create: `code/snowy-loadtest/setup/02-install-jmeter.sh`

**Interfaces:**
- Produces: `/opt/jmeter`（JMETER_HOME）、PATH 中的 `jmeter`/`jmeter-server`，版本锁定 5.6.3

- [ ] **Step 1: 写安装脚本**（下载 `apache-jmeter-5.6.3.tgz`，优先 Apache 官方/CDN，失败回退国内镜像；解压至 `/opt/jmeter`；`/etc/profile.d/jmeter.sh` 写 `JMETER_HOME` 与 PATH）

- [ ] **Step 2: 执行并验证**

```bash
ssh root@47.93.113.97 "bash /tmp/02-install-jmeter.sh && /opt/jmeter/bin/jmeter -v"
```

Expected: 输出中包含 `_ ____ _ ____ _ _ _____` 与版本 `5.6.3`

- [ ] **Step 3: Commit**（同上格式）

### Task 1.3: 单机多 JVM 分布式配置

**Files:**
- Create: `code/snowy-loadtest/setup/jmeter.properties`（master 配置片段）
- Create: `code/snowy-loadtest/setup/start-servers.sh`（启动 3 个 server JVM）
- Create: `code/snowy-loadtest/setup/run-test.sh`（master 执行包装器）

**Interfaces:**
- Produces: `remote_hosts=127.0.0.1:1099,127.0.0.1:1098,127.0.0.1:1097` 可用；`run-test.sh <jmx> <outdir> [-J...]` 供后续所有轮次调用

- [ ] **Step 1: 配置 master**（`jmeter.properties` 片段：`remote_hosts` 三端口、`client.rmi.localport=5000`、`mode=StrippedBatch`；追加到服务器 `/opt/jmeter/bin/jmeter.properties`）

- [ ] **Step 2: 写 server 启动脚本**（3 个后台进程：`JVM_ARGS="-Xms10g -Xmx10g -XX:+UseG1GC" jmeter-server -Dserver_port=1099 -Dserver.rmi.localport=60000`，端口 1098/60001、1097/60002；`--stop` 子命令统一 kill）

- [ ] **Step 3: 启动并验证三引擎连通**

```bash
ssh root@47.93.113.97 "bash /tmp/start-servers.sh && sleep 5 && jmeter -n -t /opt/jmeter/extras/smoke.jmx -r -l /tmp/smoke.jtl | tail -5"
```

Expected: 日志出现 3 个 `Starting remote engines` 与 `Remote engines have been started`，`/tmp/smoke.jtl` 非空（smoke.jmx 用 1 线程 1 次访问本地桩即可，Task 1.5 建桩前可先访问 `127.0.0.1:22` 或跳过连通性断言——以引擎日志为准）

- [ ] **Step 4: Commit**

### Task 1.4: InfluxDB + Grafana 监控栈

**Files:**
- Create: `code/snowy-loadtest/monitor/docker-compose.yml`

**Interfaces:**
- Produces: `http://47.93.113.97:3000`（Grafana，admin/admin 首登改密）、InfluxDB `jmeter` 库；后续 jmx 的 Backend Listener 指向 `http://127.0.0.1:8086`

- [ ] **Step 1: 写 compose**（influxdb:1.8，端口 8086，env `INFLUXDB_DB=jmeter`；grafana，端口 3000）

- [ ] **Step 2: 部署并验证**（`docker compose up -d`；无 Docker 则 yum/apt 安装后重跑；验证 `curl -s 'http://127.0.0.1:8086/query?q=SHOW+DATABASES'` 含 jmeter）

- [ ] **Step 3: 建 Grafana 面板**（InfluxDB 数据源指向 jmeter 库；导入 JMeter 官方 dashboard 或自建：RPS、RT p95/p99、activeThreads、错误率 四个图）

- [ ] **Step 4: Commit**

### Task 1.5: 施压机自证（空响应桩 1800 RPS）

**Files:**
- Create: `code/snowy-loadtest/setup/local-echo.conf`（nginx `return 200 "ok"`）
- Create: `code/snowy-loadtest/jmx/selfcheck.jmx`（单 HTTP GET，线程数 800，**无定时器**，循环 30 次）

**Interfaces:**
- Produces: 自证报告（写入 Task 1.6 部署记录）；结论"施压机可信/不可信"决定是否加机器

- [ ] **Step 1: 部署本地桩并验证**（nginx 安装、`return 200` 站点、`curl 127.0.0.1:8080` 返回 ok）

- [ ] **Step 2: 跑自证脚本**

```bash
ssh root@47.93.113.97 "JVM_ARGS='-Xms4g -Xmx4g' bash /tmp/run-test.sh /tmp/selfcheck.jmx /tmp/selfcheck-out 2>&1 | grep -E 'summary|197'"
```

Expected: HTML 报告 RPS ≥ **1800**、错误率 0；同时 `top -bn1 | head -5` 采到 JMeter 总 CPU < **70%**（32 核机器以 `%Cpu(s)` 或 mpstat 汇总）

- [ ] **Step 3: 记录数字**（实测 RPS、CPU%、各 server JVM 堆使用），不达标→调 keepalive/线程分布/GC 后重跑一次

- [ ] **Step 4: Commit**

### Task 1.6: 部署记录与验收

**Files:**
- Create: `D:\mydoc\workskill\doc\压测施压机部署记录-2026-11-06.md`

**Interfaces:**
- Produces: 后续所有轮次引用的环境基线（版本/端口/heap/自证数字）

- [ ] **Step 1: 写部署记录**（服务器规格、OS、JDK/JMeter 版本、RMI 端口表、heap、InfluxDB/Grafana 地址、自证结果表）
- [ ] **Step 2: 验收勾选**（本文档 Task 1.1~1.5 全部 Expected 已满足）
- [ ] **Step 3: Commit**

## 阶段 2：账号与数据准备（依赖阶段 0 输入）

### Task 2.1: 账号文件校验工具

**Files:**
- Create: `code/snowy-loadtest/tools/validate_accounts.py`
- Create: `code/snowy-loadtest/tests/fixtures/accounts_sample.csv`

**Interfaces:**
- Consumes: 用户提供的 5000 账号 CSV（`username,password` 两列，UTF-8）
- Produces: `validate_accounts(csv_path) -> dict{total, valid, duplicates, empty_fields, bad_encoding}`；CLI `python3 validate_accounts.py <csv> [--assign-to-vus]`，`--assign-to-vus` 额外输出 `accounts_assigned.csv`（`vu_id,username,password` 一对一）

- [ ] **Step 1: 写自测（`--self-test`）**：fixture 含 1 条重复、1 条空密码、2 条正常 → 断言 `total=4, valid=2, duplicates=1, empty_fields=1`；先跑预期失败（`python3 validate_accounts.py --self-test` 报 `AssertionError`）
- [ ] **Step 2: 实现**（csv 模块读取、去重按 username、空字段检测、VU 分配按行号取模 3 个 server 段）
- [ ] **Step 3: 再跑自测** → `PASS`；对真实 5000 账号跑一遍，输出统计并人工抽查 3 条
- [ ] **Step 4: Commit**

### Task 2.2: 试登录可用性检查

**Files:**
- Create: `code/snowy-loadtest/tools/login_check.py`

**Interfaces:**
- Consumes: `accounts_assigned.csv`、登录契约（path/字段/mock 验证码值）
- Produces: `tokens_available.csv`（`vu_id,username,token,login_time`）+ 可用率报告（stdout + `login_report.txt`）

- [ ] **Step 1: 实现**（20 并发分批，总 5000 账号 ≤5 分钟；每账号：POST 登录 → 断言业务码 → 提取 token；失败重试 1 次后标记不可用）
- [ ] **Step 2: 跑并验证**：可用率 ≥95% 且 `tokens_available.csv` 行数=可用数；<95% 输出失败原因分布并按 Global Constraints 阻断后续
- [ ] **Step 3: Commit**

### Task 2.3: 提现金额文件生成（B 方案：固定 10 元/笔）

**Files:**
- Create: `code/snowy-loadtest/tools/gen_withdraw_amounts.py`

**Interfaces:**
- Produces: `withdraw_amounts.csv`（5000 行：`vu_id,amount`；**amount 固定 10.00**）

- [ ] **Step 1: 写自测（`--self-test`）**：生成 1000 行断言每行金额 == 10.00、两位小数、无空行
- [ ] **Step 2: 实现并跑自测 → PASS；生成正式 5000 行**
- [ ] **Step 3: Commit**

### Task 2.4: 每轮重置脚本（B 方案：仅签到）+ 余额水位检查

**Files:**
- Create: `code/snowy-loadtest/tools/reset_round.py`

**Interfaces:**
- Consumes: DB 写权限账号 + 真实表名（阶段 0 输入）；Redis 访问方式
- Produces: `reset_round.py --reset-signin`（DELETE 签到记录 + 清 Redis 当日标记；默认 dry-run 打印，`--execute` 执行）；`reset_round.py --check-balance --threshold 25000000`（只读 SUM 剩余测试余额，低于阈值非零退出 + 警告）

- [ ] **Step 1: 实现 `--check-balance`（只读）**（读余额表 SUM；输出剩余额、按 170 RPS×10 元推算可支撑小时数；低于阈值返回非零退出码）
- [ ] **Step 2: 实现 `--reset-signin` dry-run**（读取 `reset_config.yaml`：DB 连接、签到表名、Redis 前缀与 key 模板；生成 SQL 与 redis-cli 命令清单，**默认绝不执行**）
- [ ] **Step 3: 人工复核 + 执行首轮**：确认 where 条件只命中测试数据后 `--execute`；抽查 3~5 个账号可重新签到（试登录+签到一次验证）
- [ ] **Step 4: Commit**

## 阶段 3：JMeter 脚本工程与 R0 冒烟（依赖阶段 0 接口契约 + 集群就绪）

### Task 3.1: 工程骨架与参数文件

**Files:**
- Create: `code/snowy-loadtest/jmx/snowy_5000.jmx`
- Create: `code/snowy-loadtest/conf/user.properties`（host/路径/ramp 参数）
- Create: `code/snowy-loadtest/data/goods_ids.csv`（Phase 0 采集的商品 ID 池）

**Interfaces:**
- Produces: 可被 `run-test.sh` 执行的 jmx；所有可变项走 `-J`/`${__P()}`：`-Jhost`、`-Jthreads`、`-Jrampup`、`-Jduration`

- [ ] **Step 1: 建骨架**（线程组 5000 线程循环 forever、HTTP 请求默认值、结果树禁用、Backend Listener 指 InfluxDB）
- [ ] **Step 2: 语法校验**：`jmeter -n -t snowy_5000.jmx -Jthreads=1 -Jduration=5 -l /tmp/syntax.jtl` 无报错
- [ ] **Step 3: Commit**

### Task 3.2: 加权动作控制器（10/35/35/20）

**Files:** Modify: `jmx/snowy_5000.jmx`

**Interfaces:**
- Produces: JSR223 前置脚本写入变量 `action` ∈ {login, browse, signin, withdraw}，按权重随机；Switch Controller 按 `action` 分支

- [ ] **Step 1: 加 JSR223**（Groovy：`r = Math.random()*100; action = r<10?'login':r<45?'browse':r<80?'signin':'withdraw'`，写入 vars）
- [ ] **Step 2: Switch Controller 四分支**（每分支先放空采样器占位）
- [ ] **Step 3: 分布自测**：1 个线程循环 10000 次、只记录 action（Debug Sampler 或写文件），统计四类占比误差 <±2%
- [ ] **Step 4: Commit**

### Task 3.3: 登录采样器 + token 关联 + 重登兜底

**Files:** Modify: `jmx/snowy_5000.jmx`

**Interfaces:**
- Consumes: 登录契约（Task 2.2 已验证的字段）
- Produces: 全局变量 `token`；HTTP 信息头管理器引用 `${token}`；重登率计数器 `login_refresh`

- [ ] **Step 1: 登录分支**（POST 登录，mock 验证码任意值，JSON Extractor `$.data.token` → `token`；默认值 `TOKEN_MISSING`）
- [ ] **Step 2: 重登兜底**（Response Assertion 检测 401/未登录业务码 → If Controller 内重调登录 + Counter 自增）
- [ ] **Step 3: R0 前验证**（1 线程 20 次循环，登录成功 100%，token 变量非空）
- [ ] **Step 4: Commit**

### Task 3.4: 浏览/签到/提现采样器 + 断言 + 错误三分类

**Files:** Modify: `jmx/snowy_5000.jmx`

**Interfaces:**
- Consumes: 三场景契约与业务码表（含"已签到"幂等码）
- Produces: 每采样器 tag（`actions:login/browse_home/browse_list/browse_detail/signin/withdraw`）；JSR223 后置把结果分类写入 InfluxDB（传输层失败/业务失败/幂等成功）

- [ ] **Step 1: 浏览三接口**（首页/列表/详情各一个采样器，Switch 按 20/50/30 二段随机；goodsId 从 goods_ids.csv 取值）
- [ ] **Step 2: 签到**（POST；响应断言：`code==0` **或** "已签到"幂等码——两者都算通过，用 JSR223 记录 `signin_first`/`signin_idempotent` 两个 tag）
- [ ] **Step 3: 提现**（金额固定 10.00 元，B 方案；JSR223 前置校验 `amount <= balance*0.2` 兜底；余额不足码单独打标不算系统失败）
- [ ] **Step 4: 断言与三分类**（HTTP 200+业务码；传输层失败/业务失败分离计数）
- [ ] **Step 5: Commit**

### Task 3.5: R0 冒烟（1 VU 全动作）

**Files:** 无（执行记录写 `doc/`）

- [ ] **Step 1: 执行**：`run-test.sh snowy_5000.jmx /tmp/r0 -Jthreads=1 -Jduration=180`，要求四类动作各 ≥3 次
- [ ] **Step 2: 验收**：登录成功 100%、浏览 0 失败、签到首次成功+后续幂等码、提现成功且金额合规、重登计数正常；不全绿→修复后重跑
- [ ] **Step 3: 记录 R0 结果到 doc/压测执行日志-2026-11-06.md**

## 阶段 4：基线采集与 R1 阶梯（依赖用户确认开工 / 基线冻结）

### Task 4.1: 集群快照采集脚本

**Files:**
- Create: `code/snowy-loadtest/tools/snapshot.sh`

**Interfaces:**
- Produces: `snapshots/<round>/<step>/`：`kubectl top pods`、`kubectl get pods -o wide`（restart 计数）、HPA 状态；供归因使用

- [ ] **Step 1: 实现**（参数：kubeconfig 路径、namespace、输出目录；采集三件套 + 时间戳）
- [ ] **Step 2: 验证**：执行一次输出非空、pod 列表覆盖全部业务服务
- [ ] **Step 3: Commit**

### Task 4.2: R1 阶梯执行（500/1500/3000/5000）

**Files:** 无（产物：jtl + HTML 报告 + 快照 + 执行日志）

- [ ] **Step 1: 前置检查**（reset_round.py --execute 已跑；HPA 已暂停；施压机无残留进程；集群无发布）
- [ ] **Step 2: 每档执行**：`-Jthreads=<N> -Jrampup=180s -Jduration=780s`（3min ramp + 10min 稳态 + 3min 收尾），每档结束采一次快照
- [ ] **Step 3: 生成四档曲线**（提取每档 RPS、P95/P99、错误率、activeThreads、pod CPU/内存），写入 `doc/压测执行日志-2026-11-06.md`
- [ ] **Step 4: 判定拐点**：TPS 不再增长且 RT 陡增的档位即当前配置承载上限

### Task 4.3: 首轮瓶颈归因报告

**Files:**
- Create: `D:\mydoc\workskill\doc\压测R1归因报告-2026-11-06.md`

- [ ] **Step 1: 写归因**（资源矩阵：服务×CPU/内存/连接数；第一个到顶的资源 = 瓶颈；ES 错误日志时间对齐；db 连接池/慢查询）
- [ ] **Step 2: 结论**（当前副本下最大稳定并发、瓶颈链路、候选扩容对象）

## 阶段 5：扩容迭代（2~3 轮）

### Task 5.1: 瓶颈服务扩容 / 参数调整

**Files:** 无（变更记录写 `doc/压测变更记录-2026-11-06.md`）

- [ ] **Step 1: 执行变更**（`kubectl scale deploy/<svc> --replicas=<N>` 或改 JVM 堆/limit；逐项记录：服务/原值/新值/时间）
- [ ] **Step 2: 变更后验证**（pod ready、restart=0、服务注册正常）

### Task 5.2: 复测同款阶梯

- [ ] **Step 1: 重跑 R1 阶梯**（同 Task 4.2，轮次编号 R1-2/R1-3）
- [ ] **Step 2: 对比**（每轮：拐点是否右移、瓶颈是否转移、RT 曲线变化）；收敛条件：5000 VU 全绿或瓶颈已不可能通过副本/参数解决（如实标注）

### Task 5.3: 推荐副本表 + 参数调优清单

**Files:**
- Create: `D:\mydoc\workskill\doc\压测推荐副本表-2026-11-06.md`

- [ ] **Step 1: 输出**（服务名/当前副本/推荐副本/瓶颈类型/依据；参数变更对照表）

## 阶段 6：R2 稳态验收与调优报告

### Task 6.1: R2 首轮 2h

- [ ] **Step 1: 前置**（重置签到状态 + `--check-balance` 水位检查；确认最终副本配置；监控面板就绪）
- [ ] **Step 2: 执行**：`-Jthreads=5000 -Jrampup=180s -Jduration=7200s`
- [ ] **Step 3: 分析**：P99 首小时 vs 末小时漂移<10%、activeThreads 恒定 5000、错误率<0.1%、pod 内存/连接数趋势、restart=0

### Task 6.2: 4h 验收轮

- [ ] **Step 1: 重置签到状态 + 余额水位检查后执行 4h**（同 Task 6.1，duration=14400s）
- [ ] **Step 2: 验收判定**（浏览 P95<500ms、登录 P95<1s、签到 P95<800ms、提现 P95<1.5s、错误率<0.1%、无泄漏、restart=0）
- [ ] **Step 3: 资金对账**（Σ余额扣减=Σ成功提现金额，容差 0；不平立即停并排查）

### Task 6.3: 调优报告定稿

**Files:**
- Create: `D:\mydoc\workskill\doc\调优报告-snowy-cloud-5000并发-2026-11-06.md`

- [ ] **Step 1: 按设计文档 §8 结构成稿**（摘要/环境/各轮结果/归因/推荐副本表+参数清单/复测/附录）
- [ ] **Step 2: 附证据**（JTL、HTML 报告路径、仪表盘截图、ES 日志样本、资金对账结果）
- [ ] **Step 3: Commit**

---

## 测试启动事项清单（Prerequisites Checklist）

> 开压（R0 之后的正式轮次）前逐项打勾；任一不满足即阻断。责任方：你（业务/账号/权限）、我（工具/脚本/执行）。

### ⚠️ 首要重点提醒：提现打款渠道必须 mock（开压前第一确认项）

提现链路最后一跳——调用第三方出款渠道（支付宝/微信/银联/银行代付）——**必须是沙箱/挡板实现，禁止真实打款**。原因：170 RPS × 10 元/笔 × 4h ≈ 2477 万元/轮账面消耗，真实打款 = 真金白银外流 + 第三方风控封号；没有可用打款路径则提现请求全部卡死，整个提现场景压了也白压。
- **已确认方向（2026-11-06）**：测试环境属"已配沙箱/挡板"模式（场景 1），执行时验证其存在、返回成功/失败/超时行为与真实延迟（200~2000ms）
- 被 mock 的只有外部出款这一跳；提现服务内部的鉴权/余额校验/扣减/流水/审核/状态流转/MQ/回调**全部真实受压**
- 验证动作：R0 冒烟时人工发 3 笔提现，确认 ①不产生真实出款 ②余额扣减与流水正确 ③挡板日志可见

### A. 账号准备
| 事项 | 前提条件 | 事项要求（验收标准） | 责任方 |
|---|---|---|---|
| 5000 账号文件 | 已建好的账号导出 | `username,password` 两列 UTF-8 CSV；无重复、无空密码；提交到 `code/snowy-loadtest/data/`（**不入 Git**） | 你 |
| 账号↔VU 绑定 | 文件到位 | `validate_accounts.py --assign-to-vus` 输出 5000 行一对一分配 | 我 |
| 试登录可用性 | 登录契约确认 | 可用率 ≥95%；失败账号列入报告；<95% 先排查（验证码 mock/密码错误/封号）再开压 | 我 |
| 登录态质量 | 无 | R0 登录成功率 100%；压测中登录失败率>5% 即停轮归因 | 我 |

### B. 数据准备
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 提现金额文件（B 方案） | 无 | 5000 行 `vu_id,amount`，amount 固定 10.00，脚本校验通过 | 我 |
| 浏览商品 ID 池 | 现有真实数据（不造数） | `goods_ids.csv` ≥100 条（不足以"缓存全命中口径"标注）；列表/详情参数化引用 | 我+你确认来源 |
| 签到状态基线 | DB 写权限 | 每轮前重置签到记录+Redis 标记；重置后抽查 3~5 账号可重新签到 | 我 |
| 余额基线（B 方案） | DB 写权限 | **每账号一次性设置 5000 万**（目标表 **`member_user_ext.balance`**，C 端提现余额真实来源，非 finance_user_currency_account）；5000 账号共约 2500 亿，全计划消耗 <0.1%；每轮前只读抽查作为 sanity；流水/审核记录跨轮累积 | 你+我 |
| 资金对账 | 无 | 每轮按时间窗核对 Σ扣减=Σ成功提现（容差 0） | 我 |

### C. 验证码 / 短信 mock
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 验证码任意值通过 | 测试环境已支持 | 用任意值（如 `000000`）登录成功；**不得触发真实短信** | 你确认+我验证 |
| 短信通道隔离 | 无 | 压测环境短信 mock 或关闭；若会真发短信，账号池用完即停并评估成本 | 你 |
| 登录防刷白名单 | 入口有 IP 限流时 | 施压机 47.93.113.97 加入白名单；无限制则记录"无" | 你+运维 |

### D. 接口契约（四场景）
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 登录契约 | 无 | path/请求体字段/验证码字段/token 返回位置/业务码表 | 你（Swagger/抓包/后端） |
| 浏览契约 | 无 | 首页/列表/详情 path 与参数、业务码 | 你 |
| 签到契约 | 无 | path；**"已签到"幂等业务码**（关键！决定 35% 份额判定） | 你+后端 |
| 提现契约 | 无 | path/请求体/余额不足码/防重码/响应时间基线 | 你+后端 |

### E. 提现安全三查（缺一不可，R0 前完成）
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 打款渠道 mock | 测试环境 | **【重点·第一确认项】确认提现不真实打款（沙箱/mock）；有真实打款路径→禁止开压**；已确认方向：已配沙箱/挡板（场景1，执行时验证） | 你+后端 |
| 审核环节 | 无 | 确认自动/人工审核；B 方案不逐轮清理审核记录——确认堆积不影响性能与压测结果 | 你 |
| 防重与幂等 | 无 | 同账号并发提现的防重机制确认；重复请求返回业务码而非重复扣款 | 你+后端 |

### F. 环境与权限
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 集群就绪确认 | 部署完成 | 登录/浏览/签到/提现相关服务全部就绪、接口可通；**你确认基线冻结后开工** | 你 |
| HPA 暂停 | K8s 权限 | 压测迭代期间 HPA 暂停或改固定副本；压测后恢复 | 我（Rancher） |
| 扩容权限 | K8s 权限 | 我能执行 kubectl scale / 改 deployment 参数；每轮变更记录 | 你授权+我执行 |
| DB 写权限 | 无 | 重置脚本用的写账号（限测试库） | 你 |
| 环境纯净 | 无 | snowy-cloud 无其他业务共用（含外置 DB 实例隔离）；压测窗口不发版 | 你 |
| 施压机安全组 | 无 | 47.93.113.97 出口可达集群 ingress（443/对应端口） | 你+运维 |

### G. 监控
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| Prometheus/面板 | 集群监控已装或可装 | 能看：服务 CPU/内存/连接数/restart/HPA 状态 | 我（Phase 0 实测） |
| ES 日志 | ES 可达 | 能按服务+时间检索错误日志（压测归因证据） | 我 |
| InfluxDB+Grafana | 施压机 | RPS/RT 分位/activeThreads/错误率四面板可看 | 我（Task 1.4） |

### H. 施压机
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 服务器 | 已提供 | 47.93.113.97，**32c128G**（你负责调整），OS 可 root | 你 |
| 自证通过 | Task 1.1~1.5 | 空桩 ≥1800 RPS 且 CPU<70% | 我 |
| 网络连通 | 安全组 | 施压机 → 集群入口可达；DNS 解析正常 | 我验证 |

### I. 变更与窗口
| 事项 | 前提条件 | 事项要求 | 责任方 |
|---|---|---|---|
| 压测窗口 | 无 | 开压前通知相关方；窗口内不发版、不重启、不推配置 | 你 |
| 急停预案 | 无 | 停止条件：错误率>5% / 资金对账不平 / 服务 5xx 洪流 / 用户确认；执行方：我（`run-test.sh --stop` + 必要时 Sentinel/网关侧兜底） | 我+你 |
| 变更记录 | 无 | 每轮副本/参数变更记入 `doc/压测变更记录-2026-11-06.md` | 我 |

### J. 开工确认（R1 前最后一道门）
- [ ] 阶段 0 六项输入全部到位
- [ ] A~I 清单全部勾选
- [ ] R0 冒烟全绿
- [ ] 用户明确回复"确认开工"（基线冻结时点）

---

## Self-Review

- **Spec coverage**：设计文档 §4 执行序列（R0/R1/R2）→ Task 3.5/4.2/6.x；§5 施压架构 → Task 1.3；§5.2 测试计划 → Task 3.1~3.4；§5.3 数据准备 → Task 2.1~2.4；§6 监控 → Task 1.4/4.1；§7 迭代 → Task 5.x；§8 报告 → Task 4.3/5.3/6.3；§9 Phase 0 → 阶段 0 + 清单 D/E/F；§2 决策 #18（activeThreads 告警）→ Task 1.4 面板 + Task 6.1 判定。无遗漏。
- **Step scan**：每步含命令或验收标准；无"TBD/处理边界情况"类空步。
- **Type consistency**：`validate_accounts` 输出字段（vu_id/username/password）与 `login_check.py`、`reset_round.py` 引用的文件名 `accounts_assigned.csv`/`tokens_available.csv` 全文一致。
- **Review Focus**：五条均已在 Task 3.4（签到两码）、清单 C/D/E、Task 3.3（重登）、Task 1.4+6.1（activeThreads）落测试点。
- **Proportion**：计划约 1.2 倍于 spec，符合。

---
*计划版本：v1 · 2026-11-06 · 依据设计文档 v3（含 R2/R3 修订）*