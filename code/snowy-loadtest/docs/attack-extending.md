# attack 扩展契约（场景 / 模式 / 判定器 / 报告段落）

> 面向：需要在 attack 上持续加功能的人。
> 原则：**加功能只加文件，不改核心**。本文列出四个扩展点的目录、契约、失败行为与验收命令。
> 相关设计：`docs/superpowers/specs/2026-12-07-attack-productization-design.md`

## 0. 总览

| 扩展点 | 位置 | 类型 | 失败行为 |
|---|---|---|---|
| 场景包 | `attack/scenarios/*.json` | 数据 | 启动前拒绝（退出码 21） |
| 攻击模式 | `attack/plugins/modes/*.py` | 代码 | stderr 记录并跳过该文件 |
| 判定器 | `attack/plugins/judges/*.py` | 代码 | 同上 |
| 报告段落 | `attack/plugins/reports/*.py` | 代码 | 渲染该段时降级为「本节生成失败」 |

目录可用环境变量覆盖（测试/运维）：
- `ATTACK_SCENARIO_DIR` → 场景包目录
- `ATTACK_PLUGIN_DIR` → 插件根目录（其下仍是 `modes/ judges/ reports/`）

插件只从固定目录加载，**插件等同源码**：只放你信任的代码。

## 1. 场景包（数据，无需 Python）

最小示例（`attack/scenarios/demo.json`，文件名必须等于 `name`）：

```json
{
  "v": 1,
  "name": "demo",
  "title": "演示场景",
  "summary": "一句话说明这个体检做什么。",
  "risk_note": "执行风险与建议时段。",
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
      "blocked_at_edge": "防护有效：{blocked_rate_pct}% 的请求被挡住。",
      "reached_origin": "流量直达源站（{origin_reach_pct}%）。"
    },
    "advice": {"blocked_at_edge": "边缘防护正常。"}
  }
}
```

规则：
- 允许键只有：`v, name, title, summary, risk_note, judge, mode, paths, intensities, health, budget, report`；`report` 只允许 `sections/conclusions/advice`；`paths` 只允许 `default`。
- **不允许**声明 `allow_targets / limits / agents / target`——白名单与硬顶只来自配置和命令。
- `conclusions` 必须覆盖该 `judge` 会返回的全部 verdict 字符串（见 §3），否则守门测试失败。
- `{metric}` 占位符白名单：`blocked_rate_pct, challenge_rate_pct, origin_reach_pct, server_err_rate_pct, err_rate_pct, peak_conns, p95_ms, ok_total, requests_total`；未知占位符保留原样并打 WARN。
- 用法：`python3 start.py`（向导）或 `python3 controller.py --scenario demo --intensity quick --i-own-target`。

验收：`python3 tests/mock/test_scenario_packs.py`（自动遍历 `scenarios/*.json`）。

## 2. 攻击模式（`plugins/modes/*.py`）

```python
from lib import registry

@registry.register("my-mode", params=("paths",), slow=False)
async def run(ctx, wid):
    # ctx.stop 是 asyncio.Event；每个协程一条“连接”
    ...
```

- 签名固定：`async def run(ctx, wid)`；`ctx` 见 `lib/engine.py` 的 `Ctx`（target/paths/stop/stats...）。
- 注册名重复会抛 `ValueError`，加载器记录后跳过该文件，不覆盖内置模式。
- 加载点：controller / start.py / agent 入口（含分片子进程）/ `runner.py --list-modes`。
- 远端分发：`plugins/` 在 `attack/` 内，`run-attack.sh push` 整目录打包，每台 agent 看到同一份插件。

验收：`python3 tests/mock/test_plugin_runtime.py`。

## 3. 判定器（`plugins/judges/*.py`）

```python
from lib import verdict

@verdict.judge("my-judge")
def judge(metrics):
    # metrics 键：requests/ok/server_err/blocked/challenge/client_err/
    #           challenge_rate_pct/blocked_rate_pct/origin_reach_pct/
    #           err_rate_pct/server_err_rate_pct/p95_ms/peak_conns/slow_ms
    if metrics.get("origin_reach_pct", 0) >= 80:
        return "my_verdict"
    return "mixed"
```

场景包用 `"judge": "my-judge"` 引用；未知名在启动前拒绝（21）。

内置判定器：`standard / slow / waf / cache`（见 `lib/verdict.py`）。新增判定器必须同步更新使用它的场景包的 `conclusions` 键集合。

验收：`python3 tests/unit/test_verdict.py` + `python3 tests/mock/test_scenario_packs.py`。

## 4. 报告段落（`plugins/reports/*.py`）

```python
from lib import report

@report.section("my-section")
def render(ctx):
    return "<p>自定义段落</p>"
```

- `ctx` 由 `report.build_context(run_dir, scenario)` 构造（summary/stages/samples/metrics 等）。
- 返回 HTML 片段；**动态文本必须 `html.escape`**，不得引入外链。
- 场景包在 `report.sections` 里按名字引用；未知名 WARN 后跳过；单段抛异常只降级该段为「本节生成失败」。

验收：`python3 tests/unit/test_report.py`。

## 5. 提交前检查

```bash
cd attack
python3 tests/run_all.py            # 全部套件（unit + mock + selftest）
python3 tests/run_all.py unit mock  # 只跑 unit/mock
```

新增场景包/插件后，守门测试会自动发现它们；如果报「EXPECTED 缺 judge」，把该判定器的完整 verdict 集合补进 `tests/mock/test_scenario_packs.py` 的 `EXPECTED`。
