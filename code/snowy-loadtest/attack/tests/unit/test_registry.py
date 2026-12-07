#!/usr/bin/env python3
"""Task 3 单测：模式注册表与连接软降载。"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import engine, registry  # noqa: E402


class FakeWriter(object):
    def __init__(self):
        self.closed = False

    def close(self):
        self.closed = True


def make_ctx(n):
    ctx = engine.Ctx(engine.Target("127.0.0.1", 1), "http", {})
    writers = [FakeWriter() for _ in range(n)]
    for w in writers:
        ctx.conns.add(w)
        ctx.stats.conns_open += 1
    return ctx, writers


def test_registry_has_all_modes():
    names = registry.names()
    for expected in ("http", "cachebypass", "slowloris", "slowpost", "connhold",
                     "tlshs", "range", "udp"):
        assert expected in names, names


def test_http_params_metadata():
    spec = registry.get("http")
    assert spec.params and "pipeline" in spec.params, spec.to_dict()
    assert spec.needs_tls is False


def test_unknown_mode_raises():
    expect_raises(KeyError, lambda: registry.get("nope"))


def test_modes_alias_is_registry():
    assert engine.MODES is registry.MODES
    assert callable(engine.MODES["http"])


def test_shed_idle_closes_and_counts():
    ctx, writers = make_ctx(10)
    closed = engine.shed_idle(ctx, 4)
    assert closed == 4, closed
    assert ctx.shed_count == 4
    assert sum(1 for w in writers if w.closed) == 4
    assert len(ctx.conns) == 6


def test_shed_idle_more_than_available():
    ctx, writers = make_ctx(2)
    assert engine.shed_idle(ctx, 5) == 2
    assert ctx.conns == set()
    assert ctx.shed_count == 2


def test_out_bytes_accumulates():
    ctx, writers = make_ctx(1)
    w = writers[0]
    w.write = lambda data: None
    engine._write(ctx, w, b"hello")
    engine._write(ctx, w, b"world!")
    assert ctx.out_bytes == 11, ctx.out_bytes


if __name__ == "__main__":
    sys.exit(run([
        ("registry covers modes", test_registry_has_all_modes),
        ("http metadata", test_http_params_metadata),
        ("unknown mode", test_unknown_mode_raises),
        ("engine.MODES alias", test_modes_alias_is_registry),
        ("shed_idle closes", test_shed_idle_closes_and_counts),
        ("shed_idle over", test_shed_idle_more_than_available),
        ("out_bytes", test_out_bytes_accumulates),
    ]))