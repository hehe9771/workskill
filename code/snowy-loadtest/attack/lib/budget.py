#!/usr/bin/env python3
"""attack/lib/budget.py — 三种预算：请求数 / 出向字节 / 总时长。

口径（设计 §11.4）：
  * max_requests 数 ok+err —— 连不上的连接也构成了攻击动作，必须烧预算
  * max_bytes 只数出向字节（请求体/头），不是往返
  * 续跑时把上一轮已花的量 commit_resume 进来，避免「打断再续」绕过预算
  * 三项都是 0 = 不限
"""


class Budget(object):
    def __init__(self, limits):
        limits = limits or {}
        self.max_requests = int(limits.get("max_requests") or 0)
        self.max_bytes = int(limits.get("max_bytes") or 0)
        self.max_seconds = float(limits.get("max_total_seconds") or 0)
        self.spent = {"requests": 0, "bytes": 0, "seconds": 0.0}
        # 续跑时带进来的已花量（绝对值的基准）
        self.base = {"requests": 0, "bytes": 0, "seconds": 0.0}

    # ---- 记账 ------------------------------------------------------------- #
    def add(self, ok=0, err=0, out_bytes=0, seconds=0.0):
        self.spent["requests"] += int(ok) + int(err)
        self.spent["bytes"] += int(out_bytes)
        self.spent["seconds"] += float(seconds)
        return self.snapshot()

    def commit_resume(self, spent):
        """把 WAL 里上一轮已花的量并入本次预算（作为不可回退的基准）。"""
        spent = spent or {}
        for key in ("requests", "bytes", "seconds"):
            add = spent.get(key) or 0
            self.base[key] += add
            self.spent[key] += add
        return self.snapshot()

    def set_absolute(self, requests=None, bytes_=None, seconds=None):
        """controller 用它把「基准 + 本次累计」写进 spent（多级累计不重复计）。"""
        if requests is not None:
            self.spent["requests"] = self.base["requests"] + int(requests)
        if bytes_ is not None:
            self.spent["bytes"] = self.base["bytes"] + int(bytes_)
        if seconds is not None:
            self.spent["seconds"] = self.base["seconds"] + float(seconds)
        return self.snapshot()

    # ---- 判定 ------------------------------------------------------------- #
    def check(self):
        """越线返回原因字符串，否则 None。"""
        if self.max_requests and self.spent["requests"] >= self.max_requests:
            return "budget:requests"
        if self.max_bytes and self.spent["bytes"] >= self.max_bytes:
            return "budget:bytes"
        if self.max_seconds and self.spent["seconds"] >= self.max_seconds:
            return "budget:seconds"
        return None

    def remaining(self):
        out = {}
        out["requests"] = (max(0, self.max_requests - self.spent["requests"])
                           if self.max_requests else None)
        out["bytes"] = (max(0, self.max_bytes - self.spent["bytes"])
                        if self.max_bytes else None)
        out["seconds"] = (max(0.0, self.max_seconds - self.spent["seconds"])
                          if self.max_seconds else None)
        return out

    def share_for_agent(self, n_agents):
        """按 agent 数均分本阶段剩余额度，给 agent 做兜底裁剪。"""
        n = max(1, int(n_agents))
        rem = self.remaining()
        return {
            "requests": None if rem["requests"] is None else int(rem["requests"] / n),
            "bytes": None if rem["bytes"] is None else int(rem["bytes"] / n),
            "seconds": None if rem["seconds"] is None else rem["seconds"] / n,
        }

    def snapshot(self):
        return {
            "spent": dict(self.spent),
            "limits": {"max_requests": self.max_requests, "max_bytes": self.max_bytes,
                       "max_total_seconds": self.max_seconds},
        }