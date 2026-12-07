#!/usr/bin/env python3
"""attack/lib/scenarios.py — 场景包加载、合并与冲突矩阵。

场景包是随工具分发的受信数据，但白名单/上限只来自配置与命令：
本模块只合并 mode/paths/intensities/health/budget，绝不改写
allow_targets / limits / agents / target。
"""
import copy
import json
import os
import sys

from . import engine  # noqa: F401 - 触发内置模式注册，registry.MODES 才完整
from . import registry
from . import scenario_schema
from . import verdict
from .core import Refused

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK_ROOT = os.path.dirname(HERE)
DEFAULT_DIR = os.path.join(ATTACK_ROOT, "scenarios")


def _warn(message):
    sys.stderr.write("[scenarios] WARN %s\n" % message)


def scenario_dir():
    """场景目录：ATTACK_SCENARIO_DIR 优先，否则 attack/scenarios。"""
    return os.environ.get("ATTACK_SCENARIO_DIR") or DEFAULT_DIR


def _available(directory):
    try:
        names = [os.path.splitext(f)[0] for f in os.listdir(directory)
                 if f.endswith(".json")]
    except OSError as exc:
        sys.stderr.write("[scenarios] 无法读取场景目录 %s: %s\n" % (directory, exc))
        return []
    return sorted(names)


def load_all(directory=None):
    """读取目录下全部 *.json 场景包；坏文件跳过并写 stderr。"""
    directory = directory or scenario_dir()
    packs = {}
    if not os.path.isdir(directory):
        _warn("场景目录不存在: %s" % directory)
        return packs
    for fname in sorted(os.listdir(directory)):
        if not fname.endswith(".json"):
            continue
        path = os.path.join(directory, fname)
        if not os.path.isfile(path):
            continue
        try:
            with open(path, "r", encoding="utf-8") as fh:
                data = json.load(fh)
        except (IOError, OSError, ValueError) as exc:
            _warn("跳过无法读取的场景包 %s: %s" % (path, exc))
            continue
        try:
            warnings = scenario_schema.validate(data, source=path)
        except scenario_schema.ScenarioError as exc:
            _warn("跳过非法场景包 %s: %s" % (path, "; ".join(exc.fields)))
            continue
        for warning in warnings:
            _warn("%s: %s" % (path, warning))
        packs[data["name"]] = data
    return packs


def get(name, directory=None):
    """按名字读取并校验一个场景包；未知/非法时抛 ScenarioError。"""
    directory = directory or scenario_dir()
    if not isinstance(name, str) or not name.strip():
        raise scenario_schema.ScenarioError(
            ["scenario: 场景名必须是非空字符串"])
    path = os.path.join(directory, "%s.json" % name)
    if not os.path.isfile(path):
        options = ", ".join(_available(directory)) or "(空)"
        raise scenario_schema.ScenarioError(
            ["scenario: 未知场景 %r（可选: %s）" % (name, options)])
    try:
        with open(path, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    except (IOError, OSError, ValueError) as exc:
        raise scenario_schema.ScenarioError(
            ["%s: 无法读取场景包: %s" % (path, exc)])
    warnings = scenario_schema.validate(data, source=path)
    for warning in warnings:
        _warn("%s: %s" % (path, warning))
    return data


def _deep_merge(base, override):
    """递归合并：override 覆盖 base，返回新对象（不修改入参）。"""
    out = copy.deepcopy(base) if isinstance(base, dict) else {}
    for key, value in (override or {}).items():
        if isinstance(value, dict) and isinstance(out.get(key), dict):
            out[key] = _deep_merge(out[key], value)
        else:
            out[key] = copy.deepcopy(value)
    return out


def _load_for_resolve(name, directory):
    try:
        return get(name, directory)
    except scenario_schema.ScenarioError as exc:
        raise Refused(exc.fields, 21)


def _check_pack(pack):
    """judge/mode 必须在预检期可解析；返回 (mode, intensity 表)。"""
    judge = pack.get("judge")
    if judge not in verdict.JUDGES:
        raise Refused(["judge: 未知判定器 %r（可选: %s）"
                       % (judge, ", ".join(verdict.names()))], 21)
    mode = pack.get("mode") or ""
    for part in mode.split(","):
        component = part.strip()
        if component and component not in registry.MODES:
            raise Refused(["mode: 未知模式 %r（可选: %s）"
                           % (component, ", ".join(registry.names()))], 21)
    return mode


def resolve(config, options, directory=None):
    """把场景包合并进 config/options；失败抛 Refused(fields, 21)。"""
    opts = dict(options or {})
    scenario = opts.get("scenario")
    if not scenario:
        return config, opts
    if isinstance(scenario, dict):
        scenario = scenario.get("name")
    if not isinstance(scenario, str) or not scenario.strip():
        raise Refused(["scenario: 场景名必须是非空字符串"], 21)
    if opts.get("profile"):
        raise Refused(["scenario: 不能与 --profile 同时使用"], 21)

    pack = _load_for_resolve(scenario, directory)
    intensity = opts.get("intensity") or "quick"
    intensities = pack.get("intensities") or {}
    if intensity not in intensities:
        raise Refused(["intensities.%s: 不存在（可选: %s）"
                       % (intensity, ", ".join(sorted(intensities)) or "(空)")], 21)
    pack_mode = _check_pack(pack)

    cfg = copy.deepcopy(config)
    explicit_mode = opts.get("mode")
    stages = []
    for raw in intensities[intensity].get("stages") or []:
        stage = copy.deepcopy(raw)
        if explicit_mode:
            stage["mode"] = explicit_mode
        else:
            stage.setdefault("mode", pack_mode)
        stages.append(stage)

    if not isinstance(cfg.get("profiles"), dict):
        cfg["profiles"] = {}
    if opts.get("conns") is not None:
        stages = [{
            "conns": opts["conns"],
            "rps": opts.get("rps") or 0,
            "duration": opts.get("duration") or 60,
            "mode": explicit_mode or pack_mode,
        }]
        opts["mode"] = explicit_mode or pack_mode
    cfg["profiles"][pack["name"]] = {"stages": stages}
    opts["profile"] = pack["name"]

    if opts.get("paths"):
        paths = list(opts["paths"])
    else:
        paths = []
        user_path = opts.get("user_path")
        if user_path and user_path != "/" and user_path not in paths:
            paths.append(user_path)
        for path in (pack.get("paths") or {}).get("default") or []:
            if path not in paths:
                paths.append(path)
    opts["paths"] = paths

    pack_health = pack.get("health") or {}
    if pack_health:
        cfg["health"] = _deep_merge(cfg.get("health") or {}, pack_health)
    pack_budget = _deep_merge(pack.get("budget") or {},
                              intensities[intensity].get("budget") or {})
    if pack_budget:
        cfg["budget"] = _deep_merge(cfg.get("budget") or {}, pack_budget)

    opts["scenario"] = {"name": pack["name"], "intensity": intensity,
                        "judge": pack["judge"]}
    return cfg, opts