# attack 攻击平台说明书

> 一句话：一套 **controller / agent 分层**的 L7 压测与打击框架 —— 配置驱动、逐级加压、
> 有 WAL 可续跑、有四条秒级停止路径、有 append-only 审计台账，全部能力在 mock 下可验证。

| 项 | 值 |
|---|---|
| 位置 | `snowy-loadtest/attack/` |
| 语言 / 依赖 | Python 3.7+；核心纯标准库，`paramiko`（多机）/ `h2`（HTTP/2）/ `psutil`（观测）三选装 |
| 规模 | 约 30 个代码文件 + 38 个测试套件；305 个用例 |
| 默认目标 | `mock-target.invalid:8443`（永不解析，**仓库里不放真实地址**） |
| 验证方式 | 全程 mock（内存网络替身），零出网 |

---

## 目录

1. [定位与边界](#1-定位与边界)
2. [架构总览](#2-架构总览)
3. [代码结构](#3-代码结构)
4. [攻击流程](#4-攻击流程)
5. [环境要求](#5-环境要求)
6. [快速开始](#6-快速开始)
7. [启动命令](#7-启动命令)
8. [配置说明](#8-配置说明)
9. [攻击模式](#9-攻击模式)
10. [观测指标与停止条件](#10-观测指标与停止条件)
11. [产物结构](#11-产物结构)
12. [中断与续跑](#12-中断与续跑)
13. [多机部署](#13-多机部署)
14. [测试与验证](#14-测试与验证)
15. [安全与隐私边界](#15-安全与隐私边界)
16. [常见问题](#16-常见问题)
17. [已知限制](#17-已知限制)

---

## 1. 定位与边界

**它是什么**：给自有服务做容量验证、韧性验证、WAF/CDN 有效性验证的 L7 压力工具。
按「分级加压 → 看指标 → 决定是否继续」的闭环跑，而不是一次性把流量打满。

**它不是什么**：

- 不是带宽型 DDoS（出向是请求头，不是大文件下载；烧 CDN 流量包需要的是另一类工具）
- 不是扫描器（不做端口扫描、子域枚举、源站发现）
- 不是免杀/绕过工具（不做 TLS 指纹伪造、代理池、验证码破解）

**使用前提**：目标必须写进 `conf/init.json` 的 `allow_targets`，且命令必须带 `--i-own-target`。
两条缺一条，控制器直接退出（码 20）。这是刻意的：防止手滑把流量甩到别人的域名上。

---

## 2. 架构总览

```
                     ┌──────────────────────────────────────┐
   conf/init.json ──▶│ controller.py（控制面，有状态）        │
                     │  plan → lease → gather → decide       │
                     │  WAL: state.json + events.jsonl       │
                     │  audit.jsonl（append-only）           │
                     └───────┬──────────────────┬───────────┘
                lib/transport│                  │lib/transport
                （本地管道 / SSH stdio，JSONL 一行一报文）
                     ┌───────▼──────┐    ┌──────▼───────┐
                     │ agent.py #1  │    │ agent.py #N  │
                     │ 执行一个 stage│    │ 执行一个 stage│
                     │ 每秒回报采样   │    │ 资源看护/自停  │
                     │ 可再分子进程   │    │              │
                     └───────┬──────┘    └──────┬───────┘
                             │ lib/engine            │
                     ┌───────▼───────────────────────▼──────┐
                     │ 9 种打击原语（http / http2 / …）       │
                     └──────────────────────────────────────┘
```

关键设计取舍：

| 决策 | 原因 |
|---|---|
| controller 有状态、agent 无状态 | agent 崩了随时换，状态只在 controller 的 WAL 里 |
| 传输用 SSH stdio，不开监听端口 | 不给执行机新增攻击面 |
| 每级跑完先过闸门再进下一级 | 「逐级提升」而不是「一把梭」 |
| 停止有四个入口 | 预算 / 闸门 / 哨兵 / EOF，任一路径都能秒级归零 |
| 审计匿名 | 只记做了什么，不记哪台机器的谁 |

---

## 3. 代码结构

```
attack/
├── controller.py          控制面：状态机、逐级下发、健康闸门、续跑、收尾
├── start.py               产品入口：向导 → 场景合并 → 执行 → HTML 报告
├── agent.py               执行面：JSONL 协议、单 stage 执行、资源看护、多进程分片
├── runner.py              兼容壳：老命令转 controller；--agent 转 agent；--list-modes
├── bootstrap.py           环境自检 / 国内源装包 / 内核参数 / --verify 冒烟
├── analyze.py             读 samples.jsonl 出 RPS 曲线与「打穿点」
├── gen_jmx_flood.py       JMeter 路线（读同一份 init.json 生成 flood.jmx + 建议命令）
├── run-attack.sh          多机：推代码 + 本机起 controller + 哨兵停
├── py.cmd                 Windows 解释器入口（自动探测，不硬编码路径）
│
├── conf/
│   └── init.json          唯一配置：目标 / 路径 / 分级 / 阈值 / 预算 / 窗口 / agent
│
├── lib/
│   ├── core/              核心 API：run / stage / pool / outcome / reporters
│   ├── verdict.py         判定器注册表（standard/slow/waf/cache）
│   ├── scenarios.py       场景包加载/合并/冲突矩阵
│   ├── scenario_schema.py 场景包校验
│   ├── report.py          HTML 报告（report_sections.py 为内置段落）
│   ├── wizard.py          向导流程（输入可注入）
│   ├── plugins.py         插件加载器（modes/judges/reports）
│   ├── plan.py            配置 → 不可变计划（总量均分、时间窗、plan_hash）
│   ├── schema.py          配置先验校验（键白名单 + 类型 + 区间）
│   ├── config.py          兼容层：target/stages/runtime 归一化
│   ├── safety.py          目标白名单 + 参数硬顶
│   ├── transport.py       本地子进程管道 / paramiko SSH，两种同构通道
│   ├── engine.py          9 种打击原语 + 状态码分类 + 延迟直方图 + 预算裁剪
│   ├── registry.py        模式注册表（@register）
│   ├── aggregate.py       多 agent 时间线聚合（缺秒不补 0）+ 精确分位
│   ├── budget.py          请求 / 出向字节 / 总时长三种预算
│   ├── wal.py             state.json 原子写 + events.jsonl 追加
│   ├── audit.py           append-only 台账，凭据自动剔除，operator 匿名
│   ├── tlsprofiles.py     TLS 指纹档位（python/chrome/firefox/safari）
│   └── mocknet.py         网络替身：内存 HTTP/1.1 + HTTP/2 服务端，零出网
│
├── tests/
│   ├── selftest.py        端到端 22 项
│   ├── run_all.py         一把跑完 21 个套件
│   ├── unit/              7 个模块级套件
│   └── mock/              7 个 mock 套件（状态码、CDN/WAF、HTTP2、贯通性、可移植性…）
│
├── scenarios/             场景包（cc-flood / slow-attack / waf-probe / cache-bypass）
├── plugins/               扩展点：modes / judges / reports（契约见 docs/attack-extending.md）
├── out/                   所有产物（每次 run 一个目录）
├── requirements.txt       依赖单一来源（bootstrap 会读它）
├── ENVIRONMENT.md         换机器用的环境清单
└── README.md              功能与验证说明
```

---

## 4. 攻击流程

### 4.1 一次 run 的七个阶段

```
 ① 读配置      conf/init.json → schema.validate（错就退出 21）
 ② 生成计划    plan.build_plan：分级、总量、预算、窗口、plan_hash
 ③ 前置闸门    时间窗（22）/ 目标白名单 + ack（20）/ 参数硬顶
 ④ 拉起 agent  本地子进程 或 SSH stdio；hello 握手，版本不符拒绝（24）
 ⑤ 逐级执行    每级：均分 conns/rps → 下发 lease → 按秒收采样 → 到点收尾
 ⑥ 闸门判定    5xx 率 / 403-429 率 / 挑战页率 / 传输错误率 / 掉速 / p95 / 预算
 ⑦ 收尾        stop → 关通道 → summary.json + audit.jsonl + state.json → 残留检查
```

### 4.2 状态机与落盘点

```
INIT → PLAN → STAGE_RUNNING → STAGE_EVAL ─┬─▶ STAGE_RUNNING（下一级）
                                          ├─▶ DONE
                                          └─▶ ABORTED
```

每个状态变化都写 `state.json`（tmp + `os.replace`，崩溃不会留半个 JSON），
并往 `events.jsonl` 追加一条。`--resume` 就是靠这份状态继续。

### 4.3 单级时序

```
controller                          agent
   │  lease{conns, rps, duration,     │
   │        mode, paths, budget_share}│
   ├────────────────────────────────▶ │ 校验：白名单 / ack / 参数
   │            ack{accepted:true}    │
   │◀────────────────────────────────┤
   │                                  │ 起 N 条连接（可再分 M 个子进程）
   │  sample{ok,err,5xx,403,p95,…}    │ 每秒一次
   │◀────────────────────────────────┤
   │  sample …                        │
   │                                  │ 到点 / 预算 / 资源阈值
   │  stage_done{ok,err,status,…}     │
   │◀────────────────────────────────┤
   │  stop                            │ 收尾，agent 继续待命（不退出）
   ├────────────────────────────────▶ │
```

---

## 5. 环境要求

完整清单见 [ENVIRONMENT.md](ENVIRONMENT.md)，这里是速查：

| 项 | 要求 |
|---|---|
| 系统 | Linux x86_64（推荐）/ Windows / macOS |
| Python | **≥ 3.7**（推荐 3.8–3.12） |
| 依赖 | 核心：无（纯标准库）<br>多机：`paramiko`<br>HTTP/2：`h2`<br>观测：`psutil` |
| 权限 | 普通用户即可；`syn` 需 root（且未接入协议，见 §17） |
| Linux 内核 | `ulimit -n ≥ 65535`、`somaxconn ≥ 32768`、端口区间 ≥ 10240–65535 |
| 网络 | controller 能 SSH 到执行机（多机）；目标端口可达；http2 需 TLS+ALPN |

一键准备：

```bash
python3 bootstrap.py --init conf/init.json        # 自检
python3 bootstrap.py --install                    # 国内源装缺的包
sudo python3 bootstrap.py --apply-sysctl --set-ulimit   # Linux 执行机
python3 bootstrap.py --verify                     # 全 mock 冒烟
```

---

## 6. 快速开始

```bash
cd attack

# 0) 产品入口（非技术用户）：向导 + 自动 HTML 报告
python3 start.py            # Windows 双击 start-attack.cmd

# 1) 环境
python3 bootstrap.py --verify

# 2) 改配置：把 target 和 allow_targets 换成你自己的入口
#    （仓库默认是 mock-target.invalid，改了才能打真实目标）

# 3) 只看计划，不发包
python3 controller.py --init conf/init.json --profile smoke --i-own-target --dry-run

# 4) 冒烟一级（50 连接 / 200 RPS / 30 秒）
python3 controller.py --init conf/init.json --profile smoke --i-own-target

# 5) 看结果
cat out/<run_id>/summary.json
python3 analyze.py out/<run_id>/stage-*
```

---

## 7. 启动命令

### 7.1 单机 · 按 profile 跑

| 场景 | 命令 |
|---|---|
| 冒烟（最轻） | `python3 controller.py --init conf/init.json --profile smoke --i-own-target` |
| 逐级加压（默认推荐） | `... --profile ramp --i-own-target` |
| 压满（不限速） | `... --profile saturate --i-own-target` |
| 慢速攻击面 | `... --profile slow --i-own-target` |
| 低速率贴阈值 | `... --profile stealth --i-own-target` |
| HTTP/2 多路复用 | `... --profile h2 --i-own-target`（目标须 https） |
| 场景体检（向导） | `python3 start.py`（Windows：`start-attack.cmd`） |
| 场景体检（专家） | `... --scenario cc-flood --intensity quick --i-own-target` |
| 场景 + HTML 报告 | `... --scenario cc-flood --intensity quick --html-report --i-own-target` |

### 7.2 覆盖参数（不写 profile，直接给数）

```bash
python3 controller.py --init conf/init.json \
  --target https://app.example.com \
  --paths /api/a /api/b \
  --mode http,cachebypass \
  --conns 2000 --rps 50000 --duration 300 \
  --workers 4 --pipeline 2 --read-mode header \
  --tls-profile chrome --spoof-xff \
  --i-own-target
```

给了 `--conns` 就退化为**单级**；不给则按 profile 的分级跑。

### 7.3 只看计划 / 列模式

```bash
python3 controller.py --init conf/init.json --profile ramp --i-own-target --dry-run
python3 runner.py --list-modes
```

### 7.4 停止

```bash
touch out/<run_id>/STOP          # 本地哨兵，秒级生效
./run-attack.sh stop             # 多机：写远端哨兵
Ctrl-C                           # 走同一收尾路径
```

### 7.5 续跑

```bash
python3 controller.py --init conf/init.json --out out/<run_id> --resume <run_id>
```

### 7.6 多机

```bash
export REMOTE_HOSTS=h1,h2,h3 REMOTE_USER=root REMOTE_PASS=***
# conf/init.json 的 agents 里写同样三台，kind=ssh
./run-attack.sh start --profile ramp
./run-attack.sh status
./run-attack.sh pull out/cluster-1
```

### 7.7 JMeter 路线（可选）

```bash
python3 gen_jmx_flood.py jmx/flood.jmx --init conf/init.json
# 输出可直接粘的 setup/run-test.sh 命令
```

---

## 8. 配置说明

全部配置在 `conf/init.json`，`${ENV}` / `${ENV:默认值}` 会从环境变量展开。

### 8.1 target（目标）

| 字段 | 默认 | 说明 |
|---|---|---|
| `scheme` | `http` | `http` / `https`；https 才做 TLS |
| `host` | `mock-target.invalid` | 域名或 IP；**仓库里保持占位** |
| `port` | `8443` | 1–65535 |
| `method` | `GET` | GET/POST/PUT/PATCH/DELETE/HEAD |
| `sni` | 空→用 host | TLS SNI |
| `host_header` | 空 | 直连源站时填真实域名，Host 头用这个（vhost 不会 404） |

### 8.2 paths（热点路径池）

```json
"paths": ["/api/shop/product/clientPage?current=1&size=20", "/api/shop/homeConfig/client"]
```

- 每次请求从池里**随机取一条**；不做登录→浏览→签到→提现这类业务链路。
- `cachebypass` 模式会在此基础上再拼随机 query，强制回源。
- 支持 `${DETAIL_ID:1}` 这种带默认值的环境变量。

### 8.3 profiles（分级方案）

| profile | 分级（连接 / RPS / 秒） | 用途 |
|---|---|---|
| `smoke` | 50/200/30 | 冒烟，验证链路通 |
| `ramp` | 200/2000/60 → 500/5000/60 → 1000/12000/90 → 2000/25000/90 → 4000/50000/120 | 逐级加压（默认） |
| `saturate` | 2000/不限/60 → 6000/不限/90 → 12000/不限/120 | 压满，看打穿点 |
| `h2` | 4/3000/60 → 8/6000/90（mode=http2） | HTTP/2 多路复用 |
| `stealth` | 20/30/300 → 40/60/300 | 低速率贴 WAF 阈值 |
| `slow` | 1000/不限/120 → 3000/不限/120（slowloris） | 连接表/超时 |

**规则**：`conns` 单调不减，否则启动前拒绝（退出 21）。
`stages[].conns/rps` 是**全网总量**，controller 按 agent 数均分下发。

### 8.4 health（闸门）

| 字段 | 默认 | 触发后 |
|---|---|---|
| `abort_error_rate_pct` | 8 | 传输层异常率超线 → 停 |
| `abort_server_err_rate_pct` | 5 | 目标 5xx 占比超线 → 停（已在报错，别加压） |
| `abort_block_rate_pct` | 60 | 403/429 占比超线 → 停（被 WAF 挡住） |
| `abort_challenge_rate_pct` | 50 | WAF 挑战页占比超线 → 停（打不到源站） |
| `abort_p95_ms` | 0 | p95 超线 → 停；0 = 关闭 |
| `degrade_tolerance` | 0.35 | 并发翻倍但 RPS 跌 >35% → 判饱和，停 |
| `cooldown_s` | 15 | 级间冷却（给连接/端口回收） |
| `min_stage_seconds` | 20 | 阶段太短不做掉速判定 |
| `slow_p95_ms` | 1000 | verdict 判 `reached_origin_slow` 的阈值 |

### 8.5 budget（总量预算）

| 字段 | 默认 | 说明 |
|---|---|---|
| `max_requests` | 0 | 累计请求数上限（ok+err+各类状态码都算）；0=不限 |
| `max_bytes` | 0 | **出向**字节上限；0=不限 |
| `max_total_seconds` | 0 | 整次 run 总时长；0=不限 |

预算在 controller 逐秒判定，agent 侧再按 `budget_share` 做**逐请求**裁剪，
超发量只等于在途 pipeline 数。

### 8.6 window（时间窗）

```json
"window": { "start": "22:00", "end": "06:00", "tz": "Asia/Shanghai" }
```

跨零点自动识别。不在窗口内启动 → 退出 22；`--force-window` 需与 `--i-own-target` 同时给才生效。

### 8.7 runtime（运行参数）

| 字段 | 默认 | 说明 |
|---|---|---|
| `workers` | 1 | **agent 内分片进程数**（>1 走子进程，采样转发、结算合并） |
| `procs` | 0 | v1 旧名，`workers` 优先 |
| `read_mode` | `header` | `none` 只发不读 / `header` 读到响应头 / `body` 读干正文 |
| `pipeline` | 1 | 单连接每次发几个请求（HTTP/1.1 pipelining） |
| `h2_streams` | 50 | http2 每连接并发流数 |
| `tls_profile` | `python` | `python` / `chrome` / `firefox` / `safari` |
| `spoof_xff` | true | 伪造 X-Forwarded-For / X-Real-IP / Client-IP |
| `connect_timeout` / `read_timeout` | 10 / 10 | 秒 |
| `error_backoff` | 0.05 | 单连接异常后的退避 |
| `max_restarts` | 3 | 分片进程崩溃自动重启次数 |
| `body_limit` | 262144 | `read_mode=body` 最多读多少字节 |
| `output_dir` | `out` | 产物根目录 |

### 8.8 limits（硬顶，防止把自己打死）

`max_rps 2e6` / `max_conns 2e5` / `max_procs 256` / `max_duration 7200` /
`max_body_size 64MiB` / `max_pipeline 512`。超了启动前就拒（退出 21）。

### 8.9 agents（执行端清单）

```json
"agents": [
  { "id": "local",  "kind": "local" },
  { "id": "engine1","kind": "ssh", "host": "h1", "user": "root",
    "dir": "/opt/snowy-attack", "python": "python3" }
]
```

**凭据不进文件**：密码 / 密钥只从 `REMOTE_PASS` / `SSH_KEY` 读取；
`plan_hash` 只算 `id/kind/host`，换凭据不影响指纹。

### 8.10 allow_targets（白名单）

只有列在这里的 host[:port] 才允许打。支持 `*.example.com` 通配。
默认只有 `mock-target.invalid`——**打真实目标必须手动加**。

---

## 9. 攻击模式

| 模式 | 打什么 | 需要的条件 | 典型用途 |
|---|---|---|---|
| `http` | L7 请求洪泛（keep-alive，可 pipelining） | 无 | 通用，默认 |
| `cachebypass` | 随机 query/UA/XFF 强制回源 | 无 | 打 CDN 后面的源站 |
| `http2` | 一条连接挂 N 个流 | https + `h2` 库 | 更接近浏览器行为 |
| `slowloris` | 慢速头发送，占连接表 | 无 | nginx `worker_connections` |
| `slowpost` | 大 Content-Length + 1 字节/10s | 无 | 反代 body buffer |
| `connhold` | 连上不发完整请求 | 无 | accept 队列 |
| `tlshs` | 只做 TLS 握手就断 | 无 | 握手 CPU |
| `range` | 单请求上千 byte-range | 无 | 响应放大 |
| `udp` | UDP 直灌 | 目标有 UDP 端口 | DNS/NTP |

组合写法：`--mode http,cachebypass,range`（连接数按模式均分）。

产品化用法是**场景包**（`scenarios/*.json`）：场景选择 mode/paths/health/budget 与报告文案，
`--scenario NAME --intensity quick|standard` 即可；新增场景 = 加一个 JSON，不改代码。
场景包只能调 `health/budget`，**不允许**声明 `allow_targets/limits/agents/target`。
新增攻击模式放 `plugins/modes/*.py`（`@registry.register`），契约见 `docs/attack-extending.md`。

---

## 10. 观测指标与停止条件

### 10.1 指标

| 指标 | 含义 | 来源 |
|---|---|---|
| `ok` | 2xx/3xx 响应数 | engine 解析状态行 |
| `server_err` | 5xx | 同上 |
| `blocked` | 403/429（WAF/限流） | 同上 |
| `client_err` | 其它 4xx | 同上 |
| `challenge` | WAF 挑战页（状态码可能是 200） | 响应头/前 1KB 内容特征 |
| `err` | 连接层异常（超时/重置/拒连） | 异常计数 |
| `p50_ms` / `p95_ms` | 延迟分位（5ms–10s 直方图，合并后精确计算） | engine |
| `origin_reach_pct` | 真正到达源站的比例（2xx+3xx+5xx+其它4xx）/ 总请求 | controller |
| `verdict` | `reached_origin` / `reached_origin_slow` / `target_degraded` / `blocked_at_edge` / `mixed` / `no_traffic` | controller |
| `effective_rps` | 按 ok 算的有效吞吐 | controller |

### 10.2 停止条件（全部秒级）

| 触发 | 判定 | stop_reason |
|---|---|---|
| 预算 | 请求数/出向字节/总时长越线 | `budget:*` |
| 目标故障 | 5xx 率 > 5% | `server_err …` |
| 打不进去 | 403/429 > 60% | `blocked …` |
| 挑战页 | challenge > 50% | `challenge …` |
| 延迟崩坏 | p95 > `abort_p95_ms`（默认关） | `p95 …` |
| 饱和 | 并发翻倍但 RPS 跌 >35% | `saturated?` |
| 传输异常 | 异常率 > 8% | `error_rate …` |
| 资源 | FD >90% / RSS 超预算 | `resource:fd/rss` |
| 人为 | `STOP` 哨兵 / Ctrl-C | `killswitch:file` / `interrupted` |

### 10.3 退出码

| 码 | 含义 |
|---|---|
| 0 | 正常（含「闸门主动停」——那是保护性停止） |
| 4 | 收尾发现残留进程 |
| 20 | 目标不在白名单 / 缺 `--i-own-target` |
| 21 | 配置 schema 不合法 |
| 22 | 不在时间窗内 |
| 24 | agent 起不来 / 拒绝 lease（含协议版本不符，23 为预留码） |
| 25 | `--resume` 指向不存在或已结束的 run |

---

## 11. 产物结构

```
out/<run_id>/
├── state.json          阶段 / 总量 / 预算已花 / 停止原因（续跑依据，原子写）
├── events.jsonl        事件流：run_init / phase / stage_summary / resume / run_end
├── audit.jsonl         台账：run_start / stage_done / run_end（含 plan_hash，operator 匿名）
├── summary.json        运行汇总（旧键兼容 + 新指标）
├── report.html         自包含 HTML 体检报告（--html-report / 向导默认生成）
└── stage-01-conns200/
    ├── samples.jsonl   每秒一行：agent / ok / err / 各类状态码 / p95 / attempt
    └── summary.json    该级汇总（含 per_agent 均分、shards、shed、status_counts）
```

`summary.json` 关键字段：

```json
{
  "run_id": "20261206-201500",
  "stages_run": 3, "stages_planned": 5,
  "ok_total": 812345, "err_total": 12,
  "server_err_total": 0, "blocked_total": 812300, "challenge_total": 0,
  "status_counts": {"403": 812300},
  "origin_reach_pct": 0.0,
  "verdict": "blocked_at_edge",
  "p95_ms": 5,
  "stopped_reason": "blocked 100.00% > 60.00%",
  "budget": {"spent": {"requests": 812312, "bytes": 316900000, "seconds": 61.2}},
  "audit_path": "out/.../audit.jsonl",
  "shards": 2, "teardown_residue": false
}
```

---

## 12. 中断与续跑

**中断**：Ctrl-C、`STOP` 哨兵、controller 被 kill 都走同一收尾路径；
controller 消失时 agent 读到 stdin EOF，1 秒内关全部连接退出（孤儿防护）。

**续跑**：

```bash
python3 controller.py --init conf/init.json --out out/<run_id> --resume <run_id>
```

- 已完成的阶段**沿用实际量，不重复计数**；
- 被中断的那一级**整段重跑**（不拼接半段，避免分母不一致）；
- 重跑的阶段在 `events.jsonl` 记 `resume`，samples 行带 `attempt`；
- 预算把上一轮已花的算进来（不能靠「打断再续」绕过）。

---

## 13. 多机部署

```bash
# 1) 三台执行机装环境
for h in h1 h2 h3; do ssh $h 'python3 -V'; done

# 2) 本机推代码 + 起 controller
export REMOTE_HOSTS=h1,h2,h3 REMOTE_USER=root REMOTE_PASS=***
./run-attack.sh start --profile ramp

# 3) 观察 / 停止 / 回收
./run-attack.sh status
./run-attack.sh stop
./run-attack.sh pull out/cluster-1
```

- 总量按 agent 数均分（`stages[].conns` 是全网总量）；
- 掉一台默认 **ABORT**（聚合 RPS 会假性下跌，避免误判饱和）；
- 传输走 SSH stdio，远端 agent 不监听任何端口。

---

## 14. 测试与验证

```bash
python3 tests/run_all.py                 # 38 个套件 / 305 个用例
python3 tests/run_all.py --json out/test-report.json
python3 tests/selftest.py                # 只跑端到端 22 项
```

| 套件 | 用例 | 覆盖 |
|---|---|---|
| `unit/`（schema/plan/registry/state/transport/agent/controller） | 66 | 配置、均分、WAL、预算、审计、传输、协议 |
| `mock/test_mocknet.py` | 10 | 内存网络替身、真实连接拦截、DNS 假解析 |
| `mock/test_engine_mock.py` | 16 | 9 种原语全行为、降载、精确预算 |
| `mock/test_agent_mock.py` | 10 | 协议、白名单拒绝、EOF 自停、资源停 |
| `mock/test_controller_mock.py` | 12 | 多级、均分、预算、哨兵、续跑、退出码 |
| `mock/test_status_classify.py` | 10 | 2xx/3xx/4xx/5xx 归类、p95、5xx/403 闸门 |
| `mock/test_cdn_waf.py` | 11 | 挑战页识别、Host 覆盖、verdict |
| `mock/test_http2_tls.py` | 12 | HTTP/2 多路复用、TLS 四档位 |
| `mock/test_improvements.py` | 7 | body 读模式、直方图分位、延迟闸门、workers |
| `mock/test_e2e_features.py` | 7 | 新功能贯通性（配置 → lease → agent → summary） |
| `mock/test_portability.py` | 8 | requirements、文件清单、`--verify`、缺包降级 |
| `mock/test_no_fingerprint.py` | 7 | 主机名/路径/本机 IP/代理变量不许进代码 |
| `mock/test_no_real_target.py` | 4 | 静态扫描 + 运行时 blocked 为空 |
| `selftest.py` | 22 | 端到端全流程 |

**全程零出网**：`ATTACK_MOCK=1` 把 `asyncio.open_connection`、DNS、`socket.connect/sendto`
全部替换为内存实现；目标固定为 `mock-target.invalid`。

---

## 15. 安全与隐私边界

| 机制 | 行为 |
|---|---|
| 目标白名单 | `allow_targets` 不在列表里 → 退出 20 |
| 显式确认 | 必须 `--i-own-target`，否则退出 20 |
| 参数硬顶 | `limits` 超限 → 退出 21 |
| 审计 | append-only，凭据自动剔除，operator 默认 `anonymous` |
| 无机器特征 | agent hello 只发 `agent_id`/`cpu`/`has_proc`；不发主机名/PID/平台 |
| 无本地地址 | 默认目标是 `.invalid` 占位；仓库里不留真实 IP/域名 |
| 无系统代理 | 攻击流量走原始 socket，不读 `HTTP(S)_PROXY` |
| 本地工具边界 | 不做线上归属验证；归属确认 = 显式输入 + 审计留痕，不是托管服务 |
| 场景数据边界 | 场景包只能调 `health/budget`，不能声明 `allow_targets/limits/agents/target` |
| 可追溯 | `plan_hash` 固定「这次按什么配置打的」 |

守门测试：`mock/test_no_fingerprint.py` + `mock/test_no_real_target.py`（共 11 项）。

---

## 16. 常见问题

| 现象 | 原因 / 处理 |
|---|---|
| 退出码 20 | 目标不在 `allow_targets`，或漏了 `--i-own-target` |
| 退出码 21 | `conf/init.json` 字段类型/区间错，stderr 会指出字段名 |
| 退出码 22 | 不在 `window` 时间窗内 |
| 退出码 24 | agent 起不来：检查 python 路径、SSH 凭据、sentinel 目录权限 |
| 退出码 25 | `--resume` 指向的 run 已完成或不存在 |
| `verdict=blocked_at_edge` | 全被 WAF 挡：换动态接口 / 直连源站 / 降速（`stealth`） |
| `verdict=target_degraded` | 目标已在 5xx，闸门会停，别继续加压 |
| `origin_reach_pct` 很低 | 流量停在 CDN 边缘；配 `host_header` 打源站 |
| `http2` 报缺库 | `pip install -i https://mirrors.aliyun.com/pypi/simple h2` |
| `has_proc=False` | Windows/受限环境正常，只是不采集 FD/RSS |
| 报表带宽对不上 | `bytes_total` 含回程；出向看 `out_bytes_total` |

---

## 17. 已知限制

1. **`syn` 模式未接入协议**：`engine.syn_flood_blocking()` 是可调用的实验函数，但 agent/controller 不支持它（会报未知模式）。要做得单开任务。
2. **TLS 指纹是近似**：stdlib `ssl` 不能重排 TLS 扩展，而 JA3 的主体是扩展顺序，所以只是「不那么像脚本」，不是伪装浏览器。
3. **单一来源 IP**：多机就是多个 IP，per-IP 阈值逐个触发；真分布式需要住宅代理池，属采购而非代码。
4. **带宽型攻击不在范围**：本工具是 RPS 型，烧 CDN 流量包需要另一类工具。
5. **没有源站发现能力**：不做扫描，源站 IP 需自己提供（DNS 历史 / CT 日志 / 云控制台）。
6. **续跑重跑整段**：被打断的那一级整段重来，统计以最后一次 attempt 为准。
7. **Windows 无 `/proc`**：资源看护降级为「只报不动」。
8. **不做线上归属验证**：本地工具用「显式确认 + 审计」代替；不托管，也不提供域名归属证明服务。
9. **场景包可调 health/budget**（如 waf-probe 需要关闭挑战页闸门才能持续观测），但**不能**覆盖 `allow_targets/limits`；目标保护的最终约束是预算与硬顶。

---

## 附：一页速查

```bash
# 环境
python3 bootstrap.py --install && python3 bootstrap.py --verify

# 计划
python3 controller.py --init conf/init.json --profile smoke --i-own-target --dry-run

# 跑
python3 controller.py --init conf/init.json --profile ramp --i-own-target

# 停
touch out/<run>/STOP

# 续
python3 controller.py --init conf/init.json --out out/<run> --resume <run>

# 看
python3 analyze.py out/<run>/stage-*
cat out/<run>/summary.json | python3 -m json.tool

# 测
python3 tests/run_all.py
```