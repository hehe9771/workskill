# attack/ — controller / agent 分层打击框架（v2）

完整说明书（代码结构 / 攻击流程 / 配置 / 命令 / 产物 / 限制）见
[ATTACK_PROJECT.md](ATTACK_PROJECT.md)。本文只讲功能与验证。

由 `snowy-loadtest` 压测栈改造。v1 是「单进程 runner + shell 分发」，v2 把编排层拆成
控制面（有状态、可续跑、有台账）和执行面（无状态、可随时被杀）。
v3（2026-12-07 产品化）在此之上加了向导、场景包、HTML 报告与插件扩展点。

## 产品入口（非技术用户）

```bash
python3 start.py            # 向导：网址 → 归属确认 → 场景 → 力度 → 自动出报告
start-attack.cmd            # Windows 双击入口（UTF-8）
```

- 场景包在 `scenarios/`（cc-flood / slow-attack / waf-probe / cache-bypass），新增场景 = 加一个 JSON；
- 报告写到 `out/<run_id>/report.html`（自包含，可直接发给人看）；
- 扩展点：`plugins/{modes,judges,reports}/`，契约见 [../docs/attack-extending.md](../docs/attack-extending.md)；
- 专家命令不变：`controller.py` / `runner.py`，新增 `--scenario / --intensity / --html-report`。

设计文档：[2026-12-06-attack-framework-v2-design.md](../../docs/superpowers/specs/2026-12-06-attack-framework-v2-design.md)
实施计划：[2026-12-06-attack-framework-v2.md](../../docs/superpowers/plans/2026-12-06-attack-framework-v2.md)

```
conf/init.json ──▶ controller.py ──通道(lib/transport)──▶ agent.py × N
                     │  状态机 + WAL + 预算 + 审计              │  执行一个 stage
                     │  STAGE_EVAL 决定下一级 / 停               │  每秒回报 + 自停
                     └─ out/<run>/state.json / events.jsonl     └─ EOF/哨兵/stop 秒级退出
```

## 目录

| 文件 | 职责 |
|---|---|
| `controller.py` | 控制面：plan → 逐级下发 → 聚合 → 健康判定 → 续跑/收尾 |
| `start.py` | 产品入口：向导 → 场景合并 → 执行 → HTML 报告 |
| `lib/scenarios.py` | 场景包加载/合并（`--scenario/--intensity` 冲突矩阵） |
| `lib/report.py` | 自包含 HTML 报告（`report_sections.py` 为内置段落） |
| `lib/wizard.py` | 向导流程（输入可注入） |
| `scenarios/*.json` | 场景包（数据驱动，新增场景不改代码） |
| `plugins/{modes,judges,reports}/` | 代码扩展点（契约见 `docs/attack-extending.md`） |
| `agent.py` | 执行面：stdlib JSONL 协议，只跑一个 stage，白名单自校验 |
| `runner.py` | 兼容壳：老命令照跑；`--agent` 转 agent；`--list-modes` 看模式表 |
| `bootstrap.py` | 前置环境检测 + 国内源自动装（pip/内核参数/FD/apt/目标探测） |
| `lib/plan.py` | init.json → 不可变 plan（总量均分、窗口、plan_hash） |
| `lib/schema.py` | 配置先验校验（白名单键 + 类型 + 区间，错在开跑前拦） |
| `lib/wal.py` | `state.json` 原子写 + `events.jsonl` 追加（续跑的依据） |
| `lib/budget.py` | 请求/字节/时长三种预算；续跑把已花量并进来 |
| `lib/audit.py` | append-only `audit.jsonl`，凭据自动剔除 |
| `lib/registry.py` | 模式注册表（`@register`），替掉手写字典 |
| `lib/transport.py` | 本地管道 / paramiko SSH 两种同构通道；有界队列 + 丢帧计数 |
| `lib/aggregate.py` | 多 agent 时间线聚合（缺秒不补 0） |
| `lib/engine.py` | 打击原语（9 种模式）+ 连接注册表 + 精确预算裁剪 |
| `conf/init.json` | **唯一配置**：目标 / 热点 path / 分级 / 健康 / 预算 / 窗口 / agent 清单 |
| `run-attack.sh` | 多机：推代码 + 本机起 controller + 哨兵停 |
| `tests/selftest.py` | 22 项端到端自检（只打 127.0.0.1） |
| `tests/unit/*.py` | 7 个模块级测试套件（共 60 项） |

## 0. 在另一台电脑上从零开始

完整清单见 [ENVIRONMENT.md](ENVIRONMENT.md)（平台、Python 版本、依赖、内核参数、权限、常见问题）。
三步验证：

```bash
cd attack
python3 bootstrap.py --init conf/init.json     # 1) 自检：python/pip/文件/依赖/资源
python3 bootstrap.py --install                 # 2) 缺什么装什么（阿里云→清华→中科大→腾讯云）
python3 bootstrap.py --verify                  # 3) 全 mock 冒烟：证明这台机器能跑
```

依赖只有三个，且都可选（单一来源 [requirements.txt](requirements.txt)）：

| 包 | 用途 | 不装的影响 |
|---|---|---|
| `paramiko` | 多机：controller 走 SSH 拉起远端 agent | 只能单机跑 |
| `h2` | `mode=http2`（含 HPACK） | 该模式报错，其它模式正常 |
| `psutil` | bootstrap 读内存 | 内存项显示「无法读取」 |

**核心发包逻辑是纯标准库**：只跑单机 HTTP/1.1 时，三个包一个都不用装。

`bootstrap.py` 现在还会检查**必需文件是否齐全**（agent/controller/lib/conf 共 11 个），
缺文件直接列出来，不用等跑到一半才发现。

## 1. 配置（conf/init.json）

```json
{
  "target":  { "scheme": "https", "host": "app.example.com", "port": 443, "method": "GET" },
  "paths":   ["/api/webapp/shop/product/clientPage?current=1&size=20", "/api/webapp/shop/homeConfig/client"],
  "profiles": { "ramp": { "stages": [ {"conns": 200, "rps": 2000, "duration": 60}, ... ] } },
  "health":   { "abort_error_rate_pct": 8, "degrade_tolerance": 0.35, "cooldown_s": 15 },
  "budget":   { "max_requests": 0, "max_bytes": 0, "max_total_seconds": 0 },
  "window":   {},
  "agents":   [ { "id": "local", "kind": "local" } ],
  "allow_targets": ["app.example.com", "app.example.com:443"]
}
```

- `stages[].conns / rps` 是**全网总量**，controller 按 agent 数均分下发（余数给前几台）。
- `${ENV}` / `${ENV:默认值}` 从环境变量取；解析不了会在 bootstrap 报 WARN。
- 分级必须**逐级提升**（conns 不允许回退），否则启动前拒绝。
- 凭据永远不进这个文件：多机只用 `REMOTE_PASS` / `SSH_KEY`，`plan_hash` 也不含它们。

## 2. 跑

```bash
# 0) 环境
python3 bootstrap.py --init conf/init.json --install --check-target

# 1) 只看计划
python3 controller.py --init conf/init.json --profile ramp --i-own-target --dry-run

# 2) 冒烟一级 / 分级加压 / 慢速攻击面
python3 controller.py --init conf/init.json --profile smoke --i-own-target
python3 controller.py --init conf/init.json --profile ramp  --i-own-target
python3 controller.py --init conf/init.json --profile slow  --i-own-target

# 3) 老命令照跑（走兼容壳，单级）
python3 runner.py --init conf/init.json --target https://app.example.com \
    --conns 2000 --rps 50000 --duration 300 --mode http,cachebypass --i-own-target

# 4) 停（三条都行，都是秒级）
touch out/<run>/STOP
./run-attack.sh stop
#   Ctrl-C 也走同一收尾路径

# 5) 续跑（controller 崩了/被 kill 之后）
python3 controller.py --init conf/init.json --out out/<run> --resume <run_id>

# 6) 看结果
python3 analyze.py out/<run>/stage-*
```

多机：

```bash
export REMOTE_HOSTS=h1,h2,h3 REMOTE_USER=root REMOTE_PASS=***
# init.json 的 agents 里放同样三台 kind=ssh
./run-attack.sh start --profile ramp
./run-attack.sh status
./run-attack.sh stop
```

## 3. 四种停止（都是秒级、都有台账）

| 触发 | 机制 | 记账 |
|---|---|---|
| 预算耗尽 | controller 每秒判定 + agent `_write` 前置裁剪（超发只等于在途 pipeline） | `stop_reason=budget:*` |
| 健康闸门 | 错误率 > 阈值；或并发翻倍但聚合 RPS 跌 > 阈值 | `stop_reason=error_rate/saturated` |
| killswitch | 本地 `out/<run>/STOP`、远端 `/var/run/snowy-attack.stop`、SSH EOF | `stop_reason=killswitch:file` |
| 资源看护 | FD >90% 或 RSS 超预算硬停；FD >70% 只降载 | `stop_reason=resource:fd/rss` |
| 目标 5xx | `server_err_rate > abort_server_err_rate_pct`（默认 5%） | `stop_reason=server_err ...` |
| 被打不动 | `blocked_rate > abort_block_rate_pct`（默认 60%，403/429） | `stop_reason=blocked ...` |

controller 消失 → agent 读到 stdin EOF → 1 秒内关全部连接退出（孤儿防护）。
所有路径收尾顺序固定：广播 stop → 关通道 → 写 `state.json`/`summary.json`/`audit.jsonl` → 检查残留。

## 4. 产物

```
out/<run>/
├── state.json          阶段/总量/预算已花/停止原因（续跑依据，原子写）
├── events.jsonl        事件流：run_init / phase / stage_summary / resume / run_end
├── audit.jsonl         append-only 台账：run_start / stage_done / run_end（含 plan_hash）
├── summary.json        兼容 v1 的全部键 + run_id/audit_path/budget/agents/degraded
└── stage-01-conns200/
    ├── samples.jsonl   每秒一行：agent / ok / err / bytes / conns_open / attempt
    └── summary.json    该级汇总（含 per_agent 均分、shed、dropped_samples）
```

`summary.json` 旧键（`stages[i].ok_total / plan.conns / avg_rps / peak_rps ...`）全部保留，只做加法，
所以 `analyze.py` 与 v1 的 13 项自检不用改。

## 5. 退出码

| 码 | 含义 |
|---|---|
| 0 | 正常（含「健康闸门/预算主动停」——这是保护性停止，不是失败） |
| 4 | 收尾发现残留进程 |
| 20 | 目标不在白名单 / 缺 `--i-own-target` |
| 21 | 配置 schema 不合法 |
| 22 | 不在允许的时间窗内 |
| 23 | agent 协议版本不符 |
| 24 | agent 起不来或拒绝 lease |
| 25 | `--resume` 指向不存在或已结束的 run |

## 6. 模式

| mode | 打什么 | 备注 |
|---|---|---|
| `http` | L7 请求洪泛（keep-alive、可 pipelining） | 默认 |
| `cachebypass` | 随机 query/UA/XFF 强制回源 | 打 CDN 后面的源站 |
| `slowloris` | 慢速头滴注 | 占连接表 |
| `slowpost` | 大 Content-Length + 1 字节/10s | 占后端 read timeout |
| `connhold` | 连上不发完整请求 | accept 队列 |
| `tlshs` | 只做 TLS 握手就断 | 握手 CPU |
| `http2` | HTTP/2 多路复用（一条连接挂 N 个流） | 更接近浏览器行为；需 https 目标 + `h2` 库 |
| `range` | 单请求上千 byte-range | 响应放大 |
| `udp` | UDP 直灌 | DNS/NTP |
| `syn` | 半开连接洪水（root） | TCP 栈 |

加模式：在 `lib/engine.py` 写 `@registry.register("名字", params=(...))`，无需改任何字典。

产品化用法是**场景包**（`scenarios/*.json`）：场景选择 mode/paths/health/budget 与报告文案；
新增模式也可以放 `plugins/modes/*.py`（同样 `@registry.register`），不改 `lib/engine.py`。
场景包只能调 `health/budget`，**不允许**声明 `allow_targets/limits/agents/target`。

## 7. 验证（全部 mock，零出网）

一条命令跑完 38 个套件 / 305 个用例（含 selftest）：

```bash
python3 tests/run_all.py --json out/test-report.json
```

`run_all` 给每个子进程注入 `ATTACK_MOCK=1`，于是：

| 层 | mock 方式 |
|---|---|
| `asyncio.open_connection` | 换成内存连接：`MockWriter` 解析请求、自己生成 HTTP 响应 |
| `socket.gethostbyname` / `getaddrinfo` | 固定返回 `203.0.113.10`（RFC 5737 文档地址），**不查 DNS** |
| `socket.socket.connect` | 一律抛错并记进 `blocked`（真实出网立刻失败，不会静默漏网） |
| `socket.socket.sendto` | 只计数不发送（UDP / raw SYN 都走这里） |
| `loop.create_datagram_endpoint` | 假 transport |

目标统一写 `mock-target.invalid`（RFC 2606 保留域名，永不解析）。**不碰任何真实 IP / 域名**，
连 127.0.0.1 都不作为打击目标 —— 唯一放行的是 asyncio 自管道用的回环，且不计入统计。

套件：

| 套件 | 用例 | 覆盖 |
|---|---|---|
| `unit/test_schema|plan|registry|state|transport` | 48 | 配置校验、均分/窗口/指纹、注册表、WAL、预算、审计、传输层 |
| `unit/test_agent.py` | 9 | agent 协议（mock 目标） |
| `unit/test_controller.py` | 9 | controller 端到端（mock 目标） |
| `mock/test_mocknet.py` | 10 | 替身自身：请求解析、DNS 假解析、真实连接被拦、UDP/raw 计数 |
| `mock/test_engine_mock.py` | 16 | 9 种原语全部行为 + 连接池降载 + 精确预算 + 零真实 socket |
| `mock/test_agent_mock.py` | 10 | hello/lease/ack/采样/多模式/预算自停/EOF/资源停/白名单拒绝 |
| `mock/test_controller_mock.py` | 12 | 多级、多 agent 均分、预算、哨兵、续跑、schema/窗口/白名单退出码、审计、资源停 |
| `mock/test_status_classify.py` | 10 | 状态码分类（2xx/3xx/4xx/5xx）、p50/p95、5xx 与 403/429 触发闸门、summary/audit 新指标 |
| `mock/test_cdn_waf.py` | 11 | 挑战页识别（cf-mitigated / x-amzn-waf-action / 挑战正文）、Host 覆盖直连源站、verdict 判定、stealth profile |
| `mock/test_http2_tls.py` | 12 | HTTP/2 多路复用、流级预算、403 归类、缺库报错；四个 TLS 档位的版本/套件/ALPN 生效情况 |
| `mock/test_no_fingerprint.py` | 7 | 主机名/绝对路径/本机 IP/代理变量/UA 域名都不许进运行时代码 |
| `mock/test_portability.py` | 8 | requirements 解析、必需文件齐全、bootstrap JSON 报告、`--verify` 冒烟、文档与依赖同步、**没装 h2 / 没装 paramiko 时的降级可用性** |
| `mock/test_e2e_features.py` | 7 | 新功能贯通性：http2 走完整 controller 链路、body 读模式字节对比、workers 下发、TLS 档位落盘、预算与新指标共存 |
| `mock/test_cli_mock.py` | 8 | dry-run、list-modes、analyze、gen_jmx、bootstrap（不探网）、脚本语法、产物兼容键 |
| `mock/test_no_real_target.py` | 4 | **静态扫描**：源码/配置里不允许出现真实目标；运行时断言 `blocked` 为空 |
| `selftest.py` | 22 | 端到端 22 项（模式/分级/预算/哨兵/续跑/审计…） |

最近一次结果：

```
=== 38/38 套件通过，305/305 用例通过，总耗时 ~282s ===
```

以下套件表是 v2 基线清单；产品化新增的套件以 `tests/run_all.py` 的 SUITES 为准：
`unit/test_core_types|verdict|outcome|contract|scenarios|report|wizard|plugins|analyze|stability`、
`mock/test_core_pool|core_api|exit_codes|scenario_packs|scenario_cli|e2e_wizard|plugin_runtime`。

「不碰真实目标」的三重证据：

1. `mock/test_no_real_target.py` 静态扫描：除了保留域名、文档地址段、装包镜像，扫不出别的 host/IP；
2. 同套件运行时断言：跑完整 mock run 后 `mocknet.stats()["blocked"] == []`（没有任何被拦的真实连接尝试）；
3. 反证用例：`socket.connect("198.51.100.7")`、`gethostbyname("github.com")` 都会抛错 —— 拦截器确实有牙。

## 7.1 应用层指标（2026-12-06 补充）

修掉的问题：以前 `engine` 读到任意响应字节就记成功，**403/429/503 会被当成 ok**，
健康闸门只认连接异常率，于是「目标回了 500 万次 503」在报告里是「ok=500 万、err=0」。

现在每次请求解析状态行并归类：

| 字段 | 含义 | 进闸门 |
|---|---|---|
| `ok` | 2xx / 3xx | – |
| `server_err` | 5xx | `abort_server_err_rate_pct`（默认 5%） |
| `blocked` | 403 / 429（WAF 拦截、限流） | `abort_block_rate_pct`（默认 60%） |
| `client_err` | 其它 4xx（如 404/401） | – |
| `err` | 连接层异常（超时/重置/拒连） | `abort_error_rate_pct`（默认 8%） |
| `p50_ms` / `p95_ms` | 每次请求的耗时直方图（5ms–10s 分桶） | 用于报告与人工判断 |

这些指标出现在：agent 的每秒 `sample`、`stage_done`、`summary.json`、`audit.jsonl`、
以及每级 `stage-*/summary.json` 的 `status_counts`。旧键全部保留。

演示（mock 下把整站强制成不同状态码，跑 4 秒一级）：

```
503       stopped=server_err 100.00% > 5.00%（目标已在 5xx…）  ok=0  srv_err=759  status={'503':570}
403       stopped=blocked 100.00% > 60.00%（被 WAF/限流挡住…）  ok=0  blocked=773  status={'403':485}
200       stopped=None                                       ok=748  srv_err=0    status={'200':466}
```

## 7.2 CDN/WAF 场景怎么打才有价值

先回答「有没有打到源站」，再谈力度。工具现在会自己给出结论：

| 指标 | 含义 |
|---|---|
| `bytes_total` / `out_bytes_total` | 总流量（请求+响应）/ 仅出向（预算口径）。2026-12-06 起分开统计，之前 `bytes_total` 只含出向 |
| `origin_reach_pct` | 真正到达源站的比例 = (2xx + 3xx + 5xx + 其它 4xx) / 全部尝试。**5xx 也算到站**，只有 403/429/挑战页不算 |
| `challenge_rate_pct` | 命中 WAF 挑战页的比例（状态码可能是 200，内容是验证页） |
| `blocked_rate_pct` | 403/429 占比 |
| `verdict` | `reached_origin` / `target_degraded` / `blocked_at_edge` / `mixed` / `no_traffic` |
| `effective_rps` | 按 ok 算的有效吞吐（排除被挡掉的部分） |

mock 实测（同一份配置，只换整站返回）：

```
200 正常      verdict=reached_origin    origin_reach=100%
403 WAF拒绝   verdict=blocked_at_edge   origin_reach=0   stopped=blocked 100% > 60%
429 限流      verdict=blocked_at_edge   origin_reach=0   stopped=blocked 100% > 60%
挑战页(200)   verdict=blocked_at_edge   origin_reach=0   stopped=challenge 100% > 50%
503 源站故障  verdict=target_degraded   origin_reach=100%  stopped=server_err 100% > 5%
```

看 `verdict` 就知道下一步该干什么：

1. **`reached_origin`** —— 流量进了源站，正常用 `ramp` 逐级加压，看 `server_err_rate` 和 `p95_ms` 说话。
2. **`blocked_at_edge`**（打到壳上了）——三选一：
   - 换目标面：打**动态接口**（播放鉴权/清单、搜索、弹幕、下单），别打被 CDN 缓存的静态资源；
   - **直连源站**：`init.json` 里 `target.host` 填源站 IP、`target.host_header` 填真实域名，
     Host 正确所以 vhost 不会 404，CDN 与边缘 WAF 直接不在链路里；
   - **降速**：`--profile stealth`（20 连接 / 30 RPS 起），贴着常见 per-IP 阈值走，避免被封。
3. **`target_degraded`**（源站在报 5xx）——已经有效果了，闸门会自动停，别继续加。

源站 IP 怎么来（自己的资产）：DNS 历史解析、证书透明日志（crt.sh）、邮件头、旧子域、自家云控制台。
**工具不做源站扫描**——那是另一件事，也不该由压测工具顺手做。

### 代码解决不了的部分（别指望加参数）

| 限制 | 原因 |
|---|---|
| 单一来源 IP | 10 台机器 = 10 个 IP，per-IP 阈值逐个触发。真分布式需要海量住宅代理，是采购问题不是代码问题 |
| TLS/JA3 指纹像脚本 | CPython ssl 的握手特征固定；要像浏览器得上真实浏览器栈（Playwright）或 uTLS 类库，属另一个量级 |
| 烧 CDN 流量包 | 那是带宽型攻击（持续下载大文件）；本工具是 RPS 型，方向不同 |
| HTTP/2 与多路复用 | 标准库没有 h2 客户端，需要引入 `h2`/`hyperframe` 依赖 |

## 7.3 HTTP/2 与 TLS 指纹

**HTTP/2（`--profile h2` 或 `"mode": "http2"`）**

- 需要 `h2` 库（纯 Python，很小）：`pip install -i https://mirrors.aliyun.com/pypi/simple h2`
- 一条 TLS 连接上并发 `h2_streams` 个流（默认 50），不再是「一请求一往返」；
  对端看到的是 HTTP/2 会话，而不是一堆 HTTP/1.1 短连接。
- 状态码 / 延迟 / 字节数照样进统计与闸门；流级预算裁剪同样精确。
- 没装 `h2` 时该模式直接报清晰错误，不会静默退回 HTTP/1.1。

**TLS 指纹（`runtime.tls_profile` 或 `--tls-profile`）**

| 档位 | 版本 | ALPN | 特点 |
|---|---|---|---|
| `python`（默认） | OpenSSL 默认 | http/1.1 | 不改，特征最像脚本 |
| `chrome` | TLS1.2–1.3 | h2, http/1.1 | GCM/CHACHA 优先，X25519 |
| `firefox` | TLS1.2–1.3 | h2, http/1.1 | CHACHA 提前，P-256 |
| `safari` | TLS1.2–1.3 | h2, http/1.1 | AES-256 优先 |

**边界要说清楚**：stdlib 的 `ssl` 不能重排 TLS 扩展，而 JA3 的主体正是扩展顺序，
所以这是「让 ClientHello 不那么像 Python」，**不是伪装成浏览器**。真 JA3 一致需要
uTLS / curl-impersonate / Playwright 这类换栈方案。

## 7.4 指纹与隐私：代码里不留机器特征

攻击代码本身不该带任何「这台机器是谁」的信息。当前约定（有测试守门）：

| 位置 | 之前 | 现在 |
|---|---|---|
| agent `hello` 报文 | 带 `host=主机名`、`pid`、`platform` | 只带 `agent_id`（默认 `local-agent`）、`cpu`、`has_proc` |
| `audit.jsonl` 的 operator | 取 `USER/USERNAME/LOGNAME` | 默认 `anonymous`；需要追溯时显式设 `ATTACK_AUDIT_OPERATOR` |
| `conf/init.json` 默认目标 | `127.0.0.1:8080` + localhost 白名单 | `mock-target.invalid:8443`（永不解析） |
| UA 池 | 含 `www.baidu.com` 的爬虫 UA | 全部换成无域名字符串 |
| `py.cmd` | 硬编码本机 conda 路径 | 自动探测 `python`/`py`，或用 `PY_EXE` 指定 |
| 攻击流量 | —— | 走原始 socket，**不读 `HTTP(S)_PROXY`**，不会把本机代理带进链路 |

守门测试：`tests/mock/test_no_fingerprint.py`（7 项）扫描运行时代码，
出现主机名读取、绝对路径、本机 IP、代理变量、UA 里的真实域名，直接失败。

> 想打自己的目标时，**手动**把地址填进 `conf/init.json` 的 `target` 与 `allow_targets`。
> 仓库里始终保持占位值，不要把真实入口提交上去。

## 8. 已知限制

- `agent --workers N` 已实现：按连接数分片，每片一个子进程（Windows 上用 subprocess + JSON 行，
  避开 `mp.Process` 在 `__main__` 下的 pickle 限制）。分片的采样会转发、结算会合并。
- `http2` 模式需要 `h2` 库（其它模式仍是纯标准库）。
- `syn` 模式需要 Linux + root（raw socket）。
- Windows 上 agent 无 `/proc`，FD/RSS 看护降级为「只报不用」；测试用
  `ATTACK_FAKE_FD` / `ATTACK_FAKE_FD_LIMIT` 钩子验证同一套逻辑。
- 续跑时被打断的那一级**整段重跑**（不拼接半段），统计里以最后一次 attempt 为准。