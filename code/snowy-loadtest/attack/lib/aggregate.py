#!/usr/bin/env python3
"""attack/lib/aggregate.py — 多 agent 采样聚合与时间线落盘。

要点：
  * 时间线以「秒」为桶；缺秒只表示「那一秒没收到样本」，**不补 0**
    （否则某台 agent 掉线会被误判成 RPS 掉头 → 健康闸门误停）
  * 每行带 agent 与 attempt，续跑重跑的同一级可以分开看
"""


class Timeline(object):
    def __init__(self):
        self.buckets = {}          # sec -> dict
        self.agents = set()

    def add(self, agent, t, ok=0, err=0, nbytes=0, conns_open=0, shed=0,
            server_err=0, blocked=0, client_err=0, challenge=0, p95=0, status=None,
            lat=None, out_bytes=0):
        sec = int(t)
        b = self.buckets.setdefault(sec, {"ok": 0, "err": 0, "bytes": 0,
                                          "conns_open": 0, "shed": 0, "agents": set(),
                                          "server_err": 0, "blocked": 0, "client_err": 0,
                                          "challenge": 0, "p95": 0, "status": {},
                                          "lat": [0] * 12, "out_bytes": 0})
        b["ok"] += int(ok)
        b["err"] += int(err)
        b["bytes"] += int(nbytes)
        b["out_bytes"] += int(out_bytes or 0)
        b["conns_open"] += int(conns_open)
        b["shed"] += int(shed)
        b["server_err"] += int(server_err or 0)
        b["blocked"] += int(blocked or 0)
        b["client_err"] += int(client_err or 0)
        b["challenge"] += int(challenge or 0)
        b["p95"] = max(b["p95"], int(p95 or 0))
        if lat:
            for idx, count in enumerate(lat[:len(b["lat"])]):
                b["lat"][idx] += int(count)
        for code, count in (status or {}).items():
            b["status"][str(code)] = b["status"].get(str(code), 0) + int(count)
        b["agents"].add(agent)
        self.agents.add(agent)
        return b

    # ---- 统计 ------------------------------------------------------------- #
    def ordered(self):
        return [self.buckets[k] for k in sorted(self.buckets)]

    def totals(self):
        ok = sum(b["ok"] for b in self.buckets.values())
        err = sum(b["err"] for b in self.buckets.values())
        server_err = sum(b["server_err"] for b in self.buckets.values())
        blocked = sum(b["blocked"] for b in self.buckets.values())
        client_err = sum(b["client_err"] for b in self.buckets.values())
        challenge = sum(b["challenge"] for b in self.buckets.values())
        return {
            "ok": ok, "err": err, "bytes": sum(b["bytes"] for b in self.buckets.values()),
            "out_bytes": sum(b["out_bytes"] for b in self.buckets.values()),
            "shed": sum(b["shed"] for b in self.buckets.values()),
            "server_err": server_err, "blocked": blocked, "client_err": client_err,
            "challenge": challenge,
            "requests": ok + err + server_err + blocked + client_err + challenge,
        }

    def status_counts(self):
        out = {}
        for b in self.buckets.values():
            for code, count in b["status"].items():
                out[code] = out.get(code, 0) + count
        return out

    def lat_hist(self):
        """所有秒的延迟直方图求和（12 个桶）。"""
        out = [0] * 12
        for b in self.buckets.values():
            for idx, count in enumerate(b["lat"][:12]):
                out[idx] += count
        return out

    def percentile(self, pct):
        """从合并后的直方图算精确分位（不再是「p95 的 p95」）。"""
        from .engine import LAT_BUCKETS
        hist = self.lat_hist()
        total = sum(hist)
        if not total:
            return 0
        target = total * pct / 100.0
        acc = 0
        for idx, count in enumerate(hist):
            acc += count
            if acc >= target:
                return LAT_BUCKETS[idx] if idx < len(LAT_BUCKETS) else LAT_BUCKETS[-1] * 2
        return LAT_BUCKETS[-1] * 2

    def peak_rps(self):
        return max([b["ok"] for b in self.buckets.values()] or [0])

    def peak_conns(self):
        return max([b["conns_open"] for b in self.buckets.values()] or [0])

    def avg_rps(self, elapsed_s):
        if elapsed_s <= 0:
            return 0.0
        return self.totals()["ok"] / float(elapsed_s)

    def seconds(self):
        return sorted(self.buckets)

    # ---- 落盘 ------------------------------------------------------------- #
    def rows(self, stage_id, attempt=1):
        out = []
        for sec in sorted(self.buckets):
            b = self.buckets[sec]
            out.append({
                "t": sec, "stage": stage_id, "attempt": attempt,
                "agent": ",".join(sorted(b["agents"])) or "local",
                "ok": b["ok"], "err": b["err"], "bytes": b["bytes"],
                "conns_open": b["conns_open"], "shed": b["shed"],
                "server_err": b["server_err"], "blocked": b["blocked"],
                "client_err": b["client_err"], "challenge": b["challenge"],
                "p95_ms": b["p95"], "out_bytes": b["out_bytes"],
                "status": b["status"],
            })
        return out

    def append_jsonl(self, path, stage_id, attempt=1):
        import json
        import os
        d = os.path.dirname(os.path.abspath(path))
        if d and not os.path.isdir(d):
            os.makedirs(d)
        mode = "a" if os.path.exists(path) else "w"
        with open(path, mode, encoding="utf-8") as fh:
            for row in self.rows(stage_id, attempt):
                fh.write(json.dumps(row, ensure_ascii=False) + "\n")
        return path