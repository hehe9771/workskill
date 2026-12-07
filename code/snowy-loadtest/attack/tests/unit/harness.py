#!/usr/bin/env python3
"""attack/tests/unit/harness.py — 零依赖微型测试运行器（不引 pytest）。

用法:
    from harness import run
    run([("case name", fn), ...])
"""
import sys
import traceback


def run(cases):
    fails = []
    for name, fn in cases:
        try:
            fn()
        except Exception:  # noqa: BLE001 - 测试失败要打全栈
            fails.append(name)
            print("[FAIL] %s" % name)
            traceback.print_exc()
        else:
            print("[PASS] %s" % name)
    print("\n%d/%d 通过" % (len(cases) - len(fails), len(cases)))
    if fails:
        print("失败: %s" % ", ".join(fails))
    return 0 if not fails else 1


def expect_raises(exc_type, fn, must_contain=None):
    try:
        fn()
    except exc_type as exc:
        if must_contain and must_contain not in str(exc):
            raise AssertionError("异常信息缺少 %r: %s" % (must_contain, exc))
        return exc
    raise AssertionError("应当抛 %s，但没有" % exc_type.__name__)


if __name__ == "__main__":
    print(__doc__)
    sys.exit(0)