#!/usr/bin/env python3
"""attack/lib/safety.py — 目标闸门与硬上限。

两块作用：
  1) 目标白名单：只打 conf/scenario.json 里 allow_targets 声明的 host（也接受 --allow）
     且必须显式给出 --i-own-target，否则直接退出（退出码 20）。
     防止把 prod 域名手抖带进循环，也防止误把压测流量甩给别人家。
  2) 参数硬顶：rps / conns / duration / body_size 超过上限直接拒绝（退出码 21），
     避免把自家入口打到不可恢复，也避免把压测机先打死。
"""
import os
import socket

EXIT_NOT_ALLOWED = 20
EXIT_OVER_LIMIT = 21

DEFAULT_LIMITS = {
    "max_rps": 2_000_000,
    "max_conns": 200_000,
    "max_procs": 256,
    "max_duration": 7200,
    "max_body_size": 64 * 1024 * 1024,
    "max_pipeline": 512,
}

ACK_TOKEN = "I_OWN_THIS_TARGET"


class Policy(object):
    def __init__(self, allow_targets=None, limits=None):
        self.allow = set()
        for item in (allow_targets or []):
            item = str(item).strip().lower()
            if not item:
                continue
            # 允许 host / host:port / *.example.com / 127.0.0.1/8
            self.allow.add(item)
        self.limits = dict(DEFAULT_LIMITS)
        if limits:
            self.limits.update(limits)

    # ---- 目标 ------------------------------------------------------------- #
    def _normalize(self, host, port):
        host = (host or "").strip().lower()
        if any(ch in host for ch in ("*", "/")):
            return host
        return "%s:%d" % (host, int(port))

    def check_target(self, host, port, ack):
        host = (host or "").strip().lower()
        if ack != ACK_TOKEN:
            raise SystemExit(
                "REFUSE: 缺少确认参数 --i-own-target（等价 env %s）。" % ACK_TOKEN)
        if not self.allow:
            raise SystemExit(
                "REFUSE: 白名单为空。在 conf/scenario.json 的 allow_targets 里声明目标，"
                "或命令行 --allow <host>。")
        candidates = {host, self._normalize(host, port)}
        try:
            candidates.add(self._normalize(socket.gethostbyname(host), port))
        except OSError:
            pass
        for entry in self.allow:
            if entry in candidates:
                return True
            if entry.startswith("*.") and host.endswith(entry[1:]):
                return True
            if entry.endswith("/*"):
                continue
            if entry.endswith("/32") or entry.endswith("/8") or "/" in entry:
                base = entry.split("/")[0]
                if base == host:
                    return True
        raise SystemExit(
            "REFUSE: %s:%s 不在白名单内。已声明: %s" % (host, port, sorted(self.allow)))

    # ---- 参数 ------------------------------------------------------------- #
    def check_limits(self, rps, conns, procs, duration, body_size, pipeline):
        checks = (
            ("rps", rps, self.limits["max_rps"]),
            ("conns", conns, self.limits["max_conns"]),
            ("procs", procs, self.limits["max_procs"]),
            ("duration", duration, self.limits["max_duration"]),
            ("body_size", body_size, self.limits["max_body_size"]),
            ("pipeline", pipeline, self.limits["max_pipeline"]),
        )
        for name, value, cap in checks:
            if value is not None and value > cap:
                raise SystemExit("REFUSE: --%s=%s 超过硬上限 %s" % (name, value, cap))
        return True


def load_scenario(path):
    """读取 scenario.json；不存在时返回默认（空白名单 → 必须 --allow）。"""
    import json
    if not path or not os.path.exists(path):
        return {}
    with open(path, "r", encoding="utf-8") as fh:
        return json.load(fh)