#!/usr/bin/env python3
"""attack/lib/registry.py — 打击模式注册表。

加新模式只需在 engine.py 里给协程挂 `@register(...)`，不再手改 MODES 字典。
ModeSpec 可调用，保持 `MODES[name](ctx, wid)` 的旧用法不变。
"""


class ModeSpec(object):
    __slots__ = ("name", "fn", "needs_tls", "needs_root", "params", "slow")

    def __init__(self, name, fn, needs_tls=False, needs_root=False, params=(), slow=False):
        self.name = name
        self.fn = fn
        self.needs_tls = bool(needs_tls)
        self.needs_root = bool(needs_root)
        self.params = tuple(params)
        self.slow = bool(slow)

    def __call__(self, *args, **kwargs):
        # 返回协程；asyncio.ensure_future(...) 与 await 都工作
        return self.fn(*args, **kwargs)

    def __repr__(self):
        return "<ModeSpec %s>" % self.name

    def to_dict(self):
        return {
            "name": self.name,
            "needs_tls": self.needs_tls,
            "needs_root": self.needs_root,
            "params": list(self.params),
            "slow": self.slow,
        }


MODES = {}


def register(name, needs_tls=False, needs_root=False, params=(), slow=False):
    def deco(fn):
        if name in MODES:
            raise ValueError("模式重复注册: %s" % name)
        MODES[name] = ModeSpec(name, fn, needs_tls, needs_root, params, slow)
        return fn
    return deco


def get(name):
    return MODES[name]


def names():
    return sorted(MODES)


def info():
    return [MODES[n].to_dict() for n in sorted(MODES)]