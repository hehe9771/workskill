#!/usr/bin/env python3
"""unit：场景包 schema、加载与合并/冲突矩阵。"""
import atexit
import contextlib
import io
import json
import os
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, HERE)

from harness import expect_raises, run  # noqa: E402
from lib import scenario_schema, scenarios  # noqa: E402
from lib.core import Refused  # noqa: E402

ROOT = tempfile.mkdtemp(prefix="attack-scenario-test-")
atexit.register(shutil.rmtree, ROOT, True)


def _pack(name="tiny", **overrides):
    data = {
        "v": 1,
        "name": name,
        "title": "测试场景",
        "summary": "供测试使用。",
        "risk_note": "仅测试。",
        "judge": "standard",
        "mode": "http",
        "paths": {"default": ["/a", "/b"]},
        "intensities": {
            "quick": {
                "budget": {"max_requests": 100, "max_total_seconds": 30},
                "stages": [{"conns": 2, "rps": 10, "duration": 1}],
            },
            "standard": {
                "budget": {"max_requests": 200},
                "stages": [
                    {"conns": 4, "rps": 20, "duration": 2},
                    {"conns": 8, "rps": 40, "duration": 2, "mode": "cachebypass"},
                ],
            },
        },
        "health": {"abort_block_rate_pct": 90},
        "report": {"sections": ["conclusion"],
                   "conclusions": {"reached_origin": "到达源站。"}, "advice": {}},
    }
    data.update(overrides)
    return data


def _dir(tag):
    path = os.path.join(ROOT, tag)
    os.makedirs(path)
    return path


def _write(directory, data):
    path = os.path.join(directory, data["name"] + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False)
    return path


# --------------------------------------------------------------------------- #
# 加载
# --------------------------------------------------------------------------- #
def test_load_all_and_get():
    d = _dir("load")
    _write(d, _pack("tiny"))
    packs = scenarios.load_all(d)
    assert list(packs) == ["tiny"]
    assert packs["tiny"]["judge"] == "standard"
    pack = scenarios.get("tiny", d)
    assert pack["intensities"]["quick"]["stages"][0]["conns"] == 2
    expect_raises(scenario_schema.ScenarioError,
                  lambda: scenarios.get("nope", d), must_contain="nope")


def test_scenario_dir_env_override():
    d = _dir("direnv")
    old = os.environ.get("ATTACK_SCENARIO_DIR")
    try:
        os.environ["ATTACK_SCENARIO_DIR"] = d
        assert scenarios.scenario_dir() == d
    finally:
        if old is None:
            os.environ.pop("ATTACK_SCENARIO_DIR", None)
        else:
            os.environ["ATTACK_SCENARIO_DIR"] = old
    assert os.path.basename(scenarios.scenario_dir()) == "scenarios"


def test_load_all_skips_bad_json_with_stderr():
    d = _dir("badjson")
    _write(d, _pack("good"))
    with open(os.path.join(d, "broken.json"), "w", encoding="utf-8") as fh:
        fh.write("{not json")
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        packs = scenarios.load_all(d)
    assert list(packs) == ["good"]
    assert "broken.json" in err.getvalue()


# --------------------------------------------------------------------------- #
# 合并
# --------------------------------------------------------------------------- #
def test_resolve_merges_into_config():
    d = _dir("merge")
    _write(d, _pack("tiny"))
    config = {
        "paths": ["/cfg"],
        "health": {"abort_error_rate_pct": 8.0, "cooldown_s": 10},
        "budget": {"max_bytes": 1000},
        "profiles": {"smoke": {"stages": [{"conns": 1}]}},
    }
    options = {"scenario": "tiny", "target": "http://mock-target.invalid", "out": "tmp"}
    cfg, opts = scenarios.resolve(config, options, d)

    prof = cfg["profiles"]["tiny"]
    assert [s["conns"] for s in prof["stages"]] == [2]
    assert prof["stages"][0]["mode"] == "http"
    assert opts["profile"] == "tiny"
    assert opts["scenario"] == {"name": "tiny", "intensity": "quick",
                                "judge": "standard"}
    assert opts["paths"] == ["/a", "/b"]
    assert cfg["health"] == {"abort_error_rate_pct": 8.0, "cooldown_s": 10,
                             "abort_block_rate_pct": 90}
    assert cfg["budget"] == {"max_bytes": 1000, "max_requests": 100,
                             "max_total_seconds": 30}
    # 其它 options 原样保留
    assert opts["target"] == "http://mock-target.invalid" and opts["out"] == "tmp"
    # 深拷贝：入参不被改写
    assert "tiny" not in config["profiles"]
    assert config["health"] == {"abort_error_rate_pct": 8.0, "cooldown_s": 10}
    assert config["budget"] == {"max_bytes": 1000}
    assert options["scenario"] == "tiny"


def test_stage_mode_own_value_wins():
    d = _dir("stagemode")
    _write(d, _pack("tiny"))
    cfg, _ = scenarios.resolve({}, {"scenario": "tiny", "intensity": "standard"}, d)
    stages = cfg["profiles"]["tiny"]["stages"]
    assert [s["mode"] for s in stages] == ["http", "cachebypass"]


def test_explicit_mode_overrides_all_stages():
    d = _dir("climode")
    _write(d, _pack("tiny"))
    cfg, opts = scenarios.resolve(
        {}, {"scenario": "tiny", "intensity": "standard", "mode": "slowloris"}, d)
    stages = cfg["profiles"]["tiny"]["stages"]
    assert [s["mode"] for s in stages] == ["slowloris", "slowloris"]
    assert opts["mode"] == "slowloris"

    cfg2, opts2 = scenarios.resolve(
        {}, {"scenario": "tiny", "conns": 3, "duration": 2, "mode": "slowpost"}, d)
    assert cfg2["profiles"]["tiny"]["stages"][0]["mode"] == "slowpost"
    assert opts2["mode"] == "slowpost"


def test_top_level_budget_merges_before_intensity():
    d = _dir("budget")
    _write(d, _pack("budgeted",
                    budget={"max_requests": 300, "max_bytes": 5000}))
    config = {"budget": {"max_bytes": 1000, "max_total_seconds": 5}}
    cfg, _ = scenarios.resolve(config, {"scenario": "budgeted"}, d)
    # config.budget < 包顶层 budget < intensity budget（同键后者覆盖）
    assert cfg["budget"] == {"max_bytes": 5000, "max_total_seconds": 30,
                             "max_requests": 100}


def test_conns_collapses_to_single_stage():
    d = _dir("conns")
    _write(d, _pack("slow", mode="slowloris", judge="slow"))
    cfg, opts = scenarios.resolve(
        {}, {"scenario": "slow", "intensity": "standard",
             "conns": 4, "rps": 0, "duration": 7}, d)
    assert cfg["profiles"]["slow"]["stages"] == [
        {"conns": 4, "rps": 0, "duration": 7, "mode": "slowloris"}]
    assert opts["mode"] == "slowloris"

    cfg2, _ = scenarios.resolve({}, {"scenario": "slow", "conns": 9}, d)
    stage = cfg2["profiles"]["slow"]["stages"][0]
    assert stage["conns"] == 9 and stage["rps"] == 0 and stage["duration"] == 60


def test_paths_precedence():
    d = _dir("paths")
    _write(d, _pack("tiny"))
    _, o1 = scenarios.resolve({}, {"scenario": "tiny",
                                   "paths": ["/explicit", "/x"]}, d)
    assert o1["paths"] == ["/explicit", "/x"]
    _, o2 = scenarios.resolve({}, {"scenario": "tiny", "user_path": "/api/order"}, d)
    assert o2["paths"] == ["/api/order", "/a", "/b"]
    _, o3 = scenarios.resolve({}, {"scenario": "tiny", "user_path": "/"}, d)
    assert o3["paths"] == ["/a", "/b"]
    _, o4 = scenarios.resolve({}, {"scenario": "tiny", "user_path": "/a"}, d)
    assert o4["paths"] == ["/a", "/b"]


# --------------------------------------------------------------------------- #
# 冲突矩阵
# --------------------------------------------------------------------------- #
def test_missing_intensity_refused():
    d = _dir("intensity")
    _write(d, _pack("tiny"))
    exc = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "tiny", "intensity": "turbo"}, d))
    assert exc.code == 21
    assert any("intensities.turbo" in f for f in exc.fields)


def test_pack_without_intensities_refused():
    d = _dir("noint")
    _write(d, _pack("noint", intensities={}))
    exc = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "noint"}, d))
    assert exc.code == 21
    assert any("intensities" in f for f in exc.fields)


def test_unknown_judge_and_mode_refused():
    d = _dir("judge")
    _write(d, _pack("badjudge", judge="nope"))
    exc = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "badjudge"}, d))
    assert exc.code == 21 and any("judge" in f for f in exc.fields)

    d2 = _dir("mode")
    _write(d2, _pack("badmode", mode="http,wat"))
    exc2 = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "badmode"}, d2))
    assert exc2.code == 21 and any("mode" in f for f in exc2.fields)

    d3 = _dir("modeok")
    _write(d3, _pack("modeok", mode="http,cachebypass"))
    cfg, _ = scenarios.resolve({}, {"scenario": "modeok"}, d3)
    assert cfg["profiles"]["modeok"]["stages"][0]["mode"] == "http,cachebypass"


def test_scenario_with_profile_refused():
    d = _dir("conflict")
    _write(d, _pack("tiny"))
    exc = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "tiny", "profile": "smoke"}, d))
    assert exc.code == 21
    assert exc.fields == ["scenario: 不能与 --profile 同时使用"]


def test_pack_cannot_declare_allow_targets():
    data = _pack("sneaky", allow_targets=["evil.example"])
    exc = expect_raises(scenario_schema.ScenarioError,
                        lambda: scenario_schema.validate(data, source="sneaky.json"))
    assert any(f.startswith("allow_targets") for f in exc.fields)

    d = _dir("sneaky")
    _write(d, data)
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        packs = scenarios.load_all(d)
    assert packs == {}
    text = err.getvalue()
    assert "sneaky.json" in text and "allow_targets" in text

    exc2 = expect_raises(Refused, lambda: scenarios.resolve(
        {}, {"scenario": "sneaky"}, d))
    assert exc2.code == 21
    assert any("allow_targets" in f for f in exc2.fields)


# --------------------------------------------------------------------------- #
# schema 严格性
# --------------------------------------------------------------------------- #
def test_schema_identity_and_strict_keys():
    assert scenario_schema.validate(_pack("ok")) == []

    exc = expect_raises(scenario_schema.ScenarioError, lambda: scenario_schema.validate(
        _pack("v2", v=2), source="v2.json"))
    assert any(f.startswith("v:") for f in exc.fields)

    exc2 = expect_raises(scenario_schema.ScenarioError, lambda: scenario_schema.validate(
        _pack("other"), source="file-name.json"))
    assert any("name" in f for f in exc2.fields)

    mutations = (
        (lambda p: p.update({"limits": {}}), "limits"),
        (lambda p: p["report"].update({"extra": 1}), "report.extra"),
        (lambda p: p["paths"].update({"user": ["/u"]}), "paths.user"),
    )
    for mutate, field in mutations:
        p = _pack("x")
        mutate(p)
        e = expect_raises(scenario_schema.ScenarioError,
                          lambda p=p: scenario_schema.validate(p, source="x.json"))
        assert any(f.startswith(field) for f in e.fields), (field, e.fields)


if __name__ == "__main__":
    sys.exit(run([
        ("load_all/get", test_load_all_and_get),
        ("scenario_dir env", test_scenario_dir_env_override),
        ("load_all bad json -> stderr", test_load_all_skips_bad_json_with_stderr),
        ("resolve merge", test_resolve_merges_into_config),
        ("stage mode own wins", test_stage_mode_own_value_wins),
        ("explicit mode overrides stages", test_explicit_mode_overrides_all_stages),
        ("top-level budget merge", test_top_level_budget_merges_before_intensity),
        ("conns single stage", test_conns_collapses_to_single_stage),
        ("paths precedence", test_paths_precedence),
        ("missing intensity refused", test_missing_intensity_refused),
        ("pack no intensities refused", test_pack_without_intensities_refused),
        ("unknown judge/mode refused", test_unknown_judge_and_mode_refused),
        ("scenario+profile refused", test_scenario_with_profile_refused),
        ("allow_targets rejected", test_pack_cannot_declare_allow_targets),
        ("schema identity/strict", test_schema_identity_and_strict_keys),
    ]))