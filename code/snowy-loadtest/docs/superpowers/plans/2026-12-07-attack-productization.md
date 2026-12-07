# attack 产品化实施计划（核心 / 场景 / 接口三层分离）

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 把 attack 从专家 CLI 改造成「向导 + 可读报告 + 数据驱动场景」的产品化工具，同时保持既有行为、退出码与安全护栏不变。

**Architecture:** 核心层 `lib/core` 提供稳定的 `execute_run / preview_plan` API；场景层用 `scenarios/*.json` 场景包 + `lib/verdict.py` 判定器注册表把「体检项目」变成数据；接口层（`start.py` 向导、`report.html`、controller CLI）只调用核心 API；`plugins/` 提供模式、判定器、报告段落三个代码扩展点。

**Tech Stack:** Python 3.7+（本机 3.8.20），纯标准库；项目自带零依赖测试 harness；Windows 开发、Linux 执行。

**Spec:** `D:\mydoc\workskill\code\snowy-loadtest\docs\superpowers\specs\2026-12-07-attack-productization-design.md`

## Global Constraints

- 只允许标准库；不新增第三方依赖，不引 YAML（场景包一律 JSON）。
- 新代码/被改写的文件单文件 ≤500 行；超了拆文件。
- 禁止静默吞异常：预期内断开写一行 stderr，非预期写异常栈；不留无记录的 `pass`。
- 不改 agent v1 协议、不改 `lib/engine.py` 的攻击行为、不改 `runner.py` 的转发逻辑、不改 `run-attack.sh`。
- 兼容面：`controller.py` 旧参数与退出码（0/4/20/21/22/24/25）、`summary.json` 旧键只增不改、无场景 run 的 `plan_hash` 与现在一致。
- 安全护栏：`allow_targets`、`--i-own-target`、agent `--allow` 纵深校验、append-only 审计保持不变；场景包/插件不得声明 `allow_targets / limits / agents / target`。
- 所有用户可见文案与文档用中文；向导/报告输出不含 emoji（避免 GBK 控制台编码崩溃）。
- 测试零出网：涉及网络的测试必须设 `ATTACK_MOCK=1`；单测不得发网络请求。
- 本机测试解释器：`PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"`；套件最后一行必须打印 `N/M 通过`。
- Git 仓库根是 `D:/mydoc/workskill`；本计划所有 `git add` 路径相对该根。只提交本任务列出的文件，不提交 `out/`。
- 场景/插件目录支持环境变量覆盖：`ATTACK_SCENARIO_DIR`、`ATTACK_PLUGIN_DIR`（仅测试与运维，默认 `attack/scenarios`、`attack/plugins`）。

## Review Focus

1. **URL 形态**：大小写主机、带端口、带路径、尾斜杠、空 scheme 的输入 → `parse_url` 归一化后归属确认与路径池必须正确；猜错会导致确认永远匹配不上，或用户输入的路径根本没被打到。测试在 Task 10。
2. **部分数据报告**：中断/缺 samples/缺 stage summary 的 run → 报告必须降级显示「本次未采集到」而不能崩溃。测试在 Task 9。
3. **HTML 转义**：URL/path/consent 等用户可控文本进报告 → 必须 `html.escape`，不允许原始 `<`/`&` 注入，报告零外链。测试在 Task 9。
4. **场景冲突矩阵**：`--intensity` 单独、`--scenario`+`--profile`、`--scenario`+`--conns` → 必须拒绝（21）或按约定压成单级；猜错就是 10 倍负载差。测试在 Task 8。
5. **GBK 控制台**：向导中文输出被重定向到 GBK 控制台 → 不得 UnicodeEncodeError。测试在 Task 11。

## File Structure

| 动作 | 文件 | 职责 |
|---|---|---|
| 新建 | `attack/lib/core/__init__.py` | 公开类型：RunResult / Refused / Reporter |
| 新建 | `attack/lib/core/reporters.py` | ConsoleReporter（复刻现有终端输出） |
| 新建 | `attack/lib/core/outcome.py` | 健康闸门、metrics 归一化、状态码合并 |
| 新建 | `attack/lib/core/pool.py` | agent 拉起/握手/停止/残留检测 |
| 新建 | `attack/lib/core/stage.py` | 单级执行（从 controller 迁入） |
| 新建 | `attack/lib/core/run.py` | 编排主流程 + `execute_run` / `preview_plan` |
| 新建 | `attack/lib/verdict.py` | 判定器注册表：standard/slow/waf/cache |
| 新建 | `attack/lib/scenario_schema.py` | 场景包校验（键白名单 + 类型/区间） |
| 新建 | `attack/lib/scenarios.py` | 场景加载/合并/CLI 冲突矩阵 |
| 新建 | `attack/lib/report.py` | 自包含 HTML 报告 + 段落注册表 |
| 新建 | `attack/lib/wizard.py` | 向导流程（输入可注入） |
| 新建 | `attack/lib/plugins.py` | 插件扫描（modes/judges/reports） |
| 新建 | `attack/start.py` | 产品入口：向导 → 核心 → 报告 |
| 新建 | `attack/start-attack.cmd` | Windows 双击入口（UTF-8） |
| 新建 | `attack/scenarios/*.json` | 4 个场景包 |
| 新建 | `attack/plugins/{modes,judges,reports}/` | 扩展点目录（先放 .gitkeep） |
| 新建 | `docs/attack-extending.md` | 扩展契约文档 |
| 修改 | `attack/controller.py` | 变薄：参数解析 + 核心调用 + 退出码映射 |
| 修改 | `attack/agent.py` | 插件加载点 + 探针失败日志（协议不变） |
| 修改 | `attack/runner.py` | `--list-modes` 前加载插件 |
| 修改 | `attack/bootstrap.py` | REQUIRED_FILES 追加场景/插件目录 |
| 修改 | `attack/lib/plan.py` | plan 写入 scenario 身份 + consent（volatile） |
| 修改 | `attack/lib/audit.py` | run_start 记录 scenario / consent |
| 修改 | `attack/tests/run_all.py` | SUITES 追加新套件 |
| 修改 | `attack/README.md`、`attack/ATTACK_PROJECT.md` | 向导/场景/插件/报告说明 |

---

### Task 0: 基线提交与环境验证

**Files:**
- Create: `code/snowy-loadtest/attack/.gitignore`
- Commit: 现有 attack 目录 + docs

**Interfaces:** 无。

- [ ] **Step 1: 跑基线测试（改任何代码之前）**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
PYTHONIOENCODING=utf-8 "$PY" tests/run_all.py
PYTHONIOENCODING=utf-8 "$PY" tests/selftest.py
```

Expected: 两个命令退出码 0；run_all 汇总行形如 `210/210 通过`，selftest 形如 `22/22 通过`（以实际数字为准，记录到本任务笔记）。

- [ ] **Step 2: 写 `attack/.gitignore`**

```
out/
__pycache__/
*.pyc
```

- [ ] **Step 3: 基线提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack code/snowy-loadtest/docs/superpowers
git commit -m "chore: attack v2 基线入库（产品化改造前）"
git status --short -- code/snowy-loadtest/attack
```

Expected: status 无输出（`out/`、`__pycache__` 已被忽略）。

---

### Task 1: 核心 API 骨架（RunResult / 异常 / Reporter）

**Files:**
- Create: `code/snowy-loadtest/attack/lib/core/__init__.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_core_types.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`（SUITES 追加 `("unit", "test_core_types.py")`）

**Interfaces:**
- Produces:
  - `RunResult(NamedTuple)` 字段依次为 `run_id: str, run_dir: str, summary: dict, exit_code: int, stop_reason: Optional[str]`
  - `Refused(fields: list[str], code: int)`：属性 `.fields`、`.code`（只用 20/21/22）
  - `AgentStartError`、`ResumeError`（普通 Exception 子类）
  - `Reporter` 基类：`event(self, kind: str, payload: dict) -> None`
  - `NullReporter(Reporter)`：忽略所有事件

- [ ] **Step 1: 写失败测试** `tests/unit/test_core_types.py`

```python
#!/usr/bin/env python3
"""unit：核心 API 类型骨架。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import AgentStartError, NullReporter, Refused, Reporter, ResumeError, RunResult  # noqa: E402


def test_run_result_field_order():
    r = RunResult("rid", "out/rid", {"ok": 1}, 0, None)
    assert tuple(r._fields) == ("run_id", "run_dir", "summary", "exit_code", "stop_reason")
    assert r.summary == {"ok": 1} and r.stop_reason is None


def test_refused_carries_fields_and_code():
    try:
        raise Refused(["target.host: 缺失"], 21)
    except Refused as exc:
        assert exc.code == 21
        assert exc.fields == ["target.host: 缺失"]
        assert "target.host" in str(exc)


def test_error_and_reporter_types():
    assert issubclass(AgentStartError, Exception)
    assert issubclass(ResumeError, Exception)
    assert issubclass(NullReporter, Reporter)
    NullReporter().event("stage_started", {"stage": 1})   # 不抛异常即可


if __name__ == "__main__":
    sys.exit(run([
        ("run result field order", test_run_result_field_order),
        ("refused fields/code", test_refused_carries_fields_and_code),
        ("error/reporter types", test_error_and_reporter_types),
    ]))
```

- [ ] **Step 2: 跑测试确认失败**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/unit/test_core_types.py
```

Expected: FAIL/报错 `ModuleNotFoundError: No module named 'lib.core'`（或导入失败）。

- [ ] **Step 3: 实现 `lib/core/__init__.py`**

按 Interfaces 定义四个异常/类型与两个 Reporter 类；模块 docstring 写明退出码含义（20 未授权 / 21 配置 / 22 窗口 / 24 agent / 25 续跑）。

- [ ] **Step 4: 跑测试确认通过**

Run: 同 Step 2。Expected: `3/3 通过`。

- [ ] **Step 5: 接入 run_all 并回归 unit**

在 `tests/run_all.py` 的 `SUITES` 列表追加 `("unit", "test_core_types.py")`，然后：

```bash
PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/run_all.py tests/unit
```

Expected: 退出码 0，新增套件出现在报告里。

- [ ] **Step 6: 提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/core/__init__.py code/snowy-loadtest/attack/tests/unit/test_core_types.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(core): core API 类型骨架（RunResult/Refused/Reporter）"
```

---

### Task 2: 判定器与健康判定模块

**Files:**
- Create: `code/snowy-loadtest/attack/lib/verdict.py`
- Create: `code/snowy-loadtest/attack/lib/core/outcome.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_verdict.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_outcome.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`（追加两个套件）

**Interfaces:**
- Produces（`lib.verdict`）：
  - `JUDGES: dict[str, callable]`；`judge(name) -> decorator`；`get(name) -> callable`（未知抛 `KeyError`，信息含可选名）；`names() -> list[str]`；`evaluate(name: str, metrics: dict) -> str`
  - metrics 键：`requests, ok, server_err, blocked, challenge, client_err, challenge_rate_pct, blocked_rate_pct, origin_reach_pct, err_rate_pct, server_err_rate_pct, p95_ms, peak_conns, slow_ms`
- Produces（`lib.core.outcome`）：
  - `evaluate_health(cur: dict, prev: dict|None, hp: dict) -> (bool, str)`（从 `controller.evaluate_health` 原样搬迁）
  - `merge_status(results: list[dict]) -> dict`
  - `metrics_from_summary(summary: dict, slow_ms: float = 1000) -> dict`

- [ ] **Step 1: 写失败测试** `tests/unit/test_verdict.py`

```python
#!/usr/bin/env python3
"""unit：判定器注册表与四种判定。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import verdict  # noqa: E402


def m(**kw):
    base = {"requests": 100, "ok": 0, "server_err": 0, "blocked": 0, "challenge": 0,
            "challenge_rate_pct": 0.0, "blocked_rate_pct": 0.0, "origin_reach_pct": 0.0,
            "err_rate_pct": 0.0, "server_err_rate_pct": 0.0, "p95_ms": 5, "peak_conns": 10,
            "slow_ms": 1000}
    base.update(kw)
    return base


def test_standard_paths():
    assert verdict.evaluate("standard", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("standard", m(blocked=90, challenge=10)) == "blocked_at_edge"
    assert verdict.evaluate("standard", m(server_err=10)) == "target_degraded"
    assert verdict.evaluate("standard", m(ok=90)) == "reached_origin"
    assert verdict.evaluate("standard", m(ok=100, p95_ms=1500)) == "reached_origin_slow"
    assert verdict.evaluate("standard", m(ok=50, blocked=50)) == "mixed"


def test_slow_paths():
    assert verdict.evaluate("slow", m(requests=0, peak_conns=0)) == "no_traffic"
    assert verdict.evaluate("slow", m(requests=0, peak_conns=500)) == "connections_held"
    assert verdict.evaluate("slow", m(server_err_rate_pct=6)) == "target_degraded"
    assert verdict.evaluate("slow", m(err_rate_pct=9)) == "connection_errors"


def test_waf_paths():
    assert verdict.evaluate("waf", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("waf", m(challenge_rate_pct=20)) == "waf_challenge"
    assert verdict.evaluate("waf", m(blocked_rate_pct=70)) == "blocked_at_edge"
    assert verdict.evaluate("waf", m(origin_reach_pct=90)) == "no_waf_detected"
    assert verdict.evaluate("waf", m(origin_reach_pct=50)) == "mixed"


def test_cache_paths():
    assert verdict.evaluate("cache", m(requests=0)) == "no_traffic"
    assert verdict.evaluate("cache", m(origin_reach_pct=85)) == "cache_bypassable"
    assert verdict.evaluate("cache", m(blocked_rate_pct=80)) == "blocked_at_edge"
    assert verdict.evaluate("cache", m(origin_reach_pct=50)) == "mixed"


def test_unknown_judge():
    expect_raises(KeyError, lambda: verdict.evaluate("nope", m()), must_contain="nope")
    assert verdict.names() == ["cache", "slow", "standard", "waf"]


if __name__ == "__main__":
    sys.exit(run([
        ("standard paths", test_standard_paths),
        ("slow paths", test_slow_paths),
        ("waf paths", test_waf_paths),
        ("cache paths", test_cache_paths),
        ("unknown judge", test_unknown_judge),
    ]))
```

- [ ] **Step 2: 写失败测试** `tests/unit/test_outcome.py`

```python
#!/usr/bin/env python3
"""unit：健康闸门与 metrics 归一化。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import outcome  # noqa: E402

HP = {"abort_error_rate_pct": 8.0, "abort_server_err_rate_pct": 5.0,
      "abort_block_rate_pct": 60.0, "abort_challenge_rate_pct": 50.0,
      "abort_p95_ms": 0, "degrade_tolerance": 0.35, "min_stage_seconds": 20}


def cur(**kw):
    base = {"server_err_rate_pct": 0.0, "p95_ms": 5, "challenge_rate_pct": 0.0,
            "blocked_rate_pct": 0.0, "err_rate_pct": 0.0, "elapsed_s": 60,
            "plan": {"conns": 100}, "avg_rps": 1000.0}
    base.update(kw)
    return base


def test_each_gate():
    assert outcome.evaluate_health(cur(server_err_rate_pct=6), None, HP)[0] is False
    assert outcome.evaluate_health(cur(p95_ms=200), None, dict(HP, abort_p95_ms=100))[0] is False
    assert outcome.evaluate_health(cur(challenge_rate_pct=60), None, HP)[0] is False
    assert outcome.evaluate_health(cur(blocked_rate_pct=70), None, HP)[0] is False
    assert outcome.evaluate_health(cur(err_rate_pct=10), None, HP)[0] is False
    prev = cur(plan={"conns": 100}, avg_rps=1000.0)
    assert outcome.evaluate_health(cur(plan={"conns": 200}, avg_rps=500.0), prev, HP)[0] is False
    assert outcome.evaluate_health(cur(), None, HP) == (True, "ok")


def test_short_stage_skips_degrade():
    prev = cur(plan={"conns": 100}, avg_rps=1000.0)
    ok, why = outcome.evaluate_health(cur(plan={"conns": 200}, avg_rps=1, elapsed_s=5), prev, HP)
    assert ok is True and "太短" in why


def test_metrics_from_summary():
    m = outcome.metrics_from_summary({"requests_total": 10, "ok_total": 8, "p95_ms": 3})
    assert m["requests"] == 10 and m["ok"] == 8 and m["p95_ms"] == 3 and m["slow_ms"] == 1000


if __name__ == "__main__":
    sys.exit(run([
        ("health gates", test_each_gate),
        ("short stage", test_short_stage_skips_degrade),
        ("metrics mapping", test_metrics_from_summary),
    ]))
```

- [ ] **Step 3: 跑测试确认失败**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
PYTHONIOENCODING=utf-8 "$PY" tests/unit/test_verdict.py
PYTHONIOENCODING=utf-8 "$PY" tests/unit/test_outcome.py
```

Expected: 都是导入失败。

- [ ] **Step 4: 实现 `lib/verdict.py` 与 `lib/core/outcome.py`**

判定逻辑按以下精确规则（顺序即优先级）：

```python
@judge("standard")
def _standard(m):
    requests = int(m.get("requests") or 0)
    if not requests:
        return "no_traffic"
    if (m.get("blocked", 0) + m.get("challenge", 0)) / float(requests) >= 0.8:
        return "blocked_at_edge"
    if m.get("server_err", 0) / float(requests) >= 0.05:
        return "target_degraded"
    if m.get("ok", 0) / float(requests) >= 0.8:
        if m.get("slow_ms") and m.get("p95_ms", 0) >= m.get("slow_ms"):
            return "reached_origin_slow"
        return "reached_origin"
    return "mixed"

@judge("slow")
def _slow(m):
    if not int(m.get("requests") or 0) and not int(m.get("peak_conns") or 0):
        return "no_traffic"
    if m.get("server_err_rate_pct", 0) >= 5.0:
        return "target_degraded"
    if m.get("err_rate_pct", 0) >= 8.0:
        return "connection_errors"
    return "connections_held"

@judge("waf")
def _waf(m):
    if not int(m.get("requests") or 0):
        return "no_traffic"
    if m.get("challenge_rate_pct", 0) >= 10.0:
        return "waf_challenge"
    if m.get("blocked_rate_pct", 0) >= 60.0:
        return "blocked_at_edge"
    if m.get("origin_reach_pct", 0) >= 80.0:
        return "no_waf_detected"
    return "mixed"

@judge("cache")
def _cache(m):
    if not int(m.get("requests") or 0):
        return "no_traffic"
    if m.get("origin_reach_pct", 0) >= 80.0:
        return "cache_bypassable"
    if m.get("blocked_rate_pct", 0) >= 60.0:
        return "blocked_at_edge"
    return "mixed"
```

`outcome.evaluate_health` 从 `controller.py` 的现有实现逐行搬迁（语义不变），`merge_status` 同理。

- [ ] **Step 5: 跑测试确认通过**

Run: 同 Step 3。Expected: `5/5 通过` 与 `3/3 通过`。

- [ ] **Step 6: 接入 run_all 并提交**

`SUITES` 追加 `("unit", "test_verdict.py")`、`("unit", "test_outcome.py")`，然后：

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/verdict.py code/snowy-loadtest/attack/lib/core/outcome.py code/snowy-loadtest/attack/tests/unit/test_verdict.py code/snowy-loadtest/attack/tests/unit/test_outcome.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(verdict): 判定器注册表（standard/slow/waf/cache）与健康闸门模块"
```

---

### Task 3: agent 池与单级执行抽取

**Files:**
- Create: `code/snowy-loadtest/attack/lib/core/pool.py`
- Create: `code/snowy-loadtest/attack/lib/core/stage.py`
- Modify: `code/snowy-loadtest/attack/controller.py`（删除本地实现，改 import）
- Test: `code/snowy-loadtest/attack/tests/mock/test_core_pool.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.core.pool`）：
  - `PROTOCOL_VERSION = 1`
  - `agent_argv(plan, spec, sentinel) -> list[str]`
  - `launch(spec, plan, sentinel, python=None) -> (channel, hello_dict)`
  - `stop_all(channels, reason="teardown") -> list[str]`：广播 stop、关闭通道、每通道最多等 2s 进程退出，返回仍存活的 agent id
- Produces（`lib.core.stage`）：
  - `run_stage(plan, channels, stage, budget, sentinel_set, stage_dir, attempt=1, poll=0.5) -> dict`（返回的 stage summary 键与现在完全一致）
- Consumes: `lib.transport.open_channel`、`lib.aggregate.Timeline`、`lib.plan.split_for_agents`、`lib.safety.ACK_TOKEN`

- [ ] **Step 1: 写失败测试** `tests/mock/test_core_pool.py`

```python
#!/usr/bin/env python3
"""mock：agent 池拉起/握手/停机无残留。"""
import os
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402
from lib.core import pool  # noqa: E402

os.environ.setdefault("ATTACK_MOCK", "1")
mocknet.install()


def plan():
    return {"target": {"host": mocknet.MOCK_HOST, "port": 8443, "tls": False,
                       "method": "GET", "sni": mocknet.MOCK_HOST},
            "paths": ["/"], "runtime": {"workers": 1}}


def test_launch_and_stop_no_residue():
    sentinel = os.path.join(tempfile.gettempdir(), "attack-core-pool.stop")
    ch, hello = pool.launch({"id": "local", "kind": "local"}, plan(), sentinel)
    assert hello["type"] == "hello" and hello["v"] == pool.PROTOCOL_VERSION
    assert pool.stop_all([("local", ch)]) == []


if __name__ == "__main__":
    sys.exit(run([("launch and stop", test_launch_and_stop_no_residue)]))
```

- [ ] **Step 2: 跑测试确认失败**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_core_pool.py
```

Expected: 导入 `lib.core.pool` 失败。

- [ ] **Step 3: 搬迁实现并切换 controller 引用**

把 `controller.py` 的 `agent_argv/launch`（44–71 行）搬进 `lib/core/pool.py`，`run_stage`（74–273 行）搬进 `lib/core/stage.py`；controller 改为 `from lib.core import pool, stage` 并调用 `pool.launch(...)`、`stage.run_stage(...)`。搬迁时保持函数体不变，仅把模块级常量/导入补齐。

- [ ] **Step 4: 跑新测试与现有 controller 回归**

```bash
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_core_pool.py
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_controller_mock.py
```

Expected: 新套件 `1/1 通过`；controller 套件与此前完全相同的通过数。

- [ ] **Step 5: 接入 run_all 并提交**

`SUITES` 追加 `("mock", "test_core_pool.py")`。

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/core/pool.py code/snowy-loadtest/attack/lib/core/stage.py code/snowy-loadtest/attack/controller.py code/snowy-loadtest/attack/tests/mock/test_core_pool.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "refactor(core): agent 池与单级执行迁入 lib/core（行为不变）"
```

---

### Task 4: 核心编排 + controller 薄适配（行为等价）

**Files:**
- Create: `code/snowy-loadtest/attack/lib/core/run.py`
- Create: `code/snowy-loadtest/attack/lib/core/reporters.py`
- Modify: `code/snowy-loadtest/attack/controller.py`（main 变薄）
- Test: `code/snowy-loadtest/attack/tests/mock/test_core_api.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.core`，从 `run.py` 重导出）：
  - `execute_run(config: dict, options: dict, reporter: Reporter|None = None) -> RunResult`
  - `preview_plan(config: dict, options: dict) -> dict`（dry-run 用的 plan；校验失败抛 `Refused`）
- `options` 键与现在 controller 的 overrides 一致，另加 `ack: bool`、`allow: list[str]`；`preview_plan` 忽略 `out/resume` 以外的执行相关键。
- Produces（`lib.core.reporters`）：`ConsoleReporter(out=print, err=sys.stderr)`，事件→现有终端行（格式串从 controller 原样复制）。

- [ ] **Step 1: 改前采集基线（必须先做）**

在 `attack/` 下创建 `out/_baseline_init.json`：

```json
{
  "target": {"scheme": "http", "host": "mock-target.invalid", "port": 8443, "method": "GET"},
  "paths": ["/", "/a"],
  "profiles": {"test": {"stages": [{"conns": 10, "rps": 300, "duration": 3}]}},
  "health": {"abort_error_rate_pct": 90, "degrade_tolerance": 0.99, "cooldown_s": 0, "min_stage_seconds": 1},
  "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120, "max_procs": 8,
             "max_body_size": 1048576, "max_pipeline": 8},
  "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
  "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1, "spoof_xff": true},
  "allow_targets": ["mock-target.invalid", "mock-target.invalid:8443"],
  "agents": [{"id": "local", "kind": "local"}]
}
```

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" controller.py --init out/_baseline_init.json --profile test --i-own-target --out out/_baseline --no-cooldown
```

Expected: 退出码 0，`out/_baseline/summary.json` 存在。

- [ ] **Step 2: 写失败测试** `tests/mock/test_core_api.py`

```python
#!/usr/bin/env python3
"""mock：execute_run 契约（进程内调用，agent 子进程走 mock）。"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import config as cfg_mod, mocknet  # noqa: E402
from lib.core import RunResult, execute_run, preview_plan  # noqa: E402

os.environ["ATTACK_MOCK"] = "1"
mocknet.install()

INIT = os.path.join(ATTACK, "out", "_baseline_init.json")
OUT = os.path.join(ATTACK, "out", "core-api-run")


def options(**extra):
    opts = {"profile": "test", "ack": True, "out": OUT, "no_cooldown": True}
    opts.update(extra)
    return opts


def test_preview_plan_returns_plan():
    plan = preview_plan(cfg_mod.load(INIT), options())
    assert plan["stages"][0]["conns"] == 10
    assert plan["plan_hash"].startswith("sha256:")


def test_execute_run_contract():
    result = execute_run(cfg_mod.load(INIT), options())
    assert isinstance(result, RunResult)
    assert result.exit_code == 0, result.exit_code
    assert os.path.exists(os.path.join(result.run_dir, "summary.json"))
    data = json.load(open(os.path.join(result.run_dir, "summary.json"), encoding="utf-8"))
    assert data["run_id"] == result.run_id
    assert data["stages_run"] == 1
    assert "verdict" in data and result.stop_reason is None


if __name__ == "__main__":
    sys.exit(run([
        ("preview plan", test_preview_plan_returns_plan),
        ("execute run contract", test_execute_run_contract),
    ]))
```

- [ ] **Step 3: 跑测试确认失败**

Expected: `ImportError: cannot import name 'execute_run'`。

- [ ] **Step 4: 实现 `reporters.py` 与 `run.py`，重写 controller.main**

- `run.py` 把 controller.main 的流程整体迁入：校验（schema/窗口/白名单）→ WAL/审计 → 拉 agent → 分级循环 → 健康判定 → 收尾 → summary/state/audit。
- 校验失败按现有文本构造 `Refused(fields, code)`；`agent 启动失败` 抛 `AgentStartError`；`--resume` 目标不存在/已结束抛 `ResumeError`。
- `execute_run` 捕获 `KeyboardInterrupt`，`stop_reason="interrupted"` 并正常收尾。
- `ConsoleReporter` 的每个事件输出与现在 controller 的 `_out/_err` 行**逐字一致**（`test_cli_mock.py` 是判据）。
- controller.main 只剩：解析参数 → 构造 options → `preview_plan`（dry-run）或 `execute_run` → 异常映射（`Refused.code` / 24 / 25）→ 返回 `result.exit_code`。

- [ ] **Step 5: 跑新测试、CLI 回归与等价比较**

```bash
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_core_api.py
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_controller_mock.py
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_cli_mock.py
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" controller.py --init out/_baseline_init.json --profile test --i-own-target --out out/_after --no-cooldown
PYTHONIOENCODING=utf-8 "$PY" - <<'PY'
import json
a = json.load(open("out/_baseline/summary.json", encoding="utf-8"))
b = json.load(open("out/_after/summary.json", encoding="utf-8"))
assert set(a) <= set(b), set(a) - set(b)
for k in ("stages_run", "stages_planned", "stopped_reason", "verdict"):
    assert a[k] == b[k], (k, a[k], b[k])
for k in ("ok_total", "err_total"):
    assert abs(a[k] - b[k]) <= max(10, 0.05 * a[k]), (k, a[k], b[k])
for k in ("target", "paths", "stages", "budget", "health", "limits", "agents", "plan_hash"):
    assert a["plan"][k] == b["plan"][k], k
print("equivalence OK")
PY
```

Expected: 新套件 `2/2 通过`；controller/cli 套件通过数不变；最后打印 `equivalence OK`。

- [ ] **Step 6: 接入 run_all 并提交**

`SUITES` 追加 `("mock", "test_core_api.py")`；再跑一次 `tests/run_all.py` 确认全绿。

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/core/run.py code/snowy-loadtest/attack/lib/core/reporters.py code/snowy-loadtest/attack/controller.py code/snowy-loadtest/attack/tests/mock/test_core_api.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "refactor(core): 编排迁入 execute_run，controller 变薄（行为等价）"
```

---

### Task 5: 契约快照与退出码矩阵

**Files:**
- Create: `code/snowy-loadtest/attack/tests/unit/test_contract.py`
- Create: `code/snowy-loadtest/attack/tests/mock/test_exit_codes.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:** 无新接口；锁定 `summary.json` 旧键与退出码语义。

- [ ] **Step 1: 写 `tests/unit/test_contract.py`**

```python
#!/usr/bin/env python3
"""unit：契约快照——summary 旧键集合 + RunResult 字段。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import run  # noqa: E402
from lib.core import RunResult  # noqa: E402

OLD_SUMMARY_KEYS = {
    "run_id", "plan", "stages", "stages_run", "stages_planned",
    "ok_total", "err_total", "bytes_total", "out_bytes_total",
    "server_err_total", "blocked_total", "client_err_total",
    "status_counts", "challenge_total", "challenge_rate_pct",
    "origin_reach_pct", "effective_rps", "p95_ms", "err_rate_pct",
    "peak_rps", "peak_conns", "max_clean_rps", "stopped_reason",
    "budget", "agents", "shards", "audit_path", "teardown_residue",
    "dropped_samples", "degraded", "verdict",
}


def test_run_result_fields_are_frozen():
    assert RunResult._fields == ("run_id", "run_dir", "summary", "exit_code", "stop_reason")


def test_old_summary_keys_are_declared():
    # 这是契约清单本身；任何删除都应当让此测试失败
    assert "verdict" in OLD_SUMMARY_KEYS and "plan_hash" not in OLD_SUMMARY_KEYS


if __name__ == "__main__":
    sys.exit(run([
        ("run result fields frozen", test_run_result_fields_are_frozen),
        ("old summary keys declared", test_old_summary_keys_are_declared),
    ]))
```

同时把 `OLD_SUMMARY_KEYS` 复制进 `test_exit_codes.py`，在正常 run 后断言 `set(summary) >= OLD_SUMMARY_KEYS`。

- [ ] **Step 2: 写 `tests/mock/test_exit_codes.py`**

按 `test_controller_mock.py` 的 `write_init/ctl` 模式实现以下断言（每个用例独立 init 文件与 out 目录）：

```python
def test_exit_0_normal(): ...
def test_exit_20_missing_ack():      # 不给 --i-own-target
def test_exit_21_bad_schema():       # profiles.test.stages[0].conns = "abc"
def test_exit_22_outside_window():   # window 取 [now+2h, now+2h+1min]
def test_exit_24_agent_start_fail(): # agents[0].python = 不存在的解释器路径
def test_exit_25_resume_missing():   # --resume no-such-run
```

窗口用例在测试开始时用 `time.localtime()` 计算两小时后的一分钟窗口并写进 init，避免与时区/零点冲突。

- [ ] **Step 3: 跑测试确认通过（覆盖矩阵）**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_exit_codes.py
PYTHONIOENCODING=utf-8 "$PY" tests/unit/test_contract.py
```

Expected: 退出码矩阵全部符合（20/21/22/24/25），契约测试 `2/2 通过`。

- [ ] **Step 4: 补残留退出码 4 的机制测试**

在 `tests/mock/test_core_pool.py` 追加：用 `subprocess.Popen([sys.executable, "-c", "import time; time.sleep(60)"])` 造一个假通道对象（`write_line` 抛异常、`proc` 指该进程、`close` 空操作），断言 `pool.stop_all` 返回 `["x"]`；finally 里 kill 该进程。Expected: 通过。

- [ ] **Step 5: 接入 run_all 并提交**

`SUITES` 追加 `("unit", "test_contract.py")`、`("mock", "test_exit_codes.py")`。

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/tests/unit/test_contract.py code/snowy-loadtest/attack/tests/mock/test_exit_codes.py code/snowy-loadtest/attack/tests/mock/test_core_pool.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "test(core): 锁定 summary 旧键与退出码矩阵"
```

---

### Task 6: 场景 schema 与加载器

**Files:**
- Create: `code/snowy-loadtest/attack/lib/scenario_schema.py`
- Create: `code/snowy-loadtest/attack/lib/scenarios.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_scenarios.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.scenario_schema`）：
  - `class ScenarioError(Exception)`：属性 `.fields: list[str]`
  - `validate(data: dict, source: str = "<scenario>") -> list[str]`：返回 warnings；错误抛 `ScenarioError`
- Produces（`lib.scenarios`）：
  - `scenario_dir() -> str`：`ATTACK_SCENARIO_DIR` 优先，否则 `attack/scenarios`
  - `load_all(directory=None) -> dict[str, dict]`
  - `get(name: str, directory=None) -> dict`
  - `resolve(config: dict, options: dict, directory=None) -> (config, options)`：场景合并 + 冲突检查，失败抛 `Refused(fields, 21)`

**合并/冲突规则（必须精确实现）：**
1. `intensity = options.get("intensity") or "quick"`。
2. `options.get("profile")` 与场景同时存在 → `Refused(["scenario: 不能与 --profile 同时使用"], 21)`。
3. intensity 不在 `pack["intensities"]` → `Refused(["intensities.%s: 不存在（可选: ...）" % intensity], 21)`。
4. `pack["judge"]` 不在 `verdict.JUDGES` → `Refused(["judge: 未知判定器 ..."], 21)`；`pack["mode"]` 各分量不在 `registry.MODES` → `Refused(["mode: 未知模式 ..."], 21)`。
5. 深拷贝 config；`config["profiles"][pack["name"]] = {"stages": [...]}`，每个 stage 补 `mode`（stage 自带的优先，否则用 `pack["mode"]`）。
6. `options["profile"] = pack["name"]`；若 `options.get("conns") is not None`，stages 改为单级 `{conns, rps or 0, duration or 60, mode: pack["mode"]}`（沿用「给 conns 即单级」语义），并设 `options["mode"] = options.get("mode") or pack["mode"]`，防止 `build_stages` 把模式回落成默认 `http`。
7. paths：`options["paths"]` 优先；否则 `[options["user_path"]]`（非 `/` 时）+ `pack["paths"]["default"]`，去重保序。
8. health：深合并 `config["health"]` 与 `pack["health"]`；budget：把 `pack["intensities"][intensity].get("budget")` 深合并进 `config["budget"]`。
9. `options["scenario"] = {"name": pack["name"], "intensity": intensity, "judge": pack["judge"]}`。

- [ ] **Step 1: 写失败测试** `tests/unit/test_scenarios.py`

覆盖：加载合法包；合并出 profiles/paths/health/budget；`intensities` 缺失 → Refused 21；unknown judge/mode → Refused 21；scenario+profile → Refused 21；`--conns` 压成单级；包声明 `allow_targets` → schema 拒绝且报字段路径；`--paths` 覆盖默认路径。

测试用 `tempfile.mkdtemp()` 写包文件，目录经 `directory=` 传入，不污染仓库。

- [ ] **Step 2: 跑测试确认失败**（模块不存在）。

- [ ] **Step 3: 实现 `scenario_schema.py` 与 `scenarios.py`**

`scenario_schema.validate` 只允许键：`v,name,title,summary,risk_note,judge,mode,paths,intensities,health,budget,report`；`report` 只允许 `sections,conclusions,advice`；`paths` 只允许 `default`；intensities 结构为 `{name: {budget?, stages:[{conns,rps?,duration?,mode?}]}}`；`v` 必须为 1；`name` 必须与文件名一致（`get/load_all` 负责传 source）。

- [ ] **Step 4: 跑测试确认通过**，然后接入 run_all 并提交。

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/scenario_schema.py code/snowy-loadtest/attack/lib/scenarios.py code/snowy-loadtest/attack/tests/unit/test_scenarios.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(scenario): 场景包 schema 与加载/合并器"
```

---

### Task 7: 四个场景包 + 守门测试

**Files:**
- Create: `code/snowy-loadtest/attack/scenarios/cc-flood.json`
- Create: `code/snowy-loadtest/attack/scenarios/slow-attack.json`
- Create: `code/snowy-loadtest/attack/scenarios/waf-probe.json`
- Create: `code/snowy-loadtest/attack/scenarios/cache-bypass.json`
- Create: `code/snowy-loadtest/attack/tests/fixtures/scenarios/tiny.json`
- Test: `code/snowy-loadtest/attack/tests/mock/test_scenario_packs.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**场景包内容（逐字实现；文案就是产品交付物）：**

`cc-flood.json`：

```json
{
  "v": 1,
  "name": "cc-flood",
  "title": "CC 洪泛防护验证",
  "summary": "用 HTTP 请求洪泛，验证 WAF/限流能否挡住对业务接口的刷量。",
  "risk_note": "会产生持续请求，建议在业务低峰期执行。",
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
  "health": {},
  "report": {
    "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
    "conclusions": {
      "blocked_at_edge": "防护有效：约 {blocked_rate_pct}% 的请求在 WAF/CDN 边缘被挡住，没有进入源站。",
      "reached_origin": "防护缺口：约 {origin_reach_pct}% 的请求直达源站，说明当前 WAF/限流没有拦住这类流量。",
      "target_degraded": "源站已被打出 5xx（{server_err_rate_pct}%），继续加压会扩大故障，已自动停止。",
      "reached_origin_slow": "流量到达源站且响应明显变慢（p95 {p95_ms}ms），继续加压可能让业务不可用。",
      "mixed": "结果混合：部分请求被挡、部分到达源站，建议结合证据段落看状态码分布。",
      "no_traffic": "本次没有产生有效请求，请检查目标是否可达。"
    },
    "advice": {
      "blocked_at_edge": "边缘防护工作正常；如需验证源站本身，可换用缓存绕过场景或提供直连源站地址。",
      "reached_origin": "建议检查 WAF 规则是否覆盖该接口的访问频率维度，并设置按 IP/会话的限流。",
      "target_degraded": "先在低峰期或预发环境复测，并检查应用层连接池与超时配置。",
      "reached_origin_slow": "关注响应时间最长的接口，检查数据库与下游依赖的容量。",
      "mixed": "结合证据段落里的状态码分布定位哪些请求被挡、哪些进入了源站。",
      "no_traffic": "确认网址、端口与网络连通性后重试。"
    }
  }
}
```

`slow-attack.json`：

```json
{
  "v": 1,
  "name": "slow-attack",
  "title": "慢速攻击防护验证",
  "summary": "用慢速连接长期占用服务端连接表，验证超时与并发连接策略。",
  "risk_note": "会建立大量长连接，可能触发目标告警，建议低峰期执行。",
  "judge": "slow",
  "mode": "slowloris",
  "paths": {"default": ["/"]},
  "intensities": {
    "quick":    {"budget": {"max_total_seconds": 180},
                  "stages": [{"conns": 200, "rps": 0, "duration": 30}]},
    "standard": {"budget": {"max_total_seconds": 600},
                  "stages": [{"conns": 1000, "rps": 0, "duration": 120},
                              {"conns": 3000, "rps": 0, "duration": 120}]}
  },
  "health": {},
  "report": {
    "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
    "conclusions": {
      "connections_held": "连接被长期持有：峰值 {peak_conns} 条连接同时挂起，服务端没有立即断开，说明连接超时/上限策略可以再收紧。",
      "target_degraded": "目标在慢速连接下开始返回 5xx（{server_err_rate_pct}%），连接表可能已接近上限。",
      "connection_errors": "大量连接异常（{err_rate_pct}%），目标可能已拒绝新连接或触发保护。",
      "no_traffic": "本次没有建立有效连接，请检查目标是否可达。"
    },
    "advice": {
      "connections_held": "调低 read_timeout/keepalive_timeout，限制单 IP 并发连接数，并在反向代理层设置连接上限。",
      "target_degraded": "检查 nginx worker_connections 与应用连接池，必要时在边缘层做连接限速。",
      "connection_errors": "目标可能已进入保护状态；建议在隔离环境复测以定位触发条件。",
      "no_traffic": "确认网址与端口后重试。"
    }
  }
}
```

`waf-probe.json`：

```json
{
  "v": 1,
  "name": "waf-probe",
  "title": "WAF / 挑战页探测",
  "summary": "用带随机特征的请求探测 WAF 是否会拦截或下发挑战页，确认防护是否真正生效。",
  "risk_note": "请求量中等，主要用于观测防护行为。",
  "judge": "waf",
  "mode": "http",
  "paths": {"default": ["/", "/index.html"]},
  "intensities": {
    "quick":    {"budget": {"max_requests": 20000, "max_total_seconds": 180},
                  "stages": [{"conns": 50, "rps": 200, "duration": 30}]},
    "standard": {"budget": {"max_requests": 100000, "max_total_seconds": 600},
                  "stages": [{"conns": 200, "rps": 2000, "duration": 60}]}
  },
  "health": {"abort_challenge_rate_pct": 100},
  "report": {
    "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
    "conclusions": {
      "waf_challenge": "WAF 在工作：{challenge_rate_pct}% 的请求命中挑战页/验证页，流量被停在边缘。",
      "blocked_at_edge": "WAF 直接拦截：{blocked_rate_pct}% 的请求被 403/429 挡住，没有进入源站。",
      "no_waf_detected": "未发现 WAF 拦截迹象：{origin_reach_pct}% 的请求直达源站。如果此前以为有防护，这里就是缺口。",
      "mixed": "防护行为混合：部分请求被挡、部分到达源站，建议查看证据段落里的状态码分布。",
      "no_traffic": "本次没有产生有效请求，请检查目标是否可达。"
    },
    "advice": {
      "waf_challenge": "挑战页较多说明防护在工作；可评估挑战策略是否误伤真实用户。",
      "blocked_at_edge": "拦截策略生效；建议确认放行规则与误报率。",
      "no_waf_detected": "建议启用 WAF 的 CC/访问频率规则，或确认流量是否绕过了 CDN 直连源站。",
      "mixed": "结合状态码分布确认哪些路径被防护覆盖、哪些没有。",
      "no_traffic": "确认网址、端口与网络连通性后重试。"
    }
  }
}
```

`cache-bypass.json`：

```json
{
  "v": 1,
  "name": "cache-bypass",
  "title": "缓存绕过回源验证",
  "summary": "用随机 query 与请求特征绕过 CDN 缓存，验证请求是否能直达源站。",
  "risk_note": "请求会强制回源，可能增加源站负载。",
  "judge": "cache",
  "mode": "cachebypass",
  "paths": {"default": ["/", "/index.html"]},
  "intensities": {
    "quick":    {"budget": {"max_requests": 20000, "max_total_seconds": 180},
                  "stages": [{"conns": 50, "rps": 200, "duration": 30}]},
    "standard": {"budget": {"max_requests": 100000, "max_total_seconds": 600},
                  "stages": [{"conns": 200, "rps": 2000, "duration": 60}]}
  },
  "health": {},
  "report": {
    "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
    "conclusions": {
      "cache_bypassable": "缓存可以被绕过：{origin_reach_pct}% 的请求直达源站，CDN 缓存没有挡住随机化的回源请求。",
      "blocked_at_edge": "边缘层挡住了大部分请求：{blocked_rate_pct}% 被 403/429 拦截，没有回源。",
      "mixed": "结果混合：部分请求回源、部分被挡，建议查看证据段落里的状态码分布。",
      "no_traffic": "本次没有产生有效请求，请检查目标是否可达。"
    },
    "advice": {
      "cache_bypassable": "源站需要自带限流与缓存策略，不能只依赖 CDN；建议核对源站的访问频率与回源保护。",
      "blocked_at_edge": "边缘防护有效；可继续评估正常用户的误伤率。",
      "mixed": "结合状态码分布确认哪些路径被缓存保护、哪些直达源站。",
      "no_traffic": "确认网址、端口与网络连通性后重试。"
    }
  }
}
```

`tests/fixtures/scenarios/tiny.json`（测试专用，1 秒跑完）：

```json
{
  "v": 1,
  "name": "tiny",
  "title": "测试场景",
  "summary": "供 CLI/E2E 测试使用的 1 秒场景。",
  "risk_note": "仅测试。",
  "judge": "standard",
  "mode": "http",
  "paths": {"default": ["/"]},
  "intensities": {
    "quick":    {"budget": {"max_requests": 50, "max_total_seconds": 30},
                  "stages": [{"conns": 2, "rps": 10, "duration": 1}]},
    "standard": {"budget": {"max_requests": 200, "max_total_seconds": 60},
                  "stages": [{"conns": 4, "rps": 20, "duration": 2}]}
  },
  "health": {},
  "report": {
    "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
    "conclusions": {"no_traffic": "没有流量。", "blocked_at_edge": "被挡住。", "reached_origin": "到达源站。",
                    "target_degraded": "目标报错。", "reached_origin_slow": "目标变慢。", "mixed": "结果混合。"},
    "advice": {}
  }
}
```

**测试 `tests/mock/test_scenario_packs.py`：**

```python
EXPECTED = {
    "standard": {"no_traffic", "blocked_at_edge", "target_degraded",
                  "reached_origin_slow", "reached_origin", "mixed"},
    "slow": {"no_traffic", "connections_held", "target_degraded", "connection_errors"},
    "waf": {"no_traffic", "waf_challenge", "blocked_at_edge", "no_waf_detected", "mixed"},
    "cache": {"no_traffic", "cache_bypassable", "blocked_at_edge", "mixed"},
}
```

对每个 `scenarios/*.json`：`validate` 无错；`pack["report"]["conclusions"]` 的键 ⊇ `EXPECTED[pack["judge"]]`；`resolve` 后 `build_plan` 能产出 stages；`registry.MODES` 包含 mode 的每个分量；`verdict.names()` 包含 judge。

- [ ] **Step 1: 写包文件与测试**
- [ ] **Step 2: 跑测试（先确认守卫能报告缺口，再补包内容）**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/mock/test_scenario_packs.py
```

Expected: `5/5 通过`（4 个真实包 + tiny fixture）。

- [ ] **Step 3: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/scenarios code/snowy-loadtest/attack/tests/fixtures code/snowy-loadtest/attack/tests/mock/test_scenario_packs.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(scenario): 首批四个体检场景包与守门测试"
```

---

### Task 8: CLI 场景入口与身份入账

**Files:**
- Modify: `code/snowy-loadtest/attack/controller.py`
- Modify: `code/snowy-loadtest/attack/lib/plan.py`
- Modify: `code/snowy-loadtest/attack/lib/audit.py`
- Modify: `code/snowy-loadtest/attack/lib/core/run.py`
- Test: `code/snowy-loadtest/attack/tests/mock/test_scenario_cli.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- controller 新参数：`--scenario NAME`、`--intensity TEXT`（不设 argparse choices，非法值由 `scenarios.resolve` 报 21）、`--html-report`（Task 11 使用，本任务先解析并透传）。
- `plan.build_plan`：当 `overrides.get("scenario")` 存在时写入 `plan["scenario"]`；当 `overrides.get("consent")` 存在时写入 `plan["consent"]`，并把 `"consent"` 加入 `VOLATILE_PLAN_KEYS`（不参与 hash）。
- `audit.run_start` 追加 `scenario=plan.get("scenario")`、`consent=plan.get("consent")`。
- `core.run` 在有场景时把 `summary["scenario"] = plan["scenario"]`。
- controller 规则：`--intensity` 无 `--scenario` → `Refused(["intensity: 需要同时给 --scenario"], 21)`；`--scenario` 交给 `scenarios.resolve(config, options)` 处理。

- [ ] **Step 1: 写失败测试** `tests/mock/test_scenario_cli.py`

测试环境：`ATTACK_SCENARIO_DIR=tests/fixtures/scenarios`（env 传给子进程），mock target，`--out` 用独立目录。

```python
def test_scenario_run_end_to_end():     # --scenario tiny --intensity quick → exit 0
    # summary["scenario"] == {"name": "tiny", "intensity": "quick", "judge": "standard"}
    # audit.jsonl 的 run_start 行含 scenario 块
def test_intensity_without_scenario_is_refused():   # exit 21，stderr 含 intensity
def test_scenario_with_profile_is_refused():        # exit 21
def test_scenario_with_conns_collapses_to_one_stage():
    # --scenario tiny --conns 4 --duration 1 → stages_run == 1 且 plan.stages[0].conns == 4
def test_unknown_scenario_is_refused():             # exit 21，信息含名字
```

- [ ] **Step 2: 跑测试确认失败**（参数未知 → argparse 退出码 2，不是 21）。

- [ ] **Step 3: 实现参数与入账**

按 Interfaces 修改四个文件；controller 在 `execute_run` 前调用 `scenarios.resolve`（或由核心统一调用，二选一但只能一处；本计划选 controller 调用，wizard 也直接调用，核心保持「只认最终 plan」）。

- [ ] **Step 4: 跑测试确认通过**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/mock/test_scenario_cli.py
```

Expected: `5/5 通过`；同时 `tests/mock/test_cli_mock.py`、`test_controller_mock.py` 通过数不变。

- [ ] **Step 5: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/controller.py code/snowy-loadtest/attack/lib/plan.py code/snowy-loadtest/attack/lib/audit.py code/snowy-loadtest/attack/lib/core/run.py code/snowy-loadtest/attack/tests/mock/test_scenario_cli.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(cli): --scenario/--intensity 与场景身份入账"
```

---

### Task 9: HTML 报告

**Files:**
- Create: `code/snowy-loadtest/attack/lib/report.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_report.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.report`）：
  - `SECTIONS: dict[str, callable]`；`section(name) -> decorator`；`section` 函数签名为 `fn(ctx: dict) -> str`（返回 HTML 片段）
  - `build_context(run_dir: str, scenario: dict|None) -> dict`：读 `summary.json`、`stage-*/summary.json`、`samples.jsonl`
  - `generate_report(run_dir: str, scenario: dict|None = None, out_path: str|None = None) -> str`：写 `<run_dir>/report.html`，返回绝对路径
  - 内置段落：`conclusion / metrics / curve / evidence / advice / appendix`
  - 文案占位符白名单：`blocked_rate_pct, challenge_rate_pct, origin_reach_pct, server_err_rate_pct, err_rate_pct, peak_conns, p95_ms, ok_total, requests_total`；未知占位符原样保留并向 stderr 打 `[report] WARN 未知占位符 ...`

**渲染规则：**
- 自包含 HTML：`<!doctype html><html lang="zh-CN"><head><meta charset="utf-8">...<style>内联...</style>`；不得出现任何 `href="http` / `src="http`。
- 所有动态文本先 `html.escape`，占位符替换在转义后做（占位符本身只来自白名单）。
- `curve`：把 samples 按秒画两条 inline SVG polyline（ok 计数、blocked 计数）；无样本输出 `<p>本次未采集到逐秒数据。</p>`。
- 缺 `stage-*/summary.json` 或字段缺失时，对应段落显示「本次未采集到」，不得抛异常。
- 无场景时使用模块级 `GENERIC_CONCLUSIONS`（verdict → 通用中文结论）。

- [ ] **Step 1: 写失败测试** `tests/unit/test_report.py`

测试自己构造 fixture 目录（`tempfile.mkdtemp()`），写入：

```python
summary = {"run_id": "t1", "plan": {"target": {"host": "x.invalid", "port": 443},
          "paths": ["/ok", "/<img src=x onerror=alert(1)>"], "plan_hash": "sha256:abc"},
          "ok_total": 90, "err_total": 1, "requests_total": 100, "blocked_total": 10,
          "challenge_total": 0, "server_err_total": 0, "client_err_total": 0,
          "blocked_rate_pct": 10.0, "challenge_rate_pct": 0.0, "origin_reach_pct": 90.0,
          "server_err_rate_pct": 0.0, "err_rate_pct": 1.0, "p95_ms": 5, "peak_conns": 10,
          "verdict": "reached_origin", "stopped_reason": None, "budget": {}, "agents": ["local"],
          "stages": [], "status_counts": {"200": 90}, "audit_path": "audit.jsonl"}
```

断言：
- `generate_report` 返回路径存在，HTML 含 `<html` 与 `lang="zh-CN"`。
- 含转义后的 `&lt;img`，不含原始 `<img src=x`。
- 不含 `href="http` / `src="http`。
- 场景文案占位符被替换（`{ok_total}` → `90`）。
- 只有 summary、无 stage 目录时也能生成，且含「本次未采集到」。

- [ ] **Step 2: 跑测试确认失败**。

- [ ] **Step 3: 实现 `lib/report.py`**（≤500 行；超了把段落拆到 `lib/report_sections.py`）。

- [ ] **Step 4: 跑测试确认通过**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/unit/test_report.py
```

Expected: `6/6 通过`。

- [ ] **Step 5: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/report.py code/snowy-loadtest/attack/tests/unit/test_report.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(report): 自包含 HTML 体检报告（含中断数据降级与转义）"
```

---

### Task 10: 向导

**Files:**
- Create: `code/snowy-loadtest/attack/lib/wizard.py`
- Test: `code/snowy-loadtest/attack/tests/unit/test_wizard.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.wizard`）：
  - `parse_url(text: str) -> dict|None`：返回 `{scheme, host, port, path}` 或 `None`
  - `run_wizard(config: dict, input_fn=input, print_fn=print, directory=None) -> dict|None`
  - 返回的 options 键：`target, allow, ack, scenario, intensity, user_path, consent`
- **流程（固定）**：网址 → 归属确认 → 场景菜单 → 力度菜单 → 汇总确认。
  - URL 解析：去首尾空白；无 scheme 补 `https://`；只接受 `http/https`；host 转小写；无端口按 scheme 取 443/80；path 为空取 `/`。
  - 归属确认：要求输入与 URL host 相同（不区分大小写）**或**输入精确短语 `我确认已获授权`；不匹配重问。
  - 场景菜单：`scenarios.load_all(directory)` 按 name 排序，数字选择；输入 `q` 取消（返回 `None`）。
  - 力度菜单：该场景 `intensities` 的键排序（`quick` 在前），数字选择。
  - 汇总确认：输入 `yes`/`y`/`是` 继续；其它输入取消，返回 `None`。
  - `options["allow"] = [host, "%s:%d" % (host, port)]`；`options["ack"] = True`；`options["consent"] = 用户输入原文`；`options["target"] = "scheme://host:port" + (path 非 "/" 时拼 path)`。

- [ ] **Step 1: 写失败测试** `tests/unit/test_wizard.py`

用队列注入输入：

```python
def feed(*lines):
    it = iter(list(lines))
    return lambda prompt="": next(it)

def test_parse_url_variants():
    assert wizard.parse_url("https://Example.COM")["host"] == "example.com"
    assert wizard.parse_url("example.com")["scheme"] == "https"
    assert wizard.parse_url("http://x:8080/a?b=1")["path"] == "/a?b=1"
    assert wizard.parse_url("  ") is None
    assert wizard.parse_url("ftp://x") is None

def test_consent_retry_then_run(tmpdir_pack):
    answers = feed("http://mock-target.invalid:8443", "wrong", "mock-target.invalid",
                   "1", "1", "yes")
    opts = wizard.run_wizard({}, input_fn=answers, print_fn=lambda *a, **k: None,
                             directory=tmpdir_pack)
    assert opts["scenario"] == "tiny" and opts["intensity"] == "quick"
    assert opts["ack"] is True and opts["consent"] == "mock-target.invalid"
    assert "mock-target.invalid:8443" in opts["allow"]

def test_cancel_returns_none(tmpdir_pack):
    answers = feed("http://mock-target.invalid:8443", "mock-target.invalid", "q")
    assert wizard.run_wizard({}, input_fn=answers, print_fn=lambda *a, **k: None,
                             directory=tmpdir_pack) is None
```

`tmpdir_pack` 用 fixture：拷贝 `tests/fixtures/scenarios/tiny.json` 到临时目录。

- [ ] **Step 2: 跑测试确认失败**。

- [ ] **Step 3: 实现 `lib/wizard.py`**（≤500 行；中文提示，不含 emoji）。

- [ ] **Step 4: 跑测试确认通过**，接入 run_all。

Expected: `3/3 通过`（每个用例内可再细分断言）。

- [ ] **Step 5: 提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/wizard.py code/snowy-loadtest/attack/tests/unit/test_wizard.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(wizard): 向导流程（URL 归一化/归属确认/场景与力度选择）"
```

---

### Task 11: 产品入口 start.py + Windows 双击 + controller 报告开关

**Files:**
- Create: `code/snowy-loadtest/attack/start.py`
- Create: `code/snowy-loadtest/attack/start-attack.cmd`
- Modify: `code/snowy-loadtest/attack/controller.py`（`--html-report`）
- Test: `code/snowy-loadtest/attack/tests/mock/test_e2e_wizard.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- `start.py` 参数：`--init`（默认 `conf/init.json`）、`--scenario-dir`（透传给 wizard）、`--no-open`（测试用，不打开浏览器）、`--out`（可选）。
- `start.py` 行为：加载配置 → `plugins.load_all()`（Task 13 前可先留空调用）→ `wizard.run_wizard` → 取消则退出 0 → `scenarios.resolve` → `execute_run` → `report.generate_report(result.run_dir, pack)` → 非 `--no-open` 时 `webbrowser.open` → 打印报告绝对路径。异常按退出码映射，错误信息中文。
- controller `--html-report`：run 成功后加载对应场景包（无场景则 `None`），生成 `report.html`，打印 `[report] <绝对路径>`。

- [ ] **Step 1: 写失败测试** `tests/mock/test_e2e_wizard.py`

```python
ENV = dict(os.environ, ATTACK_MOCK="1", PYTHONIOENCODING="utf-8",
           ATTACK_SCENARIO_DIR=os.path.join(ATTACK, "tests", "fixtures", "scenarios"))
ANSWERS = "http://mock-target.invalid:8443\nmock-target.invalid\n1\n1\nyes\n"
proc = subprocess.run([PY, START, "--no-open"], input=ANSWERS, capture_output=True,
                      text=True, encoding="utf-8", env=ENV, timeout=120)
assert proc.returncode == 0, proc.stdout + proc.stderr
# 定位报告：start.py 在 stdout 打印 [report] <path>；按行解析
# 断言 report.html 存在、含 "测试场景"、summary["scenario"]["name"] == "tiny"
# 断言 audit.jsonl 的 run_start 行 consent == "mock-target.invalid"
```

追加 GBK 用例：同一流程用 `PYTHONIOENCODING=gbk`、`capture_output=True`（不 text 解码），断言 `returncode == 0` 且 stderr 字节中不含 `b"UnicodeEncodeError"`。

追加通用报告用例：用 `test_controller_mock.write_init` 的配置跑 `controller.py --html-report --profile test --i-own-target`，断言 `out/report.html` 存在且含通用结论段落（如 `id="conclusion"`）。

- [ ] **Step 2: 跑测试确认失败**（start.py 不存在）。

- [ ] **Step 3: 实现 `start.py`、`start-attack.cmd` 与 controller 开关**

`start-attack.cmd` 内容：

```bat
@echo off
set PYTHONIOENCODING=utf-8
"%~dp0py.cmd" "%~dp0start.py" %*
```

（`py.cmd` 已存在；若它不接受额外参数，改为直接调用探测到的解释器，保持不硬编码路径。）

- [ ] **Step 4: 跑测试确认通过**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/mock/test_e2e_wizard.py
```

Expected: `3/3 通过`（正常、GBK、通用报告）。

- [ ] **Step 5: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/start.py code/snowy-loadtest/attack/start-attack.cmd code/snowy-loadtest/attack/controller.py code/snowy-loadtest/attack/tests/mock/test_e2e_wizard.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(start): 向导入口 + Windows 双击 + --html-report"
```

---

### Task 12: 插件加载器

**Files:**
- Create: `code/snowy-loadtest/attack/lib/plugins.py`
- Create: `code/snowy-loadtest/attack/plugins/modes/.gitkeep`
- Create: `code/snowy-loadtest/attack/plugins/judges/.gitkeep`
- Create: `code/snowy-loadtest/attack/plugins/reports/.gitkeep`
- Test: `code/snowy-loadtest/attack/tests/unit/test_plugins.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:**
- Produces（`lib.plugins`）：
  - `plugin_dir() -> str`：`ATTACK_PLUGIN_DIR` 优先，否则 `attack/plugins`
  - `load_all(root: str|None = None) -> dict`：返回 `{"modes": [...names], "judges": [...names], "reports": [...names], "errors": [(path, message)]}`
- **加载规则**：扫描 `root/modes/*.py`、`root/judges/*.py`、`root/reports/*.py`（按文件名排序）；用 `importlib.util.spec_from_file_location` + 唯一模块名导入；`_loaded` 集合保证幂等；单文件异常 → stderr `[plugins] 加载失败 <path>: <exc>` 并继续，计入 `errors`。
- 插件契约：mode 用 `lib.registry.register`；judge 用 `lib.verdict.judge`；report 段落用 `lib.report.section`。

- [ ] **Step 1: 写失败测试** `tests/unit/test_plugins.py`

```python
GOOD_MODE = '''
from lib import registry
@registry.register("test-echo", params=())
async def _run(ctx, wid):
    return None
'''
BAD = 'import definitely_not_a_module\n'
DUP = '''
from lib import registry
@registry.register("http", params=())
async def _run(ctx, wid):
    return None
'''
```

断言：`load_all(tmp)` 返回的 `modes` 含 `"test-echo"`；`errors` 含坏文件路径；`registry.MODES["http"]` 仍是内置实现（未被覆盖）；stderr 含 `[plugins] 加载失败`。测试结束从 `registry.MODES` 删除 `"test-echo"`。

- [ ] **Step 2: 跑测试确认失败**。

- [ ] **Step 3: 实现 `lib/plugins.py` 与三个 `.gitkeep`。**

- [ ] **Step 4: 跑测试确认通过**，接入 run_all 并提交。

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/lib/plugins.py code/snowy-loadtest/attack/plugins code/snowy-loadtest/attack/tests/unit/test_plugins.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(plugins): 插件加载器（modes/judges/reports）"
```

---

### Task 13: 加载点 + bootstrap 清单 + 扩展契约文档

**Files:**
- Modify: `code/snowy-loadtest/attack/controller.py`（启动时 `plugins.load_all()`）
- Modify: `code/snowy-loadtest/attack/start.py`（同上）
- Modify: `code/snowy-loadtest/attack/agent.py`（`main()` 入口加载，含 `--shard-lease` 路径）
- Modify: `code/snowy-loadtest/attack/runner.py`（`--list-modes` 前加载）
- Modify: `code/snowy-loadtest/attack/bootstrap.py`（REQUIRED_FILES 追加 `scenarios`、`plugins/modes`、`plugins/judges`、`plugins/reports`）
- Create: `code/snowy-loadtest/docs/attack-extending.md`
- Test: `code/snowy-loadtest/attack/tests/mock/test_plugin_runtime.py`
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:** 无新 API；加载点与分发语义落地。

- [ ] **Step 1: 写失败测试** `tests/mock/test_plugin_runtime.py`

```python
# 临时插件目录写入一个模式插件 test-echo
# 1) subprocess 跑 runner.py --list-modes（env ATTACK_PLUGIN_DIR=临时目录）
#    断言 JSON 里出现 "test-echo"
# 2) subprocess 跑 bootstrap.py --init conf/init.json，断言 REQUIRED_FILES 含 "scenarios"
#    （直接导入 bootstrap 断言列表更稳；二选一）
```

agent 侧加载点验证：用 `pool.launch` 拉起 agent（env 指向临时插件目录），发一条 `lease`（target=mock host、mode=`test-echo`、conns=1、rps=0、duration=1、ack=`safety.ACK_TOKEN`），断言收到 `ack accepted=True`，随后 `stop_all`。Expected: 通过。

- [ ] **Step 2: 跑测试确认失败**（`--list-modes` 不含插件模式）。

- [ ] **Step 3: 加加载点与 bootstrap 清单**

每个入口都在 `mocknet.maybe_install_from_env()` 之后、使用 registry/verdict 之前调用 `plugins.load_all()`；`agent.main` 的调用要覆盖 `args.shard_lease` 分支。

- [ ] **Step 4: 写 `docs/attack-extending.md`**

内容必须包含：三类扩展点各自的目录、契约签名、最小模板、失败行为、验收命令（`tests/run_all.py` 中对应的守门套件）；场景包 schema 的键清单与 `--scenario/--intensity` 用法；明确「插件等同源码、只从固定目录加载」。

- [ ] **Step 5: 跑测试确认通过**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "C:/Users/wuyan/.conda/envs/picproject/python.exe" tests/mock/test_plugin_runtime.py
```

Expected: `3/3 通过`。

- [ ] **Step 6: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/controller.py code/snowy-loadtest/attack/start.py code/snowy-loadtest/attack/agent.py code/snowy-loadtest/attack/runner.py code/snowy-loadtest/attack/bootstrap.py code/snowy-loadtest/docs/attack-extending.md code/snowy-loadtest/attack/tests/mock/test_plugin_runtime.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "feat(plugins): 接入 controller/agent/向导/list-modes 加载点与扩展文档"
```

---

### Task 14: 稳定性清扫（静默异常与坏数据）

**Files:**
- Modify: `code/snowy-loadtest/attack/analyze.py`
- Modify: `code/snowy-loadtest/attack/agent.py`
- Modify: `code/snowy-loadtest/attack/lib/core/pool.py`（若 `stop_all` 写失败尚未记录）
- Test: `code/snowy-loadtest/attack/tests/unit/test_analyze.py`
- Modify: `code/snowy-loadtest/attack/tests/mock/test_core_pool.py`（补 stop 失败日志断言）
- Modify: `code/snowy-loadtest/attack/tests/run_all.py`

**Interfaces:** 无新 API；日志格式固定为 `[模块] 描述: 原因`。

- [ ] **Step 1: 写 `tests/unit/test_analyze.py`**

```python
# 写 samples.jsonl：第一行合法 JSON，第二行 "{bad json"
# 调用 analyze.summarize_run(dir)，断言不抛异常、返回 dict
# 用 contextlib.redirect_stderr 捕获，断言含 "[analyze]" 与 "第 2 行"
```

- [ ] **Step 2: 写 agent 探针日志测试**

在 `tests/mock/test_core_pool.py` 或新用例里，用 `unittest.mock.patch("builtins.open", side_effect=OSError("boom"))` 与 `patch("os.listdir", side_effect=OSError("boom"))` 调 `agent.proc_stats()` 两次；捕获 stderr，断言 `读取 /proc 失败` 只出现一次。

- [ ] **Step 3: 实现日志**

- `analyze.load_samples`：坏行跳过并打印 `[analyze] 跳过坏行 <path>:第 N 行: <exc>`。
- `agent.proc_stats/fd_limit`：模块级集合记录已告警项，首次失败打印 `[agent] 读取 /proc 失败（<exc>），资源看护降级`（fd_limit 同理）。
- `pool.stop_all`：写 stop 失败打印 `[core] 向 agent <id> 发送 stop 失败: <exc>`；关闭失败同理。全仓库搜索 `except ...: pass`，把本轮涉及文件的残留点改成“记录后继续”。

- [ ] **Step 4: 跑测试确认通过 + 扫描检查**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PYTHONIOENCODING=utf-8 "$PY" tests/unit/test_analyze.py
ATTACK_MOCK=1 PYTHONIOENCODING=utf-8 "$PY" tests/mock/test_core_pool.py
grep -rn "except .*: *$" lib/core agent.py analyze.py controller.py | head -20
```

Expected: 两个套件通过；grep 结果逐条人工核对（要么有日志，要么是 `except ImportError` 之类的显式分支）。

- [ ] **Step 5: 接入 run_all 并提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/analyze.py code/snowy-loadtest/attack/agent.py code/snowy-loadtest/attack/lib/core/pool.py code/snowy-loadtest/attack/tests/unit/test_analyze.py code/snowy-loadtest/attack/tests/mock/test_core_pool.py code/snowy-loadtest/attack/tests/run_all.py
git commit -m "fix(stability): 坏数据与探针失败不再静默，统一记录"
```

---

### Task 15: 文档更新与全量回归

**Files:**
- Modify: `code/snowy-loadtest/attack/README.md`
- Modify: `code/snowy-loadtest/attack/ATTACK_PROJECT.md`
- Modify: `code/snowy-loadtest/attack/ENVIRONMENT.md`（如无新依赖只需一句「无新增依赖」）

**内容要求：**
- README「快速开始」最前面加向导：`python3 start.py`（Windows 双击 `start-attack.cmd`），再列专家 CLI。
- README/ATTACK_PROJECT 的目录结构加入 `lib/core/`、`scenarios/`、`plugins/`、`start.py`、`report.html`。
- 命令表加 `--scenario / --intensity / --html-report` 与冲突矩阵（引用设计文档 §8.4）。
- 报告章节说明：`report.html` 位置、内容、无场景时的通用报告、`{metric}` 占位符。
- 安全边界一句：本地工具的归属确认 + 审计，不做线上归属验证。

- [ ] **Step 1: 更新文档**
- [ ] **Step 2: 全量回归**

```bash
cd D:/mydoc/workskill/code/snowy-loadtest/attack
PY="C:/Users/wuyan/.conda/envs/picproject/python.exe"
PYTHONIOENCODING=utf-8 "$PY" tests/run_all.py
PYTHONIOENCODING=utf-8 "$PY" tests/selftest.py
PYTHONIOENCODING=utf-8 "$PY" bootstrap.py --init conf/init.json
```

Expected: run_all 全绿（含全部新增套件）；selftest 与基线相同的通过数；bootstrap 报告文件齐全（含新增目录）。

- [ ] **Step 3: 提交**

```bash
cd D:/mydoc/workskill
git add code/snowy-loadtest/attack/README.md code/snowy-loadtest/attack/ATTACK_PROJECT.md code/snowy-loadtest/attack/ENVIRONMENT.md
git commit -m "docs: 产品化向导/场景/插件/报告说明与全量回归结果"
```

---

## 计划自检记录

- **Spec 覆盖**：§7 核心层 → Task 1–5；§8 场景层 → Task 6–8；§9 接口层 → Task 9–11；§10 扩展点 → Task 12–13；§11 稳定性 → Task 5、14；§12 测试计划 → 各任务内落地；§13 实施顺序一致；§15 文档 → Task 15。
- **Review Focus 对应**：URL（Task 10）、部分数据（Task 9）、转义/外链（Task 9）、冲突矩阵（Task 8）、GBK（Task 11）。
- **接口一致性**：`execute_run/preview_plan`（Task 4）、`RunResult/Reporter/Refused`（Task 1）、`verdict.evaluate/get/names`（Task 2）、`scenarios.resolve/get/load_all`（Task 6）、`report.generate_report/section`（Task 9）、`wizard.parse_url/run_wizard`（Task 10）、`plugins.load_all/plugin_dir`（Task 12）贯穿引用，无重命名。
- **已知例外**：退出码 4 只能通过 `pool.stop_all` 机制测试覆盖，完整 controller 路径需要真实残留进程，测试里以子进程模拟（Task 5 Step 4）。