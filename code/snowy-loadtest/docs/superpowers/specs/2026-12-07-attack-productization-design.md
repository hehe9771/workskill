# attack 产品化设计（核心 / 场景 / 接口三层分离）

- 日期：2026-12-07
- 状态：待批准
- 决策人：YG
- 前序文档：[2026-12-06-attack-framework-v2-design.md](2026-12-06-attack-framework-v2-design.md)（v2 编排层设计）、[ATTACK_PROJECT.md](../../../attack/ATTACK_PROJECT.md)（现状说明书）

## 1. 意图与背景

attack v2（2026-12-06 定稿）已经是一套稳定的专家工具：21 个代码文件、约 5000 行、210 个用例、controller/agent 分离、WAL 续跑、四路秒级停止、append-only 审计。但它现在的使用者画像是安全工程师：改 `conf/init.json`、记 CLI 参数、读 JSONL 与 verdict 字段。

产品化的目标用户变了：**站点所有者（非技术人员）**，他要的是「对自家网站做一次攻击模拟体检」——输入网址、选个体检项目、拿到一份看得懂的报告。用户已明确：不做交付与部署形态（不托管、不 SaaS、不做线上归属验证），全部工作量投在工具本身：交互、稳定、可扩展。

为什么现在做：能力已经够用，瓶颈从「能打」变成「谁能用、怎么持续加场景」。继续往 controller.py 里堆功能的边际收益在下降，先把三层边界划出来。

成功的样子：

- 一个不懂安全的人，双击启动 → 回答 3~4 个问题 → 自动跑完 → 浏览器打开一份报告，全程不碰配置文件和 JSONL。
- 工程师新增一个体检场景 = 在 `scenarios/` 加一个 JSON 文件；新增一个攻击模式/判定器/报告段落 = 在 `plugins/` 放一个文件。核心代码零改动。
- 现有 210 个用例保持全绿，controller 的旧命令、退出码、summary.json 旧键不变。

## 2. 用户已定的决策

（从讨论中原样落下，供实现者对照，不再重新讨论）

1. 不做交付形态：不托管、不打包分发、不做归属验证服务，工具以本地方式运行。
2. 交互优化打头：向导式启动 + 可读报告是第一阶段。
3. 功能稳定与增强并重：稳定指现有行为不回归、错误不静默；增强通过场景包扩充。
4. 可持续扩张：架构必须支持「加功能不碰核心」。
5. 采用方案 B「核心 / 场景 / 接口三层分离」（见 §5）。

## 3. 目标 / 非目标 / 反目标

### 目标

1. **核心 API**：`lib/core` 提供 `execute_run(config, options, reporter) -> RunResult`；`controller.py` 退化为参数解析与退出码映射的薄适配层（目标 ≤200 行）。
2. **交互**：新增 `start.py` 向导（Windows 提供 `start-attack.cmd` 双击入口）：网址 → 归属确认 → 场景菜单 → 力度 → 汇总确认 → 实时进度 → 自动出报告并打开。
3. **报告**：`report.html` 自包含（内联 CSS/SVG，零外链），面向非技术读者：一句话结论、关键指标卡、分级曲线、证据（状态码分布）、建议、附录（plan_hash / 审计路径）。
4. **场景层**：`scenarios/*.json` 声明式场景包；首批 4 个：`cc-flood`（CC 洪泛防护）、`slow-attack`（慢速攻击）、`waf-probe`（WAF/挑战页探测）、`cache-bypass`（缓存绕过回源）。
5. **扩展点**：`plugins/modes`（攻击模式）、`plugins/judges`（判定器）、`plugins/reports`（报告段落）、`scenarios/`（场景数据）；每个扩展点有契约文档与守门测试。
6. **稳定**：现有 20 个套件 + selftest.py 22 项全绿；清理已发现的静默异常点；核心 API 与 summary.json 加契约测试；Windows 控制台编码与路径验证。

### 非目标

- 不做 Web 控制台、HTTP API 服务、SaaS、多租户、容器化交付（用户明确不做部署）。
- 不做线上归属验证（DNS TXT / 文件校验 / 云账号）——没有托管面就没有验证面；本地工具的边界是「显式确认 + 审计留痕」。
- 不新增攻击原语（本轮不写新的攻击行为；插件机制让未来可加）。
- 不改 agent 协议（保持 v1）与 `lib/engine.py` 的攻击行为。
- 不做跨 run 调度/队列；一次向导只跑一个场景。「综合体检」（多场景连跑）作为后续场景包，不在本期。

### 反目标（技术上跑通也算失败）

- 向导能在没有归属确认的情况下发包。
- 场景包/插件不经校验就进入执行路径；坏插件静默消失。
- 新增场景或报告段落必须改核心文件。
- 重构后 controller 旧命令、退出码、summary.json 旧键有任何变化。
- 错误被静默吞掉（违反项目规则：所有错误必须记录）。

## 4. 约束

- Python 3.7+，纯标准库；配置一律 JSON（不引入 YAML 依赖）。
- Windows 是开发机、Linux 是执行机；向导与报告必须在 Windows 上可用。
- 安全护栏原样保留：`allow_targets`、`--i-own-target`、agent 侧 `--allow` 纵深校验、append-only 审计。向导只是护栏的友好包装，不新增绕过路径。
- 兼容面：`controller.py` 全部旧参数与退出码（0/4/20/21/22/24/25）、`summary.json` 旧键、`runner.py`、`run-attack.sh`、agent v1 协议。
- 新代码单文件 ≤500 行；现有超限文件（engine.py 等）本轮不重写，controller.py 因拆分自然下降。
- 文档按项目规则放 `docs/`；`attack/README.md` 与 `ATTACK_PROJECT.md` 在实现完成后同步更新。

## 5. 方案与被否掉的选项

**A. 原地增强**：向导、场景预设、HTML 报告直接加在 controller.py 上。改动最小，但交互/报告/场景全部耦合在 CLI 里，新场景要改 `build_stages`，新报告段要改 `_out`，与「可持续扩张」冲突。

**B. 核心 / 场景 / 接口三层分离（选定）**：核心 API 固定「跑一次」的契约；场景包是数据；向导、CLI、报告是三个平级调用方；插件点统一注册。加功能只加文件。

**C. DSL 平台化**：完整场景 DSL + 报告模板插件 + 外部 API。对 5000 行工具过度设计，非技术用户也不写 DSL。

选 B 的理由：用户要的「交互 + 稳定 + 可持续扩张」正好分别落在接口层、核心层、扩展点上；A 给不了扩展性，C 用不上。

## 6. 架构总览

```
                      scenarios/*.json（数据）
                            │
  start.py（向导）──┐        ▼
  controller.py ────┼──▶ lib/core.execute_run(cfg, options, reporter) ──▶ report.html
  （薄适配层）      │         │              │                          summary.json
                    │         ▼              │                          audit.jsonl / WAL
                    │   agent 池（本地/SSH，协议 v1 不变）
                    │
  plugins/{modes,judges,reports}/*.py（启动时扫描注册）
```

三层职责：

| 层 | 模块 | 职责 |
|---|---|---|
| 核心层 | `lib/core/`（新） | 全流程编排：校验 → 计划 → 安全闸门 → 拉 agent → 分级循环 → 健康判定 → WAL/审计/汇总。行为即现在的 `controller.main` |
| 场景层 | `lib/scenarios.py`、`scenarios/*.json`、`lib/verdict.py` | 场景包加载/校验/合并；判定器注册（standard/slow，可插件扩展） |
| 接口层 | `start.py`、`lib/wizard.py`、`lib/report.py`、`controller.py` | 向导、HTML 报告、专家 CLI；三者都只调核心 API |

## 7. 核心层设计

### 7.1 公开 API

```python
# lib/core/__init__.py
class RunResult(NamedTuple):
    run_id: str
    run_dir: str
    summary: dict        # 与 summary.json 同构
    exit_code: int       # 0/4/20/21/22/24/25，语义与现在一致
    stop_reason: str | None

def preview_plan(config: dict, options: dict) -> dict      # 只出计划，不发包（原 --dry-run）
def execute_run(config: dict, options: dict,
                reporter: Reporter | None = None) -> RunResult
```

`options` 与现在 CLI 的 overrides 同构（profile/scenario/intensity/target/mode/conns/rps/duration/paths/out/resume/allow/ack/force_window/workers/...）。`config` 是已加载的 init.json dict。scenario/intensity 的解析在场景层完成后再进入核心（见 §8.4），核心只认最终 plan。

场景身份进入产物：**有场景时** plan 新增 `scenario: {name, intensity, judge}` 并参与 `plan_hash`；`summary.json` 与 audit 的 `run_start` 追加同名块（只加不改）。无场景的 run 不写该键，plan 与 hash 和现在完全一致——历史指纹与新指纹不混淆。

### 7.2 事件接口（进度显示的唯一通道）

```python
class Reporter:
    def event(self, kind: str, payload: dict) -> None: ...
```

kind：`run_started / plan_ready / stage_started / sample / stage_finished / health_stop / warning / run_finished`。

- `ConsoleReporter` 复刻现在 controller 的终端输出（`test_cli_mock.py` 依赖的输出行要保持）；
- 向导 reporter 用同样的 payload 输出中文进度；
- 未来接任何 UI 都只实现这一个接口。

### 7.3 错误模型与退出码

核心抛类型化异常，controller 统一映射：

- `Refused(fields, code)`：schema 21 / 窗口 22 / 目标未授权 20；
- `AgentStartError` → 24；`ResumeError` → 25；
- `KeyboardInterrupt` 在核心内转成 `stop_reason=interrupted`，正常收尾；
- 收尾残留 → `RunResult.exit_code=4`。

### 7.4 文件拆分（≤500 行/文件）

```
lib/core/__init__.py     # API 门面 + RunResult + Reporter
lib/core/run.py          # 主流程：状态机/分级循环/收尾/产物
lib/core/stage.py        # run_stage（从 controller 迁入）
lib/core/pool.py         # agent 拉起/握手/通道/停止广播
lib/core/outcome.py      # 健康判定、verdict 汇总、totals 合并
```

行为等价性由「重构前后同一 mock 配置的 summary 对齐测试」保证（§11.1）。

## 8. 场景层设计

### 8.1 场景包格式（v1）

```json
{
  "v": 1,
  "name": "cc-flood",
  "title": "CC 洪泛防护验证",
  "summary": "用 HTTP 请求洪泛，验证 WAF/限流能否挡住对业务接口的刷量",
  "risk_note": "会产生持续请求，建议在业务低峰期执行",
  "judge": "standard",
  "mode": "http",
  "paths": {"default": ["/", "/index.html"]},
  "intensities": {
    "quick":    {"budget": {"max_requests": 20000, "max_total_seconds": 180},
                  "stages": [{"conns": 50, "rps": 200, "duration": 30}]},
    "standard": {"budget": {"max_requests": 200000, "max_total_seconds": 1200},
                  "stages": [{"conns": 200, "rps": 2000, "duration": 60},
                              {"conns": 500, "rps": 5000, "duration": 60}]}
  },
  "health": {"abort_block_rate_pct": 60},
  "report": {
    "conclusions": {"blocked_at_edge": "……", "reached_origin": "……"},
    "advice": {"blocked_at_edge": "……"}
  }
}
```

合并优先级（低 → 高）：`内置默认 < conf/init.json < 场景包 < 向导回答/CLI 显式参数`。

**安全边界**：场景包是随工具分发的受信数据，可以填写 `health` 与 `budget`（按场景需要放宽/收紧，例如 waf-probe 要把挑战页中止阈值调到 100 才能继续观测挑战页比例）；但 **`allow_targets / limits / agents / target` 场景包一律不可声明**——白名单与参数硬顶只来自配置与命令，永远不由数据层改写，核心始终强制执行；`health / budget` 取值仍受 schema 区间校验。目标保护的最终约束是 `budget` + `limits`，不是健康闸门。

**路径来源**：场景运行使用场景包的 `paths.default`；显式 `--paths` 或向导输入的 URL 路径优先；`conf/init.json` 的 paths 只在非场景运行（旧 CLI）里使用，这样 `--scenario` 不会悄悄继承示例路径。

场景包只允许声明这些键：`v / name / title / summary / risk_note / judge / mode / paths / intensities / health / budget / report`。其余一律拒绝（报字段路径，退出码 21）。

### 8.2 内置场景（首批 4 个）

| name | 打什么 | judge | 核心结论映射 |
|---|---|---|---|
| `cc-flood` | http 请求洪泛 | standard | 被挡 = 防住了；打到源站 = 防护缺口 |
| `slow-attack` | slowloris 占连接 | slow | 连接被持有 / 目标报错 |
| `waf-probe` | 挑战页识别 | waf | 挑战页比例、origin_reach → WAF 是否在工作 |
| `cache-bypass` | cachebypass 打回源 | cache | 源站可达性（缓存能否被打穿） |

### 8.3 判定器

`lib/verdict.py`：`JUDGES` 注册表 + `@judge(name)`。内置四个：`standard`（现 `controller._verdict` 逻辑）、`slow`（按 peak_conns / 错误率 / 目标 5xx）、`waf`（按 challenge/blocked/origin_reach 判 WAF 是否在工作）、`cache`（按 origin_reach 判缓存能否被打穿）。场景包用 `judge` 字段引用；未知名在启动前拒绝。插件可注册新判定器。

报告文案是「verdict → 文案」查表，文案内允许 `{metric}` 占位符（固定白名单：`blocked_rate_pct / challenge_rate_pct / origin_reach_pct / server_err_rate_pct / peak_conns / p95_ms / ok_total` 等），由渲染器填充；未知占位符原样保留并在 stderr 记 WARN。判定逻辑在代码（judge），措辞在数据（场景包），不引入表达式语言。

### 8.4 CLI 与场景

`--scenario` 组合矩阵（避免负载级别的歧义）：

| 组合 | 行为 |
|---|---|
| 无 `--scenario` | 与现在完全一致（profile / conns 逻辑不变） |
| `--scenario X`（无 `--intensity`） | 默认 `quick`（最保守的力度） |
| `--intensity` 无 `--scenario` | 拒绝，退出码 21（有场景才有力度概念） |
| `--scenario` + `--profile` | 拒绝，退出码 21（两套分级语义冲突，二选一） |
| `--scenario` + `--conns/--rps/--duration` | 沿用现有「给 conns 即单级」语义：压成单级并覆盖场景 stages；mode/paths/health 仍来自场景，除非显式覆盖 |
| `--scenario` + `--target/--paths/--mode` | 显式值覆盖场景默认值 |

场景提供 mode/paths/health/budget/stages；向导永远显式携带 intensity（用户选择），不走默认值。

## 9. 接口层设计

### 9.1 向导（start.py）

纯文本问答，`input_fn / print_fn` 可注入以便测试：

1. **网址**：接受 `https://...` 或裸域名，无 scheme 默认 `https`；解析失败重问。URL 带非根路径（如 `https://site/api/order`）时，该路径作为路径池第一条；向导不单独问路径（非技术用户给不出有意义的接口清单），其余路径取场景包 `paths.default`。
2. **归属确认**：打印授权声明，要求**原样重输域名**或输入「我确认已获授权」；确认写入审计（`consent` 字段）。向导只为本次 run 在内存中把该 host 加入 allow 列表（复用现有 `--allow` 机制 + ack token），**不写回 `conf/init.json`**。
3. **场景菜单**：标题 + 一句话说明，来源 `scenarios/`（含 risk_note）。
4. **力度**：`quick / standard`；更高力度结构预留，需二次确认（重输域名）。
5. **汇总确认** → `execute_run`（向导 reporter 显示进度）→ `lib/report.py` 生成 `report.html` → `webbrowser.open`。
6. **Ctrl-C**：核心收尾后仍生成「中断报告」，并提示已停止。

Windows 双击入口：`start-attack.cmd`（设置 `PYTHONIOENCODING=utf-8` 后调 `py.cmd start.py`）。

### 9.2 HTML 报告（lib/report.py）

- 输入：run_dir（summary.json + stage-*/summary.json + samples.jsonl）+ 场景包（标题/文案）。
- 输出：`<run_dir>/report.html`，自包含、UTF-8、所有动态文本 `html.escape`、无任何外链。
- 段落注册表：`conclusion / metrics / curve / evidence / advice / appendix`，场景声明段落顺序；插件可注册新段落。
- 结论文案按 verdict 查表，支持 `{metric}` 占位符（白名单见 §8.3）。没有场景的 run 也能生成报告：使用内置通用文案，`--html-report` 单独使用时不报错、不要求 `--scenario`。
- 曲线：inline SVG，按 samples.jsonl 每秒点绘制 RPS 与 blocked%；缺秒不补 0。
- 中断/短阶段等部分数据下也必须能生成，缺失内容显示「本次未采集到」。

### 9.3 controller 薄适配

- 保留全部参数与终端输出；`main()` 只剩：解析参数 → 构造 options → `execute_run` → 退出码。
- 新参数：`--scenario`、`--intensity`、`--html-report`（默认关；向导默认开）。

## 10. 扩展点（可持续扩张）

| 扩展点 | 位置 | 契约 | 失败行为 |
|---|---|---|---|
| 场景包 | `scenarios/*.json` | §8.1 schema | 校验失败：启动前拒绝（21） |
| 攻击模式 | `plugins/modes/*.py` | `async def run(ctx, wid)` + `registry.register(...)` | 导入失败/重名：stderr ERROR + 跳过该文件，继续运行 |
| 判定器 | `plugins/judges/*.py` | `@judge("name")` | 同上 |
| 报告段落 | `plugins/reports/*.py` | `@section("name") -> str` | 渲染该段时捕获并记录，位置显示「本节生成失败」 |

- 加载器 `lib/plugins.py`：只在启动时扫描固定目录（不扫任意用户路径），导入顺序稳定（排序），错误写 stderr 带文件路径与异常栈。
- **加载时机与分发**：`plugins/` 位于 `attack/` 目录内，`run-attack.sh push` 是整目录打包（`tar -C attack .`，已核实现状），所以 controller 与每台 agent 看到同一份插件。加载点三处——`start.py` / `controller.py` 启动时（预检「场景引用的 mode/judge 是否存在」）、`agent.main()` 入口（含 `--shard-lease` 分片路径，保证子进程也注册）、每个分片子进程。controller 与 agent 各自加载、各自校验；远端缺插件时 agent 按现有协议拒绝 lease（24），不静默降级。
- `bootstrap.py` 的必需文件清单追加 `scenarios/`、`plugins/modes/`、`plugins/judges/`、`plugins/reports/` 目录检查。
- 场景引用不存在的 mode/judge → 启动前拒绝（21），不进入执行路径。
- 契约文档：`docs/attack-extending.md`（新场景/新模式/新判定/新段落的模板与验收命令）。
- 守门测试：`tests/unit/test_plugins.py`、`tests/unit/test_scenarios.py` 自动遍历目录，新增文件不写测试也会被覆盖。

## 11. 稳定性（功能稳定的具体清单）

1. **行为等价（结构等价，不做数值等价）**：mock 下墙钟与调度会让 `avg_rps / elapsed_s / ok_total` 抖动，所以验收标准是——(a) `summary.json` 键集合与类型快照（旧键只增不改）；(b) plan 非易变字段（target/paths/stages/budget/health/limits/agents）逐键相等；(c) 参数组合矩阵的退出码与 `stop_reason` 类别一致；(d) 确定性可断言的值（lease 均分参数、预算裁剪上限、verdict）精确相等；(e) 计数类数值允许容差（±5%）或只断言下界。不引入假时钟，不为测试改造核心时间源。
2. **静默异常清理**（已核到的点）：
   - `controller.py:173` 收尾写 stop 失败 `pass` → 记录 stderr；
   - `controller.py:555-558` finally 关闭通道失败 `pass` → 记录；
   - `agent.py` 的 `proc_stats / fd_limit` 裸 except 返回 None → 首次失败记录一行原因；
   - `analyze.py` 对坏 JSON 行无处理 → 跳过并记录行号。
   原则：预期内断开 = 一行日志；非预期 = 异常栈。禁止无记录的 `pass`。
3. **平台**：向导/报告在 Windows 控制台（cp936→utf-8）与 UTF-8 管道下都要工作；子进程显式 `PYTHONIOENCODING=utf-8`（沿用现有 `_child_env` 模式）。
4. **契约测试**：`summary.json` 旧键集合做快照断言（只允许新增键）；`RunResult` 字段与退出码语义断言。
5. **回归基线**：现有 20 个套件 + selftest.py 22 项全绿是每个阶段合入的门槛；`run_all.py` 的 SUITES 追加新套件。

## 12. 测试计划（新增）

| 套件 | 断言 |
|---|---|
| `unit/test_core_api.py` | execute_run 契约；退出码映射；summary 旧键快照 |
| `unit/test_scenarios.py` | 全部场景包可加载；合并优先级；非法包报字段路径；未知 mode/judge 拒绝 |
| `unit/test_verdict.py` | standard / slow 判定；场景 judge 选择 |
| `unit/test_report.py` | 段落齐全；动态文本转义；无 http(s) 外链；中断数据也能生成 |
| `unit/test_wizard.py` | URL 归一化；归属重输不匹配重问；菜单选择；高强度二次确认；注入输入、无网络 |
| `unit/test_plugins.py` | 发现/注册；重名拒绝；坏插件记录但不崩 |
| `mock/test_e2e_wizard.py` | 子进程跑 `start.py`（管道喂答案，`ATTACK_MOCK=1`），quick 场景结束 exit 0、`report.html` 存在且含结论 |

## 13. 实施顺序（每步跑全量回归）

1. 核心层抽取（controller → `lib/core`）+ 等价性测试（**纯重构，行为零变化**）。
2. 场景层（schema/加载/合并/判定器）+ 4 个场景包 + `--scenario`。
3. 向导 + 报告 + `start-attack.cmd`。
4. 插件加载器 + 契约文档 + 守门测试。
5. 静默异常清理与 Windows/编码验证；文档更新（README / ATTACK_PROJECT / docs/attack-extending.md）。

## 14. 迁移与回滚

- 全部为新增目录/文件；controller.py 只做「搬家式」重构，参数与退出码不变。
- 每阶段独立 commit；任一阶段出问题 `git revert` 该阶段即可回到上一可用状态。
- `conf/init.json` 不需要迁移；场景包是并行配置面。

## 15. 已知风险

1. 重构行为漂移 → §11.1 等价性比较 + 每步全量回归。
2. Windows 编码 → cmd 入口显式 UTF-8 + 子进程测试。
3. 报告在中断/短阶段数据缺失 → 生成器对缺失字段降级显示，不抛错。
4. 插件执行本地代码的风险 → 只扫描固定目录、导入失败不吞、文档声明「插件等同源码」。
5. 向导让发包过于容易 → 归属确认 + 场景默认预算 + 审计三件套；这是本地工具的边界，不冒充线上验证。

## 16. 留给实现者的判断

- 场景包字段命名可按实现微调，但必须保持「数据驱动、不改核心」的契约与守门测试。
- core 包的文件切分可按行数调整，单文件 ≤500 行。
- 报告视觉风格从简（纯 HTML + SVG，信息优先），不做前后端框架。
- 向导文案可打磨，但流程步骤（网址 → 归属 → 场景 → 力度 → 确认）不变。