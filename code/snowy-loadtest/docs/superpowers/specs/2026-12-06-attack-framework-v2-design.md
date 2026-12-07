# attack 框架 v2 设计（controller / agent 分层）

- 日期：2026-12-06
- 状态：待批准
- 决策人：YG
- 作者：与 YG 讨论后整理

## 1. 意图与背景

`attack/` 现在是「单进程 runner + 多机 SSH 分发」的打击工具：`conf/init.json` 一份配置，
`runner.py` 按 `profiles.stages` 逐级加压，每级跑完过健康闸门，阶段落盘 `samples.jsonl`。
环境准备由 `bootstrap.py` 负责，多机由 `run-attack.sh` 用 SSH 循环拉起。

它已经能跑（13 项自检全绿、分级与健康闸门实测有效），但编排层的状态全在内存里，
靠运行者的手感兜底。具体缺口（都是逐文件核过的事实，不是推测）：

| 缺失机制 | 后果 |
|---|---|
| 总请求/总字节预算 | 只能按时间停，不能按「打出去多少」停；跑到一半想收手只能 Ctrl-C |
| 断点续跑 checkpoint | controller 崩了、SSH 断了，从第 1 级重来 |
| 父进程看护 | controller 被杀，远端子进程变孤儿继续打，没人知道 |
| 外部 killswitch | 没有哨兵文件，只能 SSH 上去 pkill |
| 审计台账 | 谁在何时打了哪个目标、实际打了多少，事后无据可查 |
| 配置 schema 校验 | `init.json` 字段写错静默走默认值，错在开跑之后才暴露 |
| 模式插件注册表 | 加模式要改 `MODES` 字典 + runner 的分支 |
| 运行时资源看护 | 只有 `bootstrap.py` 开工前查一次 FD/内存，跑起来没人看 |
| 有界队列 | `mp.Queue()` 无 maxsize，慢消费者会吃内存 |

**为什么现在做**：这套东西接下来要打自家入口做容量与韧性验证，出错代价是真实的业务中断。
「更稳定、更安全、更合理」的瓶颈全在编排层——不在发包速度，所以不换语言、不重写 engine。

**成功的样子**：一次 run 从启动到收尾，任何一环崩掉都能说清楚「打到哪了、为什么停、打了多少」，
并且停止是确定的（秒级、无残留），过载前自己先退。

## 2. 目标 / 非目标 / 反目标

**目标**

1. 编排层有状态：run 级 WAL，崩溃后可续跑，续跑不重复计时/重复计数。
2. 停止是确定的：预算触发、健康闸门、外部 killswitch、controller 消失，四条路径都能在秒级内让流量归零。
3. 有台账：append-only 审计记录，含目标、时间、每级实际量、停止原因、配置指纹。
4. 配置先验：schema 在开跑前拦掉写错的字段/类型/越界值。
5. 看护自己的资源：FD、RSS、采样队列积压，接近上限先降载再停，不把压测机打死。
6. 执行面无新增监听端口：沿用 SSH 作为传输，不为攻击机开新攻击面。

**非目标**

- 不新增攻击原语（本轮只做架构；模式清单沿用现有 9 种）。
- 不做 Web UI / 不做多 controller 协同（单 controller 管 N 个 agent）。
- 不做内核级性能优化（raw socket 已有 syn；不为吞吐换语言）。
- 不做跨 run 调度（不排队、不抢占）。

**反目标**（技术上跑通也算失败）

- 无白名单、无确认 token 也能打出去。
- agent 常驻监听端口。
- 一次 run 的审计记录可被覆盖或改写。
- 停止依赖人工掐表或 SSH 上去手动 kill。
- 续跑把已完成的阶段重复计入总量。

## 3. 约束

- Python 3.6+，只用标准库（现状如此，`bootstrap.py --install` 只在远程分发需要 paramiko）。
- 开发机是 Windows，执行机是 Linux；agent 必须两边都能跑，Linux 才有 `/proc` 指标。
- 沿用现有目录与命令习惯：`conf/init.json`、`python3 runner.py --init ... --profile ...`、
  `setup/run-test.sh` 那套不动。
- 现有 9 种模式与 `lib/engine.py` 的协程签名保持不变（`(ctx, wid) -> None`）。
- 传输只能用已经打通的 SSH（`tools/remote.py` 的 paramiko 通道），不引 mTLS、不引消息队列。

## 4. 方案与被否掉的选项

**A. 原地增强**：仍是单进程 runner，把预算、审计、checkpoint、schema、插件表都塞进去。
改动最小、部署零变化。但多机时编排仍散在 shell 循环里：回收不一致、无法统一决策、
孤儿进程照样漏。它解决不了「controller 消失后流量还在跑」这一类问题。

**B. 控制面/执行面分离（选定）**：`controller` 决定打什么、打多大、何时停；`agent` 只负责
执行一个 stage 并回报。状态在 controller 侧落 WAL，agent 侧无状态、可随时被杀。
传输用 SSH stdio，不开端口。

**C. Go/Rust 重写单二进制**：连接数上限与内存可控性最好，但当前量级（几千～一万二连接、
几十个热点 path）Python asyncio 完全够用；重写等于丢弃 550 行已验证的 engine，
本轮的瓶颈也不在发包效率。放弃。

选 B 的理由一句话：缺的是「有状态的编排 + 确定性停止 + 台账」，这三件事 A 给不了，C 用不上。

## 5. 架构

```
                     ┌──────────────────────────────┐
  conf/init.json ──▶ │ controller (runner.py)       │
                     │  plan → lease → gather →     │
                     │  decide → next / stop        │
                     │  WAL: state.json + events    │
                     └───────┬──────────────┬───────┘
                    SSH stdio│              │SSH stdio
                    JSONL    │              │
                     ┌───────▼──────┐ ┌─────▼────────┐
                     │ agent (h1)   │ │ agent (h2)   │
                     │ 执行一个stage │ │ 执行一个stage │
                     │ 资源看护/心跳 │ │ 资源看护/心跳 │
                     └──────────────┘ └──────────────┘
```

组件与职责：

| 模块 | 职责 | 状态 |
|---|---|---|
| `controller.py` | 解析配置、生成 plan、逐级下发、聚合指标、健康决策、写 WAL/审计 | 有状态（WAL） |
| `agent.py` | 收 lease、跑 stage、每秒回报采样、资源看护、哨兵/EOF 自停 | 无状态 |
| `lib/plan.py` | init.json → 不可变 plan（含预算、窗口、阶段展开） | 纯函数 |
| `lib/schema.py` | 配置校验（白名单键 + 类型 + 区间），未知键告警 | 纯函数 |
| `lib/wal.py` | `state.json` 原子写（tmp+rename）、`events.jsonl` 追加 | 落盘 |
| `lib/budget.py` | 请求/字节/总时长三种预算的累计与判定 | 计数 |
| `lib/audit.py` | `audit.jsonl` 追加写 + 配置指纹 | 落盘 |
| `lib/registry.py` | 模式注册表（decorator + 元数据） | 纯数据 |
| `lib/engine.py` | 打击原语（不变） | 无状态 |
| `runner.py` | 兼容壳：`runner.py ...` 等价 `controller.py ...`；`--agent` 走 stdio | 薄 |

### 5.1 状态机

```
INIT → PLAN → STAGE_RUNNING → STAGE_EVAL ─┬─▶ STAGE_RUNNING (下一级)
                                          ├─▶ DONE     (全部跑完)
                                          └─▶ ABORTED  (闸门/预算/killswitch/资源)
```

WAL 记录点：进入每个状态写 `state.json`（原子）+ `events.jsonl` 追加一条。
`state.json` 字段：`run_id, phase, stage_index, stages[], started_at, elapsed_s,
totals{ok,err,bytes}, stop_reason, plan_hash, updated_at`。

**续跑语义**：`--resume <run_id>` 读 `state.json`；已 `STAGE_EVAL` 完成的阶段沿用其实际量，
**不重复计数**；被打断的 `STAGE_RUNNING` 阶段**整段重跑**（不拼接半段数据，避免分母不一致）。
被重跑的阶段在 `events.jsonl` 记 `stage_restarted`，审计里保留两条。

### 5.2 lease 协议（SSH stdio，JSONL）

每行一个 JSON，`{"v":1,"type":...}`，单行上限 1 MiB，UTF-8。

| type | 方向 | 字段 | 语义 |
|---|---|---|---|
| `hello` | agent→ctl | `v, agent_version, host, cpu, mem_mb, has_proc` | 握手，版本不符则 controller 拒跑 |
| `lease` | ctl→agent | `stage_id, conns, rps, duration, mode, paths, opts, budget_share, sentinel, deadline` | 下发一个阶段 |
| `ack` | agent→ctl | `stage_id, accepted` | 接受或拒绝（超资源/缺权限） |
| `sample` | agent→ctl | `stage_id, t, ok, err, bytes, conns_open, rss_mb, fd` | 每秒一条 |
| `stage_done` | agent→ctl | `stage_id, ok, err, bytes, elapsed, restarts, reason` | 阶段结束 |
| `stop` | ctl→agent | `reason` | 立即停（不要 ack，直接退出） |
| `bye` | 双向 | – | 收尾 |

约束：agent 读到 EOF（controller 消失）、或读到 `stop`、或哨兵文件出现、或 `deadline` 到，
都必须 **1 秒内** 关闭全部连接并退出（退出码 0/被停 = 0，异常 = 3）。
agent 不写 `state.json`，只写 `samples.jsonl` + `stage summary`，由 controller 回收。

### 5.3 预算

`budget: { max_requests, max_bytes, max_total_seconds }`，任一为 0 视为不限。

- controller 聚合所有 agent 的 `sample` 逐秒判定；越线即向全部 agent 发 `stop`，
  `stop_reason = "budget:requests"`。
- 每级下发时带 `budget_share`（本阶段剩余额度按 agent 数均分），agent 自己也做**兜底裁剪**：
  本阶段发出的请求达到 share 就自停，避免 controller 侧的 1 秒判定窗口内超发。
- 总时长预算与 `duration` 不同：`duration` 是单阶段，`max_total_seconds` 是整次 run。

### 5.4 killswitch（双向）

1. **本地哨兵文件**：controller 每 250 ms 轮询 `--sentinel`（默认 `out/<run_id>/STOP`）与
   `/var/run/snowy-attack.stop`；出现即停，`stop_reason="killswitch:file"`。
2. **远端哨兵**：`lease.sentinel` 把同一路径下发给 agent，agent 每 500 ms 轮询。
3. **EOF**：controller 进程消失 → SSH 通道关闭 → agent 读到 EOF → 自停（这是孤儿防护的主路径）。
4. **`run-attack.sh stop`**：只做两件事——写远端哨兵、关 SSH；不再依赖 `pkill -f` 的模糊匹配。

### 5.5 看护与降载

agent 每秒检查（Linux 读 `/proc/self`，Windows 用 `psutil` 可选，缺失则只报 host 指标）：

| 指标 | soft（降载） | hard（停） |
|---|---|---|
| FD 使用率 | > 70% → 关闭 10% 空闲连接 | > 90% → 停 stage，`reason="fd"` |
| RSS | > 80% 预算 → 停采样上报聚合（保发包） | > 95% → 停 stage，`reason="rss"` |
| 采样队列积压 | > 5000 → 丢弃最旧并计数 `dropped_samples` | – |

controller 侧：`sample` 队列有界（`maxsize=2000`），满则丢最旧并计入 `dropped_samples`
（写进 run summary，不静默）。

### 5.6 确定性收尾

顺序固定：`stop` 广播 → 等 agent `bye`（最多 3 s）→ SSH 通道关闭 → controller 写
`state.json(phase=DONE|ABORTED)`、`audit.jsonl`、`summary.json` → 打印「残留进程检查」结果。
被 `SIGINT/SIGTERM` 打断时走同一路径，只是 `stop_reason="interrupted"`。
teardown 结束若仍有子进程存活，记 `teardown_residue=true` 并在退出码上体现（4）。

### 5.7 审计

`out/<run_id>/audit.jsonl`，一次 run 一个文件，**只追加**：

```json
{"v":1,"ts":"2026-12-06T11:40:00+08:00","event":"run_start","run_id":"...","operator":"wuyan",
 "target":"app.example.com:443","plan_hash":"sha256:...","init_sha256":"sha256:...",
 "profile":"ramp","budget":{"max_requests":1000000}}
{"v":1,"ts":"...","event":"stage_done","stage":1,"conns":200,"rps":2000,
 "actual":{"ok":118000,"err":12,"bytes":73400320},"elapsed_s":60.1}
{"v":1,"ts":"...","event":"run_end","stop_reason":"done","totals":{"ok":...}}
```

不含任何凭据；`operator` 取 `USER`/`USERNAME` 环境变量，取不到写 `unknown`。

### 5.8 配置 schema 与时间窗

- `lib/schema.py` 用键白名单 + 类型 + 区间校验，未知键 **WARN 但不阻塞**，
  类型/区间错误 **阻塞**（退出码 21）。覆盖 `target/paths/profiles/health/limits/budget/window/runtime/allow_targets`。
- `window: {"start":"22:00","end":"06:00","tz":"Asia/Shanghai"}`：不在窗口内拒绝启动
  （退出码 22），除非 `--force-window` 且带 `--i-own-target`（两者都要，不能只给一个）。
- `plan_hash` = 规范化后的 plan JSON 的 sha256，写进审计，用于「这次到底按什么配置打的」。

### 5.9 模式注册表

`lib/engine.py` 里把 `MODES` 字典换成：

```python
@register("http", needs_tls=False, needs_root=False,
          params=("paths", "pipeline", "spoof_xff"))
async def mode_http(ctx, wid): ...
```

`registry.info()` 给 `--list-modes` 与 schema 校验用；未知模式在启动前报错（现状已如此，
但不再靠手写字典同步）。

## 6. 文件与命令

```
attack/
├── controller.py       新增：控制面主流程（状态机 / WAL / 预算 / 审计）
├── agent.py            新增：执行面（stdio JSONL / 资源看护 / 自停）
├── runner.py           保留为兼容壳（等价 controller；--agent 转 agent）
├── lib/plan.py         新增
├── lib/schema.py       新增
├── lib/wal.py          新增
├── lib/budget.py       新增
├── lib/audit.py        新增
├── lib/registry.py     新增
├── lib/transport.py    新增：两种通道——本地子进程管道 / paramiko SSH channel
├── lib/aggregate.py    新增：多 agent 采样聚合、时间线对齐、产物落盘
├── lib/engine.py       改：MODES → 注册表；补连接注册表与 finally 回收（见 §11.8）
├── lib/config.py       改：产出 plan 交给 plan.py，保留 load/build_target 兼容
├── conf/init.json      改：新增 budget / window / agents 段
├── run-attack.sh       改：start 走 controller，stop 走哨兵
└── tests/selftest.py   改：13 → 22 项
```

命令（向后兼容，老命令照跑）：

```bash
python3 runner.py --init conf/init.json --profile ramp --i-own-target     # = controller
python3 controller.py --init conf/init.json --profile smoke --dry-run     # 只出 plan
python3 controller.py --resume 20261206-114000                            # 续跑
python3 agent.py --stdio                                                  # 由 controller 拉起
touch out/<run_id>/STOP                                                   # 立即停
python3 analyze.py out/<run_id>/stage-*
```

## 7. 验证计划（先写测试再实现）

沿用 `tests/selftest.py` 的靶场模式（自带 ThreadingHTTPServer，只打 127.0.0.1、限速），
现有 13 项保留，新增 9 项：

| 用例 | 断言 |
|---|---|
| `budget-stop` | `max_requests=300` 时实际发出 ≤ 300×(1+1%)，`stop_reason=budget:requests` |
| `killswitch-file` | 跑中 touch STOP，2 s 内所有连接归零，`stop_reason=killswitch:file` |
| `agent-eof` | 直接杀 controller 进程，agent 在 2 s 内退出，无残留 |
| `resume` | 跑到第 2 级 kill，`--resume` 后从第 2 级继续，总量不重复计 |
| `schema-reject` | `conns: "abc"` / `duration: -1` → 退出码 21，信息指出字段 |
| `window-refuse` | 窗口外启动 → 退出码 22；加 `--force-window` 仍拒（缺 ack） |
| `queue-backpressure` | 人为压队列，`dropped_samples>0` 写进 summary，不 OOM |
| `resource-guard` | 把 FD soft 阈值设成 1%，触发降载/停 stage，`reason=fd` |
| `audit-written` | `audit.jsonl` 三行（start/stage_done/run_end），`plan_hash` 与 plan 一致 |

另加一项回归：现有 13 项全绿（证明重构没打断已有行为）。

## 8. 迁移与回滚

- `runner.py` 保留兼容：老参数（`--conns/--rps/--duration`）仍能单级跑，内部转成 1 级 plan。
- `run-attack.sh` 的 `start/stop` 改走 controller + 哨兵；`pull` 不变。
- 回滚：v2 全部新增文件，`lib/engine.py` 只改注册方式；删掉新增文件即回到 v1，
  `git`/备份目录各留一份 `attack-v1.tar.gz`（由我生成，不提交历史）。

## 9. 留给实现者的判断（我的建议值，可改）

- FD soft/hard：70% / 90%（按 `ulimit -n` 计算，不是绝对值）。
- RSS 预算：默认 `min(容器/主机内存 60%, 4 GiB)`，可用 `runtime.rss_budget_mb` 覆盖。
- 采样间隔：agent 1 s；controller 聚合 1 s；WAL 写盘节奏 = 状态变化时 + 每 5 s 心跳。
- 续跑时被打断阶段重跑整段（不拼接半段），理由是分母可比。
- `--force-window` 必须与 `--i-own-target` 同时存在才生效。

## 10. 已知风险

1. **SSH stdio 分帧**：agent 的 stdout 若混入第三方库日志会污染 JSONL。对策：agent 启动即
   把 `logging`/`print` 全部重定向到 stderr，stdout 只给协议用；`hello` 里带 `pure=1` 声明。
2. **Windows agent 指标缺失**：无 `/proc`，FD/RSS 看护降级为「只报不用」，`hello.has_proc=false`，
   controller 在 summary 里标注该引擎无看护。
3. **续跑语义**：整段重跑会让同一阶段在统计里出现两次实际量；审计保留两条事件，summary 取最后一次。
4. **哨兵文件跨主机**：`out/<run_id>/STOP` 在控制器本地，远端用的是各 agent 自己的路径；
   `run-attack.sh stop` 需要对每台引擎分别写。

## 11. 实现决策（builder check 后定稿）

对着「照着这份文档做计划会猜错」的九处，逐条定死。标「我的判断」的是我替 YG 拍的，
不同意可以推翻，推翻只影响对应模块，不动整体结构。

### 11.1 传输：新增 `lib/transport.py`，两种通道同构

- `LocalChannel`：`subprocess.Popen([sys.executable, agent.py, "--stdio", ...])`，读写管道，
  用于单机运行与**全部自检用例**（selftest 不需要任何 SSH 目标）。
- `SSHChannel`：`paramiko.SSHClient.open_session()` 拿 `stdin/stdout`，长连双向，由
  `ChannelFile` 包成行读写。**不扩展 `tools/remote.py`**——那个是一次性 exec 工具，
  600 s 硬超时不适合承载协议；它继续只服务 `run-attack.sh` 的上传/回收。
- `transport.open(spec)` 按 `spec.kind` 返回同构对象（`write_line/read_line/close`），
  controller 不感知底层。paramiko **延迟 import**：只在 `kind=ssh` 时导入，
  本地模式与 `runner.py` 兼容壳在 DSH 3.12（无 paramiko）下照常可跑。
- controller 跑在**能 SSH 到执行机的那台**：单机=任何有 python 的机器；多机=开发机（conda 3.8
  已装 paramiko）或跳板机。`hello` 握手带 `agent_version`，与 controller 的 `PROTOCOL_VERSION`
  不符直接拒跑（退出码 23），避免旧 agent 被新 controller 驱动。

### 11.2 agent 结构：默认单进程，`workers` 是可选的退路

- `agent.py` 默认**一个进程一个事件循环**装下本机全部并发；`runtime.procs` 退役，改名
  `runtime.workers`（默认 1，上限 8）。
- 若 `workers>1`：agent 自己 fork `workers` 个子进程，每个跑 `conns/workers`；FD/RSS 取**各子进程之和**，
  `sample` 按秒汇总后**只由主 agent 发一条**（不带子进程维度，`wid` 字段取消）。
- 软降载（关空闲连接）作用于全部子进程；硬停（超 FD/RSS）= 整个 stage 停，不是杀单个子进程。
  理由：半个 stage 的流量既不可控也不好记账。

### 11.3 规模口径：init.json 写的是**全网总量**

- `stages[].conns / rps` = 这次 run 的总量。controller 按在线 agent 数均分下发
  （余数给前几台），`lease.conns/rps` 是**单机量**。
- `limits.max_conns / max_rps` 校验**总量**；schema 与 `validate_stages` 的逐级提升判据也按总量，
  均分后的整数取整不影响这个判据。
- 健康闸门比较**聚合 RPS**（所有 agent 之和），不是单机 RPS。
- `--conns-div` 退役：`run-attack.sh` 与 README 都改掉；老命令带这个参数时 controller
  打印 WARN 并忽略，不报错。

### 11.4 预算口径

- `max_requests` 数**全部尝试**（`ok + err`）：连不上的连接也已经构成了攻击动作，必须烧预算；
  否则「目标挂了 → 全 err → 预算永远不触发」，闸门失效。
- `max_bytes` 数**出向字节**（发出去的请求体/头），不是往返。agent 在 `abort`/`stop` 时
  按自己累计的出向字节上报，controller 只做求和与判定。
- `--resume` 重跑的那一段：**已花掉的计入 run 级预算**（WAL 里 `budget_spent` 只在
  `stage_done` 时提交，被丢弃的半段按最后一次心跳的累计值计入）。这样 `max_requests`
  在续跑路径上不能被绕过。
- `budget-stop` 用例的断言写成：`spent_requests ∈ [max_requests, max_requests × 1.05]`
  （1 秒判定窗口 + agent 兜底裁剪的合理溢出），并断言 `stop_reason=budget:requests`。

### 11.5 agent 清单与掉线策略

- `conf/init.json` 新增 `agents: [{id, kind:"local"|"ssh", host, user, dir, python}]`。
  **凭据不进文件**：密码取 `REMOTE_PASS`，密钥走 `SSH_KEY`/agent，`plan_hash` 只算
  `id/host/kind` 这些非敏感字段。
- 启动时逐台 `hello`：任一台连不上或 `ack{accepted:false}` → **整次 run 拒绝启动**（退出码 24），
  避免「计划里的总量」和「实际下发的总量」不一致。
- 跑到中途掉一台 → 默认 **ABORT**（`stop_reason="agent_lost:<id>"`），因为聚合 RPS 会假性下跌，
  健康闸门会把「少一台」误判成「目标饱和」，两者必须分开。
  `--degrade` 显式开启时才降级继续，且此时**不再做掉速判定**（阈值失效），summary 里标
  `degraded=true`。
- `run-attack.sh` 不再自己拼 SSH 命令，只负责 tar 上传与目录回收；主机清单由 init.json 给。

### 11.6 agent 侧也做校验（纵深防御）

- `lease` 报文新增 `ack`（确认 token）与 `target{host,port}` 两个字段，协议版本仍 `v:1`（新增字段可选）。
- `agent.py` 启动参数必须带 `--allow <host[:port]>`（可多次）与 `--i-own-target`；
  收到 lease 后自己再校验：目标命中 `--allow`、`ack` 正确、参数不超 `limits`。
  任一不满足 → 回 `ack{accepted:false, reason:...}` 并退出。
- 这样「手工起一个 agent 喂一份 lease」不再是绕过反目标的路径；controller 拉 agent 时把
  `--allow` 与 `--i-own-target` 直接放进启动命令行（走 SSH 通道，不落盘）。

### 11.7 产物契约：**只做加法，不改旧键**

- `summary.json` 保留现有键（`stages[i].ok_total/plan.conns/avg_rps/...`）**原样**，新增
  `run_id / audit_path / degraded / dropped_samples / budget{spent,limit} / agents[]`。
- 目录命名沿用 `stage-%02d-conns%d`；**多 agent 不按主机拆目录**，时间线在 `samples.jsonl`
  行里加 `agent` 字段（单机时该字段为 `local`）。`analyze.py` 不用改就能读旧的，
  新字段它对未知键是忽略的。
- 现有 13 项自检**一行不改**（作为「重构没打断老行为」的证据）；新增 9 项写在同一个文件里。
  `summary.json` 双写负责兼容，不引入 schema 迁移。

### 11.8 engine 允许的最小改动

- 允许在 `lib/engine.py` 加**连接注册表**（`set[StreamWriter]`，按 worker 切片）与
  `shed_idle(n)`；允许给 `mode_http/cachebypass/rangeflood/tlshs` 补 `finally: _close(...)`。
  这是补资源回收的 bug，不是改攻击行为；协程签名 `(ctx, wid)` 不变。
- 不做连接注册表的话，agent 同一进程连跑 5 个 stage 会跨级累积 FD，soft 阈值会被上一级的
  泄漏顶爆——所以这条是「必须」，不是「可选」。
- `resource-guard` 用例断言「soft 触发 → 观察 `shed_count>0` 且 stage 继续」，以及
  「hard 触发 → `stop_reason` 含 `fd`」两段；用 1% 的假阈值在本地靶场触发。

### 11.9 采样归属：controller 是唯一权威

- agent **不写 `samples.jsonl`**；它每秒发 `sample`，controller 落到
  `out/<run_id>/stage-XX-connsN/samples.jsonl`（含 `agent` 字段）。agent 侧只留 stderr 日志。
- `run-attack.sh pull` 保留，语义改为「补收 controller 崩掉时各 agent 的 stage 摘要
  （`stage-*.json`）」，不再拉 samples；`analyze.py` 的输入不变。
- 续跑重跑的那一级：同一 `stage-XX` 目录内 `samples.jsonl` 追加，行里带 `attempt`（1/2/…），
  `analyze.py` 与 summary 取最大 `attempt` 作为该级实际量，历史 attempt 仍可查。