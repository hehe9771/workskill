#!/usr/bin/env python3
"""attack/lib/config.py — 初始化文件加载、环境变量展开、运行计划解析。

职责边界：
  * 只做「读配置 + 归一化 + 校验」，不碰网络、不碰进程
  * 目标/路径/分级并发/健康阈值/白名单全部来自 conf/init.json
  * CLI 参数优先级高于文件；文件里 ${ENV} 用环境变量替换，密码类信息不进文件
"""
import copy
import json
import os
import re

DEFAULTS = {
    "target": {"scheme": "http", "host": "127.0.0.1", "port": 80, "method": "GET", "sni": ""},
    "paths": ["/"],
    "headers": {},
    "profiles": {"smoke": {"stages": [{"conns": 100, "rps": 0, "duration": 30}]}},
    "health": {
        "abort_error_rate_pct": 8.0,
        "degrade_tolerance": 0.35,
        "cooldown_s": 10,
        "warmup_s": 5,
        "min_stage_seconds": 20,
    },
    "limits": {
        "max_rps": 2000000,
        "max_conns": 200000,
        "max_procs": 256,
        "max_duration": 7200,
        "max_body_size": 67108864,
        "max_pipeline": 512,
    },
    "allow_targets": [],
    "runtime": {
        "procs": 0,
        "max_restarts": 3,
        "connect_timeout": 10.0,
        "read_timeout": 10.0,
        "error_backoff": 0.05,
        "read_mode": "header",
        "pipeline": 1,
        "spoof_xff": False,
        "output_dir": "out",
    },
}

_ENV_RE = re.compile(r"\$\{([A-Za-z_][A-Za-z0-9_]*)(?::([^}]*))?\}")


def _expand(value):
    """递归替换 ${ENV} 或 ${ENV:默认值}；两者都没有则保留原样，便于发现问题而不是静默变空。"""
    if isinstance(value, str):
        def sub(m):
            name, default = m.group(1), m.group(2)
            if name in os.environ:
                return os.environ[name]
            if default is not None:
                return default
            return m.group(0)
        return _ENV_RE.sub(sub, value)
    if isinstance(value, list):
        return [_expand(v) for v in value]
    if isinstance(value, dict):
        return {k: _expand(v) for k, v in value.items()}
    return value


def _deep_merge(base, over):
    out = copy.deepcopy(base)
    for k, v in (over or {}).items():
        if k.startswith("_"):
            continue
        if isinstance(v, dict) and isinstance(out.get(k), dict):
            out[k] = _deep_merge(out[k], v)
        else:
            out[k] = copy.deepcopy(v)
    return out


def load(path=None):
    """加载 init.json；文件不存在则返回默认配置（后续必然被白名单/参数校验拦下）。"""
    cfg = copy.deepcopy(DEFAULTS)
    if path and os.path.exists(path):
        with open(path, "r", encoding="utf-8") as fh:
            raw = json.load(fh)
        cfg = _deep_merge(cfg, raw)
        cfg = _expand(cfg)
    return cfg


def build_target(cfg, cli_target=None):
    """合并 target 段与 CLI 覆盖，返回 engine.Target 需要的 kwargs。"""
    t = dict(cfg.get("target") or {})
    scheme = (t.get("scheme") or "http").lower()
    host = (t.get("host") or "").strip()
    port = int(t.get("port") or (443 if scheme == "https" else 80))
    path = t.get("path") or "/"
    method = (t.get("method") or "GET").upper()
    sni = t.get("sni") or host

    if cli_target:
        raw = cli_target.strip()
        if raw.startswith("https://"):
            scheme, raw = "https", raw[8:]
        elif raw.startswith("http://"):
            scheme, raw = "http", raw[7:]
        if "/" in raw:
            raw, tail = raw.split("/", 1)
            path = "/" + tail
        if ":" in raw:
            host, port_s = raw.rsplit(":", 1)
            port = int(port_s)
        else:
            host = raw
            port = 443 if scheme == "https" else 80

    return {
        "host": host,
        "port": port,
        "tls": scheme == "https",
        "path": path,
        "method": method,
        "sni": sni,
        # 直连源站时保留真实域名的 Host（打 CDN 后面的机器用）
        "host_header": t.get("host_header") or "",
    }


def build_stages(cfg, profile=None, cli_conns=None, cli_rps=None,
                 cli_duration=None, cli_mode=None):
    """解析分级计划。

    优先级：CLI 显式 --conns → 单级；否则取 profile.stages。
    每个 stage 归一化成 {conns, rps, duration, mode}。
    """
    if cli_conns is not None:
        return [{
            "conns": int(cli_conns),
            "rps": float(cli_rps or 0),
            "duration": float(cli_duration or 60),
            "mode": cli_mode or "http",
        }]

    profiles = cfg.get("profiles") or {}
    name = profile or ("ramp" if "ramp" in profiles else next(iter(profiles), "smoke"))
    if name not in profiles:
        raise SystemExit("REFUSE: profile '%s' 不存在，可选: %s"
                         % (name, ", ".join(sorted(profiles)) or "(空)"))

    stages = []
    for idx, s in enumerate(profiles[name].get("stages") or []):
        stage = {
            "conns": int(s.get("conns") or 0),
            "rps": float(s.get("rps") or 0),
            "duration": float(s.get("duration") or 60),
            "mode": s.get("mode") or cli_mode or "http",
        }
        if stage["conns"] <= 0:
            raise SystemExit("REFUSE: stage[%d].conns 必须 > 0" % idx)
        stages.append(stage)
    if not stages:
        raise SystemExit("REFUSE: profile '%s' 里没有 stages" % name)
    return stages


def validate_stages(stages, limits):
    """分级必须逐级提升：并发不减；任何一级超上限直接拒绝。"""
    prev = 0
    for idx, s in enumerate(stages):
        if s["conns"] < prev:
            raise SystemExit("REFUSE: stage[%d].conns=%d 小于上一级 %d，分级必须逐级提升"
                             % (idx, s["conns"], prev))
        if s["conns"] > limits["max_conns"]:
            raise SystemExit("REFUSE: stage[%d].conns=%d 超过上限 %d"
                             % (idx, s["conns"], limits["max_conns"]))
        if s["rps"] > limits["max_rps"]:
            raise SystemExit("REFUSE: stage[%d].rps=%s 超过上限 %s"
                             % (idx, s["rps"], limits["max_rps"]))
        if s["duration"] > limits["max_duration"]:
            raise SystemExit("REFUSE: stage[%d].duration=%s 超过上限 %s"
                             % (idx, s["duration"], limits["max_duration"]))
        prev = s["conns"]
    return True


def build_runtime(cfg, args):
    """运行参数：procs / 超时 / 读模式 / pipeline 等，CLI 覆盖文件。"""
    rt = dict(cfg.get("runtime") or {})
    cpu = os.cpu_count() or 1

    def pick(cli_val, key, fallback):
        if cli_val is not None and not isinstance(cli_val, bool):
            return cli_val
        val = rt.get(key, fallback)
        return fallback if val is None else val

    # workers = agent 内的分片进程数；procs 是 v1 的旧名字，保留兼容
    procs = int(rt.get("procs") or 0) or min(8, max(1, cpu // 2))
    if getattr(args, "procs", None):
        procs = int(args.procs)
    workers = int(getattr(args, "workers", None) or rt.get("workers") or 1)
    if workers < 1:
        workers = 1

    runtime = {
        "procs": procs,
        "workers": workers,
        "max_restarts": int(rt.get("max_restarts", 3)),
        "connect_timeout": float(pick(getattr(args, "connect_timeout", None), "connect_timeout", 10.0)),
        "read_timeout": float(pick(getattr(args, "read_timeout", None), "read_timeout", 10.0)),
        "error_backoff": float(pick(getattr(args, "error_backoff", None), "error_backoff", 0.05)),
        "read_mode": getattr(args, "read_mode", None) or rt.get("read_mode", "header"),
        "pipeline": int(getattr(args, "pipeline", None) or rt.get("pipeline", 1)),
        "spoof_xff": bool(getattr(args, "spoof_xff", False) or rt.get("spoof_xff", False)),
        "tls_profile": getattr(args, "tls_profile", None) or rt.get("tls_profile", "python"),
        "h2_streams": int(getattr(args, "h2_streams", None) or rt.get("h2_streams", 50)),
        "body_limit": int(rt.get("body_limit", 262144)),
        "output_dir": rt.get("output_dir", "out"),
    }
    return runtime


def health_policy(cfg):
    h = cfg.get("health") or {}
    return {
        "abort_error_rate_pct": float(h.get("abort_error_rate_pct", 8.0)),
        "degrade_tolerance": float(h.get("degrade_tolerance", 0.35)),
        "cooldown_s": float(h.get("cooldown_s", 10)),
        "warmup_s": float(h.get("warmup_s", 5)),
        "min_stage_seconds": float(h.get("min_stage_seconds", 20)),
        "abort_server_err_rate_pct": float(h.get("abort_server_err_rate_pct", 5.0)),
        "abort_block_rate_pct": float(h.get("abort_block_rate_pct", 60.0)),
        "abort_challenge_rate_pct": float(h.get("abort_challenge_rate_pct", 50.0)),
        "abort_p95_ms": float(h.get("abort_p95_ms", 0)),      # 0 = 不启用延迟闸门
        "slow_p95_ms": float(h.get("slow_p95_ms", 1000)),     # verdict 判「慢」的阈值
    }