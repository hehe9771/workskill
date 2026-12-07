# attack 框架 v2 实施计划

> **执行状态（2026-12-06）：Task 1–12 全部完成。**
> 模块级 7 套 66 项全绿；端到端 22 项全绿（旧 13 + 新 9）。
> 执行方式：Native（本会话内直接实现）；仓库不是 git 仓库，故无 commit 步骤。
> 证据：`attack/out/final-selftest.log`、`attack/out/selftest-*/` 下的 state/events/audit/samples。

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 把 `attack/` 从「单进程 runner + shell 分发」重构成 controller/agent 分层框架：有 WAL 可续跑、四条确定性停止路径、append-only 审计、先验 schema、资源看护。

**Architecture:** controller 决定打什么（plan/预算/窗口/健康闸门），通过 `lib/transport.py` 的两种同构通道（本地子进程管道 / paramiko SSH）把 `lease` 下发给 agent；agent 只执行单个 stage 并按秒回报，读到 EOF / `stop` / 哨兵文件即自停。状态只存在 controller 侧的 WAL 里，agent 无状态。

**Tech Stack:** Python 3.6+ 标准库；多机时 paramiko（延迟 import，仅 controller 需要）。

**Spec:** `docs/superpowers/specs/2026-12-06-attack-framework-v2-design.md`

## Global Constraints

- Python 3.6+，只用标准库；`paramiko` 只在 `kind=ssh` 时 import，本地路径与 `runner.py` 兼容壳无第三方依赖。
- 攻击原语签名不变：`async def mode_x(ctx, wid) -> None`；`lib/engine.py` 只允许加连接注册表与 `finally: _close()`。
- `summary.json` 旧键全部保留，只新增字段；现有 13 项 selftest 一行不改。
- `stages[].conns/rps` 是**全网总量**；`lease.conns/rps` 是单机量，由 controller 均分。
- 预算：`max_requests` 数 ok+err；`max_bytes` 只数出向；续跑半段计入已花。
- 凭据只走环境变量（`REMOTE_PASS` / `SSH_KEY`），不进 `init.json`，不进 `plan_hash`。
- 测试不起外网、只打 127.0.0.1，限速 ≤ 1000 RPS，单用例 ≤ 8 秒。

## Review Focus

1. **agent 读到半行 JSON**（SSH/管道分帧）：必须丢弃残行而不是当成合法报文，否则会误判 lease。
2. **controller 在阶段中途被杀**：agent 必须在 2 秒内自停，否则残留流量无人负责。
3. **`--resume` 指向已完成 run**：必须拒绝（退出码 25）而不是重打一遍。
4. **`rps=0`（不限速）与预算同时出现**：预算必须是唯一刹车，不能被「不限速」绕过。
5. **多 agent 时间线缺秒**（某 agent 掉线）：聚合不得把缺失秒当成 0 RPS 去触发掉速判定。

---

### Task 1: 配置 schema 校验

**Files:**
- Create: `attack/lib/schema.py`
- Test: `attack/tests/unit/test_schema.py`

**Interfaces:**
- Produces: `class SchemaError(Exception)`（`.fields: list[str]`）、`validate(cfg: dict) -> list[str]`（返回 warnings，错误抛 `SchemaError`）、`ALLOWED_KEYS: dict[str, set]`

- [ ] **Step 1: 写失败测试**

```python
def test_unknown_key_warns_but_passes():
    warns = schema.validate({"target": {"host": "a"}, "typo_section": {}})
    assert any("typo_section" in w for w in warns)

def test_bad_type_raises_with_field():
    try:
        schema.validate({"target": {"host": "a", "port": "abc"}})
    except schema.SchemaError as exc:
        assert "target.port" in " ".join(exc.fields)
    else:
        raise AssertionError("应当抛 SchemaError")

def test_stage_negative_duration_raises():
    cfg = {"profiles": {"p": {"stages": [{"conns": 10, "duration": -1}]}}}
    try: schema.validate(cfg)
    except schema.SchemaError as exc: assert "duration" in str(exc)
    else: raise AssertionError("应当抛")

def test_valid_config_no_error():
    assert schema.validate({"target": {"host": "127.0.0.1", "port": 8080}, "paths": ["/"]}) == []
```

- [ ] **Step 2: 跑测试确认失败** — `python tests/unit/test_schema.py` → `ModuleNotFoundError: lib.schema`
- [ ] **Step 3: 实现 `validate`**：键白名单覆盖 `target/paths/headers/profiles/health/limits/budget/window/runtime/allow_targets/agents`；类型与区间：`port∈1..65535`、`conns>0`、`rps>=0`、`duration>0`、`paths` 非空 `list[str]`、`window.start/end` 形如 `HH:MM`。未知键进 warnings。
- [ ] **Step 4: 跑测试确认通过**
- [ ] **Step 5: 提交**（本仓库不是 git 仓库，跳过 commit；在计划勾选中标注 `commit: skipped (no git)`）

---

### Task 2: plan 构建与均分

**Files:** Create `attack/lib/plan.py`；Test `attack/tests/unit/test_plan.py`
**Interfaces:**
- Consumes: `lib.config.load/build_target/build_stages`、`lib.schema.validate`
- Produces: `build_plan(cfg, profile=None, overrides=None, now=None) -> dict`（键：`run_id/target/paths/stages/budget/window/limits/agents/health/runtime/plan_hash`）、`split_for_agents(plan) -> list[dict]`（每 agent 的 `conns/rps`）、`within_window(window, now=None) -> bool`、`plan_hash(plan) -> str`

- [ ] **Step 1: 失败测试**：均分余数给前几台（`conns=10, agents=3` → `[4,3,3]`）；`rps=0` 均分仍为 0；窗口 `22:00-06:00` 跨零点 `01:00` 为真、`12:00` 为假；`plan_hash` 相同输入稳定、改 `paths` 变化、改 `agents[].user` 不变。
- [ ] **Step 2: 确认失败**
- [ ] **Step 3: 实现**（`run_id` = `%Y%m%d-%H%M%S`；窗口跨零点用 `start>end` 判定；`plan_hash` 对剔除 `run_id/out` 后的规范化 JSON 求 sha256）
- [ ] **Step 4: 确认通过**

---

### Task 3: 模式注册表 + engine 连接回收

**Files:** Create `attack/lib/registry.py`；Modify `attack/lib/engine.py`（`MODES` → 装饰器注册；补齐 `mode_http/cachebypass/rangeflood/tlshs` 的 `finally: _close`；新增 `ctx.conns: set` 与 `shed_idle(n) -> int`）；Test `attack/tests/unit/test_registry.py`
**Interfaces:**
- Produces: `register(name, needs_tls=False, needs_root=False, params=(), slow=False)`、`get(name)`、`info() -> list[dict]`；`engine.shed_idle(ctx, n) -> int`、`ctx.conns`、`ctx.shed_count`

- [ ] **Step 1: 失败测试**：`info()` 含 `http` 且 `params` 含 `pipeline`；`get("nope")` 抛 `KeyError`；`shed_idle(ctx, 5)` 返回实际关闭数并累加 `ctx.shed_count`。
- [ ] **Step 2: 确认失败**
- [ ] **Step 3: 实现**：装饰器把函数登记进 `MODES`，`ModeSpec` 是 `dict`；`shed_idle` 从 `ctx.conns` 弹出并 `close()`。
- [ ] **Step 4: 跑现有 9 模式 selftest，确认行为未变**（`python tests/selftest.py` 的 `http`…`udp` 用例仍 PASS）

---

### Task 4: WAL（状态 + 事件）

**Files:** Create `attack/lib/wal.py`；Test `attack/tests/unit/test_wal.py`
**Interfaces:** `Wal(run_dir)`、`.init(plan)`、`.load()`、`.set_phase(phase, **fields)`、`.event(kind, **fields)`、`.state` dict
- [ ] **Step 1: 失败测试**：`init` 后 `state.json` 存在且 `phase=="INIT"`；`set_phase("STAGE_RUNNING", stage_index=2)` 后 `load()` 读到 2；`event` 追加两行且带 `ts`；写一半崩溃不产生半个文件（用 `tmp+os.replace` 验证：写入后文件可 `json.loads`）。
- [ ] **Step 2: 确认失败** → **3 实现** → **4 确认通过**

---

### Task 5: 预算

**Files:** Create `attack/lib/budget.py`；Test `attack/tests/unit/test_budget.py`
**Interfaces:** `Budget(limits: dict)`、`.add(ok, err, out_bytes)`、`.check() -> str|None`、`.snapshot() -> dict`、`.commit_resume(spent: dict)`
- [ ] **Step 1: 失败测试**：`max_requests=100`，`add(60,40,0)` 后 `check()=="budget:requests"`；`add(50,0)` 不触发；`max_bytes` 只累加出入参；`commit_resume({"requests": 80})` 后 `check()` 仍 `None`、再 `add(20,0)` 才触发；三项都为 0 时永不为 `None`。
- [ ] **Step 2: 确认失败** → **3 实现** → **4 确认通过**

---

### Task 6: 审计

**Files:** Create `attack/lib/audit.py`；Test `attack/tests/unit/test_audit.py`
**Interfaces:** `Audit(path, run_id, operator)`、`.run_start(plan)`、`.stage_done(idx, summary)`、`.run_end(summary)`；模块级 `operator() -> str`
- [ ] **Step 1: 失败测试**：三行事件、`event` 名正确；`plan_hash` 出现在 `run_start`；含 `password` 的 plan 字段不得出现在任何一行（断言 `"secret" not in text`）；文件只追加（第二次 `run_start` 不截断）。
- [ ] **Step 2: 确认失败** → **3 实现**（`json.dumps` 前剔 `password/token/secret` 键）→ **4 确认通过**

---

### Task 7: 传输层

**Files:** Create `attack/lib/transport.py`；Test `attack/tests/unit/test_transport.py`
**Interfaces:** `Channel.write_line(dict)`、`.read_line(timeout: float) -> dict|None`、`.close()`；`open_channel(spec: dict, argv: list[str]) -> Channel`；`class FrameError(Exception)`
- [ ] **Step 1: 失败测试**：起 `python -c` 子进程回声，`write_line({"a":1})` 后 `read_line(2)` 得 `{"a":1}`；喂半行 JSON + 换行 → 抛 `FrameError`；超时返回 `None`；`close()` 后子进程 2 秒内退出。
- [ ] **Step 2: 确认失败** → **3 实现**（`LocalChannel` 用 `Popen(stdin/stdout=PIPE, text=True, encoding="utf-8")`；`SSHChannel` 用 paramiko `open_session()`，`import` 放函数内）→ **4 确认通过**

---

### Task 8: agent

**Files:** Create `attack/agent.py`；Test `attack/tests/unit/test_agent.py`
**Interfaces:**
- Consumes: `lib.engine`、`lib.registry`、`lib.safety.Policy`
- Produces: `main(argv)`；`PROTOCOL_VERSION = 1`；`handle_lease(lease, sender) -> dict`（`ack` 报文）；`class AgentState`（`stop_reason`、`conns`、`shed_count`）
- [ ] **Step 1: 失败测试**（本地起靶场 + 直接喂 JSONL）：`hello` 回 `v/agent_version/has_proc`；lease 目标不在 `--allow` → `{"type":"ack","accepted":false}`；lease 合法 → `ack.accepted` 且开始出 `sample`；发 `stop` → 1 秒内出 `bye` 且进程退出码 0；stdin 关闭 → 同样退出（EOF 自停）；`budget_share.requests=50` 时 2 秒内自停且 `stage_done.reason=="budget"`。
- [ ] **Step 2: 确认失败** → **3 实现**（stdout 只写协议、`logging`/`print` 全重定向 stderr；哨兵每 500 ms 轮询；`workers>1` 用 `mp` 子进程、指标求和）→ **4 确认通过**

---

### Task 9: controller

**Files:** Create `attack/controller.py`；Test `attack/tests/unit/test_controller.py`
**Interfaces:**
- Consumes: `lib.plan`、`lib.wal`、`lib.budget`、`lib.audit`、`lib.transport`、`lib.aggregate`
- Produces: `main(argv)`；`run(plan, channels, wal, audit, budget) -> dict`；退出码 `0/4/21/22/23/24/25`
- [ ] **Step 1: 失败测试**：单 agent 本地跑 2 级 → `state.json.phase=="DONE"`、`summary.json.stages==2`；`max_requests=200` → `stop_reason` 以 `budget` 开头；`touch STOP` 后 2 秒内 `phase=="ABORTED"`；`--resume` 已完成 run → 退出码 25；窗口外 → 22；schema 错 → 21；agent 起不来 → 24。
- [ ] **Step 2: 确认失败** → **3 实现**（状态机 + `lib/aggregate.py` 落盘 + 健康闸门复用 v1 `evaluate_health` 语义、缺失秒不算 0）→ **4 确认通过**

---

### Task 10: 兼容壳与分发脚本

**Files:** Modify `attack/runner.py`（薄壳 → `controller.main`；`--agent` → `agent.main`）、`attack/run-attack.sh`（start 走 controller、stop 写哨兵）、`attack/conf/init.json`（新增 `budget/window/agents`）
**Interfaces:** `runner.py --init --profile --i-own-target` 与 v1 参数全集兼容；`--conns-div` 收到时 WARN 并忽略。

- [ ] **Step 1: 失败测试**：`python runner.py --init conf/init.json --profile smoke --conns-div 3 --dry-run` 输出含 `WARN` 且退出 0；`runner.py --agent --stdio` 进入协议模式（喂 `hello` 得回包）。
- [ ] **Step 2: 确认失败** → **3 实现** → **4 确认通过**

---

### Task 11: 自检扩到 22 项

**Files:** Modify `attack/tests/selftest.py`（13 项不动，追加 9 项：`budget-stop`/`killswitch-file`/`agent-eof`/`resume`/`schema-reject`/`window-refuse`/`queue-backpressure`/`resource-guard`/`audit-written`）
- [ ] **Step 1: 跑现有 13 项确认仍绿（重构未打断旧行为）**
- [ ] **Step 2: 写 9 项新用例，逐项跑到 PASS**
- [ ] **Step 3: 全量 `python tests/selftest.py` → 22/22**

---

### Task 12: 文档

**Files:** Modify `attack/README.md`（新增 controller/agent/预算/哨兵/审计/续跑章节，删 `--conns-div`）、`docs/superpowers/specs/2026-12-06-attack-framework-v2-design.md`（§11 已定稿，无需改）
- [ ] **Step 1: 按 §11 决策更新 README，命令块逐条用 `--dry-run` 验证可执行**
- [ ] **Step 2: 记录最终 22 项自检输出作为验收证据**