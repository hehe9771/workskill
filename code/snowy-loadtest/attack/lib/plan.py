#!/usr/bin/env python3
"""attack/lib/plan.py — 把 init.json 变成一次 run 的不可变计划。

职责：
  * 归一化 stages（总量口径）、agents 清单、预算、时间窗
  * 计算 per-agent 的 conns/rps 均分（余数给前几台）
  * 生成 plan_hash（剔除 volatile 与敏感字段）
  * 时间窗判定

不做 I/O、不起进程、不碰网络。
"""
import hashlib
import json
import time

from . import config as cfg_mod
from . import schema

SENSITIVE_AGENT_KEYS = ("user", "python", "dir", "port")
VOLATILE_PLAN_KEYS = ("run_id", "out", "plan_hash", "consent")


def _distribute_int(total, n):
    base = int(total) // n
    rest = int(total) % n
    return [base + (1 if i < rest else 0) for i in range(n)]


def _distribute_num(total, n):
    if not total:
        return [0] * n
    per = float(total) / n
    out = [per] * n
    # 余数补给第一台，保证求和等于总量（浮点误差容忍到 0.01）
    drift = float(total) - sum(out)
    if abs(drift) > 1e-9:
        out[0] += drift
    return out


def normalize_agents(cfg):
    agents = cfg.get("agents")
    if not agents:
        return [{"id": "local", "kind": "local"}]
    out = []
    for a in agents:
        out.append({
            "id": str(a.get("id")),
            "kind": a.get("kind", "local"),
            "host": a.get("host"),
            "user": a.get("user"),
            "dir": a.get("dir"),
            "python": a.get("python"),
        })
    return out


def build_plan(cfg, profile=None, overrides=None, now=None):
    """cfg 是已加载的 init.json dict；overrides 来自 CLI。"""
    overrides = overrides or {}
    warnings = schema.validate(cfg)

    target = cfg_mod.build_target(cfg, overrides.get("target"))
    if overrides.get("method"):
        target["method"] = str(overrides["method"]).upper()

    stages = cfg_mod.build_stages(cfg, overrides.get("profile") or profile,
                                  overrides.get("conns"), overrides.get("rps"),
                                  overrides.get("duration"), overrides.get("mode"))
    limits = dict(cfg_mod.DEFAULTS["limits"])
    limits.update(cfg.get("limits") or {})
    cfg_mod.validate_stages(stages, limits)

    paths = overrides.get("paths") or list(cfg.get("paths") or [])
    budget = dict(cfg_mod.DEFAULTS.get("budget") or {})
    budget.update(cfg.get("budget") or {})
    budget = {
        "max_requests": int(budget.get("max_requests") or 0),
        "max_bytes": int(budget.get("max_bytes") or 0),
        "max_total_seconds": float(budget.get("max_total_seconds") or 0),
    }

    window = cfg.get("window") or {}
    runtime = cfg_mod.build_runtime(cfg, _ArgsView(overrides))
    agents = normalize_agents(cfg)

    plan = {
        "run_id": overrides.get("run_id") or time.strftime("%Y%m%d-%H%M%S"),
        "target": target,
        "paths": paths,
        "stages": [{"index": i + 1, "conns": s["conns"], "rps": s["rps"],
                    "duration": s["duration"], "mode": s["mode"]}
                   for i, s in enumerate(stages)],
        "budget": budget,
        "window": {"start": window.get("start"), "end": window.get("end"),
                   "tz": window.get("tz", "Asia/Shanghai")} if window else {},
        "limits": limits,
        "agents": agents,
        "health": cfg_mod.health_policy(cfg),
        "runtime": runtime,
        "out": overrides.get("out"),
        "schema_warnings": warnings,
    }
    # 场景身份参与 plan_hash（consent 只入账，不参与指纹）
    if overrides.get("scenario"):
        plan["scenario"] = overrides["scenario"]
    if overrides.get("consent"):
        plan["consent"] = overrides["consent"]
    plan["plan_hash"] = plan_hash(plan)
    return plan


class _ArgsView(object):
    """把 overrides dict 包成 build_runtime 认识的 args 形状。"""

    def __init__(self, overrides):
        self._o = overrides or {}

    def __getattr__(self, name):
        return self._o.get(name)


def split_for_agents(plan, stage=None):
    """把某一级（默认第一级）的 conns/rps 均分到各 agent。"""
    stage = stage or plan["stages"][0]
    n = len(plan["agents"])
    conns = _distribute_int(stage["conns"], n)
    rps = _distribute_num(stage["rps"], n)
    out = []
    for idx, agent in enumerate(plan["agents"]):
        out.append({
            "agent": agent,
            "conns": conns[idx],
            "rps": rps[idx],
            "duration": stage["duration"],
            "mode": stage["mode"],
        })
    return out


def within_window(window, now=None):
    """窗口为空视为不限；支持跨零点（start > end）。"""
    if not window or not window.get("start") or not window.get("end"):
        return True
    now = now or time.localtime()
    cur = now.tm_hour * 60 + now.tm_min
    sh, sm = [int(x) for x in window["start"].split(":")]
    eh, em = [int(x) for x in window["end"].split(":")]
    start, end = sh * 60 + sm, eh * 60 + em
    if start == end:
        return True
    if start < end:
        return start <= cur < end
    return cur >= start or cur < end


def plan_hash(plan):
    """对规范化 JSON 求 sha256：剔除 volatile 与敏感字段。"""
    def scrub(value, key=None):
        if isinstance(value, dict):
            return {k: scrub(v, k) for k, v in sorted(value.items())
                    if k not in VOLATILE_PLAN_KEYS
                    and not (key == "agents" and k in SENSITIVE_AGENT_KEYS)}
        if isinstance(value, list):
            return [scrub(v, key) for v in value]
        return value

    canonical = json.dumps(scrub(plan), sort_keys=True, ensure_ascii=False,
                           separators=(",", ":"))
    return "sha256:" + hashlib.sha256(canonical.encode("utf-8")).hexdigest()