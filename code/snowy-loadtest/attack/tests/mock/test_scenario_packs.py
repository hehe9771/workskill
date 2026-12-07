#!/usr/bin/env python3
"""mock：首批场景包守门测试。

对 scenarios/ 下四个交付包和 tests/fixtures/scenarios/tiny.json 逐个检查：
  * scenario_schema.validate 无错误
  * report.conclusions 覆盖该 judge 的全部预期结论键
  * resolve 后 build_plan 能产出 stages（包内每个力度都跑一遍）
  * mode 的每个分量都已注册进 registry.MODES
  * judge 已注册进 verdict.JUDGES

目录一律显式传入，避免 ATTACK_SCENARIO_DIR 等外部环境影响结果。
"""
import glob
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import plan, registry, scenario_schema, scenarios, verdict  # noqa: E402

REAL_DIR = os.path.join(ATTACK, "scenarios")
FIXTURE_DIR = os.path.join(ATTACK, "tests", "fixtures", "scenarios")

# 每个判定器必须能产出的全部结论键（产品文案分支）。
EXPECTED = {
    "standard": {"no_traffic", "blocked_at_edge", "target_degraded",
                 "reached_origin_slow", "reached_origin", "mixed"},
    "slow": {"no_traffic", "connections_held", "target_degraded", "connection_errors"},
    "waf": {"no_traffic", "waf_challenge", "blocked_at_edge", "no_waf_detected", "mixed"},
    "cache": {"no_traffic", "cache_bypassable", "blocked_at_edge", "mixed"},
}


# 已交付场景包：只做子集断言（删除防护）；新增包允许存在，并会被自动生成用例。
DELIVERED = ("cache-bypass", "cc-flood", "slow-attack", "waf-probe")


def _real_pack_names():
    """自动遍历 scenarios/*.json：新增包不改测试也会被守门检查。"""
    found = sorted(glob.glob(os.path.join(REAL_DIR, "*.json")))
    names = [os.path.splitext(os.path.basename(path))[0] for path in found]
    missing = [name for name in DELIVERED if name not in names]
    assert not missing, (
        "已交付场景包缺失: %s（目录: %s）" % (", ".join(missing), REAL_DIR))
    return names


# (用例名, 场景名, 目录)：真实包自动遍历，tiny fixture 单独隔离。
CASES = [(name, name, REAL_DIR) for name in _real_pack_names()]
CASES.append(("tiny（fixture）", "tiny", FIXTURE_DIR))


def _load(name, directory):
    path = os.path.join(directory, name + ".json")
    with open(path, "r", encoding="utf-8") as fh:
        return path, json.load(fh)


def check_pack(name, directory):
    path, pack = _load(name, directory)

    # 1) schema 校验无错（name 必须与文件名一致，这里顺带校验）
    scenario_schema.validate(pack, source=path)

    # 2) judge 必须已注册，且有可对账的结论集合
    judge = pack["judge"]
    assert judge in verdict.names(), "%s: judge %r 未注册" % (path, judge)
    assert judge in EXPECTED, (
        "%s: judge %r 不在 EXPECTED；请在 EXPECTED 增加该 judge 的 verdict 集合"
        % (path, judge))

    # 3) conclusions 必须覆盖该 judge 的全部结论文案
    conclusions = set((pack.get("report") or {}).get("conclusions") or {})
    missing = EXPECTED[judge] - conclusions
    assert not missing, "%s: conclusions 缺少 %s" % (path, sorted(missing))

    # 4) mode 的每个分量都必须是已注册模式
    components = [p.strip() for p in pack["mode"].split(",") if p.strip()]
    assert components, "%s: mode 为空" % path
    unknown = [c for c in components if c not in registry.MODES]
    assert not unknown, "%s: 未注册的模式 %s（可选: %s）" % (
        path, unknown, ", ".join(registry.names()))

    # 5) resolve + build_plan：每个力度都要能产出 stages
    intensities = pack.get("intensities") or {}
    assert intensities, "%s: 没有力度" % path
    for intensity in sorted(intensities):
        cfg, opts = scenarios.resolve(
            {}, {"scenario": name, "intensity": intensity},
            directory=directory)
        built = plan.build_plan(
            cfg, overrides={"profile": opts["profile"],
                            "paths": opts.get("paths")})
        stages = built["stages"]
        expected = intensities[intensity]["stages"]
        assert len(stages) == len(expected), (
            "%s/%s: plan stages %d != 包内 %d"
            % (path, intensity, len(stages), len(expected)))
        assert [s["conns"] for s in stages] == [s["conns"] for s in expected], (
            "%s/%s: plan conns 与包内不一致" % (path, intensity))
        assert all(s["mode"] == pack["mode"] for s in stages), (
            "%s/%s: stage mode 未继承场景包 mode" % (path, intensity))


if __name__ == "__main__":
    sys.exit(run([
        ("%s 包" % label, lambda n=name, d=directory: check_pack(n, d))
        for label, name, directory in CASES
    ]))