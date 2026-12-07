#!/usr/bin/env python3
"""attack/lib/core/__init__.py — 核心 API：运行结果、异常、事件上报。

退出码口径（controller / cli 共用，Task 5 落实退出码矩阵）：
  20  未授权（预检拒绝：安全策略 / 未 bootstrapped）
  21  配置错误（plan / schema 校验失败）
  22  攻击窗口拒绝（不在允许的时间窗口内）
  24  agent 启动失败（AgentStartError）
  25  续跑失败（ResumeError：WAL / checkpoint 不可用）

Refused 只用 20/21/22；24/25 分别由 AgentStartError / ResumeError 承载。
"""
from typing import List, NamedTuple, Optional


class RunResult(NamedTuple):
    """一次运行的最终结果；字段顺序是对外契约（报告与测试依赖）。"""

    run_id: str
    run_dir: str
    summary: dict
    exit_code: int
    stop_reason: Optional[str]


class Refused(Exception):
    """预检拒绝：逐条原因 + 退出码，供 CLI 直接映射为退出码与中文文案。"""

    def __init__(self, fields: List[str], code: int) -> None:
        self.fields = list(fields)
        self.code = int(code)
        super(Refused, self).__init__("; ".join(self.fields))


class AgentStartError(Exception):
    """agent（worker 进程）启动失败。"""


class ResumeError(Exception):
    """续跑所需状态（WAL / checkpoint）不存在或已结束。"""


class Reporter(object):
    """事件上报基类：子类覆盖 event() 把事件送到终端 / JSONL / WebSocket。"""

    def event(self, kind: str, payload: dict) -> None:
        raise NotImplementedError


class NullReporter(Reporter):
    """忽略所有事件（默认 reporter 与测试替身）。"""

    def event(self, kind: str, payload: dict) -> None:
        return None


# API 门面：编排入口从 run.py 重导出（放在类型定义之后，避免循环导入）。
from .run import execute_run, preview_plan  # noqa: E402

__all__ = [
    "RunResult", "Refused", "AgentStartError", "ResumeError",
    "Reporter", "NullReporter", "execute_run", "preview_plan",
]
