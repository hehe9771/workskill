#!/usr/bin/env python3
"""attack/lib/core/reporters.py — 终端 reporter：把核心事件复刻成 v1 controller 的输出行。

事件与终端输出的映射（格式串逐字取自改造前的 controller._out/_err）：

  resumed          → [resume] … 从第 N 级继续
  agent_ready      → [agent] … 就绪 v=… cpu=… has_proc=…
  stage_started    → === stage i/n … ===
  stage_finished   → [stage i] ok=… err=…(…%) avg_rps=… peak_rps=… shed=…
  stage_stopped    → [stop] …                      （stderr）
  health_stop      → [health] 停止后续阶段 → …      （stderr）
  health_continue  → [health] …（继续）
  cooldown         → [cooldown] Ns
  interrupted      → [stop] 操作者中断              （stderr）
  run_finished     → [summary] … / [out] … / [teardown] …（stderr）

其余事件（run_started / plan_ready / sample）不产生终端输出，供未来 UI 消费。
"""
import os
import sys

from lib.core import Reporter


class ConsoleReporter(Reporter):
    """事件 → 终端行；out/err 可替换（默认 stdout / stderr）。"""

    def __init__(self, out=print, err=sys.stderr):
        self.out = out
        self.err = err

    def _o(self, msg):
        self.out(msg, flush=True)

    def _e(self, msg):
        self.err.write(msg + "\n")
        self.err.flush()

    def event(self, kind, payload):
        if kind == "resumed":
            self._o("[resume] %s 从第 %d 级继续（已完成 %d 级）"
                    % (payload["run_id"], payload["start_index"] + 1,
                       payload["start_index"]))
        elif kind == "agent_ready":
            self._o("[agent] %s 就绪 v=%s cpu=%s has_proc=%s"
                    % (payload["id"], payload.get("v"), payload.get("cpu"),
                       payload.get("has_proc")))
        elif kind == "stage_started":
            self._o("\n=== stage %d/%d conns=%d rps=%s duration=%ss mode=%s attempt=%d ==="
                    % (payload["index"], payload["total"], payload["conns"],
                       int(payload["rps"]) or "unlimited", int(payload["duration"]),
                       payload["mode"], payload["attempt"]))
        elif kind == "stage_finished":
            s = payload["summary"]
            self._o("[stage %d] ok=%d err=%d(%.2f%%) avg_rps=%.0f peak_rps=%d shed=%d"
                    % (s["stage"], s["ok_total"], s["err_total"], s["err_rate_pct"],
                       s["avg_rps"], s["peak_rps"], s.get("shed_total", 0)))
        elif kind == "stage_stopped":
            self._e("[stop] %s" % payload["stop_reason"])
        elif kind == "health_stop":
            self._e("[health] 停止后续阶段 → %s" % payload["reason"])
        elif kind == "health_continue":
            self._o("[health] %s（继续）" % payload["reason"])
        elif kind == "cooldown":
            self._o("[cooldown] %.0fs" % payload["seconds"])
        elif kind == "interrupted":
            self._e("\n[stop] 操作者中断")
        elif kind == "run_finished":
            self._o("\n[summary] stages=%d/%d ok=%d err=%d(%.2f%%) peak_rps=%d verdict=%s "
                    "origin_reach=%.1f%% challenge=%.1f%% budget=%s%s"
                    % (payload["stages_run"], payload["stages_planned"],
                       payload["ok_total"], payload["err_total"],
                       payload["err_rate_pct"], payload["peak_rps"],
                       payload["verdict"], payload["origin_reach_pct"],
                       payload["challenge_rate_pct"], payload["budget_spent"],
                       "\n[stopped] " + payload["stop_reason"]
                       if payload["stop_reason"] else ""))
            self._o("[out] %s" % os.path.abspath(payload["run_dir"]))
            if payload["residue"]:
                self._e("[teardown] 残留进程: %s" % ", ".join(payload["residue"]))