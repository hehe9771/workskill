#!/usr/bin/env python3
"""attack/lib/schema.py — init.json 先验校验。

规则：
  * 未知键 → warning（不阻塞），方便配置演进
  * 类型/区间错误 → SchemaError（阻塞，字段路径写进 .fields）
  * 不引入 jsonschema 依赖，手写白名单
"""
import re

ALLOWED_KEYS = {
    "": {"target", "paths", "headers", "profiles", "health", "limits", "budget",
         "window", "runtime", "allow_targets", "agents"},
    "target": {"scheme", "host", "port", "method", "sni", "path", "host_header"},
    "health": {"abort_error_rate_pct", "degrade_tolerance", "cooldown_s", "warmup_s",
               "min_stage_seconds", "abort_server_err_rate_pct", "abort_block_rate_pct",
               "abort_challenge_rate_pct", "abort_p95_ms", "slow_p95_ms"},
    "limits": {"max_rps", "max_conns", "max_procs", "max_workers", "max_duration",
               "max_body_size", "max_pipeline"},
    "budget": {"max_requests", "max_bytes", "max_total_seconds"},
    "window": {"start", "end", "tz"},
    "runtime": {"procs", "workers", "max_restarts", "connect_timeout", "read_timeout",
                "error_backoff", "read_mode", "pipeline", "spoof_xff", "output_dir",
                "rss_budget_mb", "fd_soft_pct", "fd_hard_pct",
                "tls_profile", "h2_streams", "body_limit"},
    "stage": {"conns", "rps", "duration", "mode"},
    "agent": {"id", "kind", "host", "user", "dir", "python", "port"},
}

TIME_RE = re.compile(r"^([01]\d|2[0-3]):[0-5]\d$")
METHODS = {"GET", "POST", "PUT", "PATCH", "DELETE", "HEAD"}
SCHEMES = {"http", "https"}
KINDS = {"local", "ssh"}


class SchemaError(Exception):
    def __init__(self, fields, warnings=None):
        self.fields = list(fields)
        self.warnings = list(warnings or [])
        super(SchemaError, self).__init__(
            "配置校验失败: " + "; ".join(self.fields))


class _Ctx(object):
    def __init__(self):
        self.errors = []
        self.warnings = []

    def err(self, field, msg):
        self.errors.append("%s: %s" % (field, msg))

    def warn(self, field, msg):
        self.warnings.append("%s: %s" % (field, msg))

    def unknown(self, section, key):
        path = "%s.%s" % (section, key) if section else key
        allowed = ALLOWED_KEYS.get(section)
        if allowed is not None and key not in allowed and not key.startswith("_"):
            self.warn(path, "未知键，已忽略")


def _is_int(v):
    return isinstance(v, int) and not isinstance(v, bool)


def _is_num(v):
    return isinstance(v, (int, float)) and not isinstance(v, bool)


def _check_section_keys(c, section, data):
    if not isinstance(data, dict):
        c.err(section, "应为对象")
        return
    for key in data:
        c.unknown(section, key)


def _check_target(c, tgt):
    _check_section_keys(c, "target", tgt)
    if "host" in tgt and (not isinstance(tgt["host"], str) or not tgt["host"].strip()):
        c.err("target.host", "必须是非空字符串")
    if "port" in tgt:
        port = tgt["port"]
        if not _is_int(port) or not (1 <= port <= 65535):
            c.err("target.port", "必须是 1-65535 的整数，当前 %r" % (port,))
    if "scheme" in tgt and tgt["scheme"] not in SCHEMES:
        c.err("target.scheme", "只支持 http/https")
    if "method" in tgt and str(tgt["method"]).upper() not in METHODS:
        c.err("target.method", "不支持的方法 %r" % (tgt["method"],))
    if "sni" in tgt and not isinstance(tgt["sni"], str):
        c.err("target.sni", "必须是字符串")


def _check_paths(c, paths):
    if not isinstance(paths, list) or not paths:
        c.err("paths", "必须是非空列表")
        return
    for idx, p in enumerate(paths):
        if not isinstance(p, str) or not p.strip():
            c.err("paths[%d]" % idx, "必须是非空字符串")


def _check_stage(c, field, stage):
    if not isinstance(stage, dict):
        c.err(field, "应为对象")
        return
    _check_section_keys(c, "stage", stage)
    if "conns" not in stage:
        c.err(field + ".conns", "缺失")
    elif not _is_int(stage["conns"]) or stage["conns"] <= 0:
        c.err(field + ".conns", "必须是正整数，当前 %r" % (stage["conns"],))
    if "rps" in stage and (not _is_num(stage["rps"]) or stage["rps"] < 0):
        c.err(field + ".rps", "必须 >= 0，当前 %r" % (stage["rps"],))
    if "duration" in stage and (not _is_num(stage["duration"]) or stage["duration"] <= 0):
        c.err(field + ".duration", "必须 > 0，当前 %r" % (stage["duration"],))
    if "mode" in stage and not isinstance(stage["mode"], str):
        c.err(field + ".mode", "必须是字符串")


def _check_profiles(c, profiles):
    if not isinstance(profiles, dict) or not profiles:
        c.err("profiles", "必须是非空对象")
        return
    for name, prof in profiles.items():
        field = "profiles.%s" % name
        if name.startswith("_"):
            continue
        if not isinstance(prof, dict):
            c.err(field, "应为对象")
            continue
        for key in prof:
            if key not in ("stages",) and not key.startswith("_"):
                c.warn(field + "." + key, "未知键，已忽略")
        stages = prof.get("stages")
        if not isinstance(stages, list) or not stages:
            c.err(field + ".stages", "必须是非空列表")
            continue
        for idx, stage in enumerate(stages):
            _check_stage(c, "%s.stages[%d]" % (field, idx), stage)


def _check_health(c, health):
    _check_section_keys(c, "health", health)
    ranges = {"abort_error_rate_pct": (0, 100), "degrade_tolerance": (0, 1),
              "cooldown_s": (0, 3600), "warmup_s": (0, 3600), "min_stage_seconds": (0, 7200),
              "abort_server_err_rate_pct": (0, 100), "abort_block_rate_pct": (0, 100),
              "abort_challenge_rate_pct": (0, 100),
              "abort_p95_ms": (0, 600000), "slow_p95_ms": (0, 600000)}
    for key, (lo, hi) in ranges.items():
        if key in health:
            v = health[key]
            if not _is_num(v) or not (lo <= v <= hi):
                c.err("health." + key, "应在 %s..%s，当前 %r" % (lo, hi, v))


def _check_limits(c, limits):
    _check_section_keys(c, "limits", limits)
    for key, v in limits.items():
        if key.startswith("_"):
            continue
        if not _is_num(v) or v <= 0:
            c.err("limits." + key, "必须是正数，当前 %r" % (v,))


def _check_budget(c, budget):
    _check_section_keys(c, "budget", budget)
    for key in ("max_requests", "max_bytes"):
        if key in budget and (not _is_num(budget[key]) or budget[key] < 0):
            c.err("budget." + key, "必须 >= 0，当前 %r" % (budget[key],))
    if "max_total_seconds" in budget:
        v = budget["max_total_seconds"]
        if not _is_num(v) or v < 0:
            c.err("budget.max_total_seconds", "必须 >= 0，当前 %r" % (v,))


def _check_window(c, window):
    _check_section_keys(c, "window", window)
    for key in ("start", "end"):
        if key in window and not (isinstance(window[key], str) and TIME_RE.match(window[key])):
            c.err("window." + key, "应形如 HH:MM，当前 %r" % (window[key],))


def _check_runtime(c, runtime):
    _check_section_keys(c, "runtime", runtime)
    if "workers" in runtime and (not _is_int(runtime["workers"]) or runtime["workers"] < 1):
        c.err("runtime.workers", "必须是 >= 1 的整数")
    if "tls_profile" in runtime:
        from . import tlsprofiles
        if runtime["tls_profile"] not in tlsprofiles.names():
            c.err("runtime.tls_profile", "未知档位 %r（可选: %s）"
                  % (runtime["tls_profile"], ", ".join(tlsprofiles.names())))
    if "h2_streams" in runtime and (not _is_int(runtime["h2_streams"])
                                    or runtime["h2_streams"] < 1):
        c.err("runtime.h2_streams", "必须是 >= 1 的整数")
    if "read_mode" in runtime and runtime["read_mode"] not in ("none", "header", "body"):
        c.err("runtime.read_mode", "只支持 none/header/body")


def _check_agents(c, agents):
    if not isinstance(agents, list):
        c.err("agents", "必须是列表")
        return
    seen = set()
    for idx, a in enumerate(agents):
        field = "agents[%d]" % idx
        if not isinstance(a, dict):
            c.err(field, "应为对象")
            continue
        _check_section_keys(c, "agent", a)
        aid = a.get("id")
        if not isinstance(aid, str) or not aid.strip():
            c.err(field + ".id", "必须是非空字符串")
        elif aid in seen:
            c.err(field + ".id", "重复的 id %r" % aid)
        else:
            seen.add(aid)
        kind = a.get("kind", "local")
        if kind not in KINDS:
            c.err(field + ".kind", "只支持 local/ssh")
        if kind == "ssh" and not a.get("host"):
            c.err(field + ".host", "ssh agent 必须给 host")


def validate(cfg):
    """返回 warnings 列表；有错误抛 SchemaError（.fields 是字段路径）。"""
    c = _Ctx()
    if not isinstance(cfg, dict):
        raise SchemaError(["<root>: 配置必须是 JSON 对象"])
    for key in cfg:
        c.unknown("", key)

    if "target" in cfg:
        _check_target(c, cfg["target"])
    if "paths" in cfg:
        _check_paths(c, cfg["paths"])
    if "profiles" in cfg:
        _check_profiles(c, cfg["profiles"])
    if "health" in cfg:
        _check_health(c, cfg["health"])
    if "limits" in cfg:
        _check_limits(c, cfg["limits"])
    if "budget" in cfg:
        _check_budget(c, cfg["budget"])
    if "window" in cfg:
        _check_window(c, cfg["window"])
    if "runtime" in cfg:
        _check_runtime(c, cfg["runtime"])
    if "agents" in cfg:
        _check_agents(c, cfg["agents"])
    if "allow_targets" in cfg:
        at = cfg["allow_targets"]
        if not isinstance(at, list) or not all(isinstance(x, str) for x in at):
            c.err("allow_targets", "必须是字符串列表")
    if "headers" in cfg and not isinstance(cfg["headers"], dict):
        c.err("headers", "必须是对象")

    if c.errors:
        raise SchemaError(c.errors, c.warnings)
    return c.warnings