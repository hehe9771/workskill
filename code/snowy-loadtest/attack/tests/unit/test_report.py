#!/usr/bin/env python3
"""unit：HTML 报告（自包含、转义、占位符、曲线与部分数据降级）。"""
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

from harness import run  # noqa: E402
from lib import report  # noqa: E402

ROOT = tempfile.mkdtemp(prefix="attack-report-test-")
atexit.register(shutil.rmtree, ROOT, True)

SUMMARY = {
    "run_id": "t1",
    "plan": {"target": {"host": "x.invalid", "port": 443},
             "paths": ["/ok", "/<img src=x onerror=alert(1)>"],
             "plan_hash": "sha256:abc"},
    "ok_total": 90, "err_total": 1, "requests_total": 100, "blocked_total": 10,
    "challenge_total": 0, "server_err_total": 0, "client_err_total": 0,
    "blocked_rate_pct": 10.0, "challenge_rate_pct": 0.0, "origin_reach_pct": 90.0,
    "server_err_rate_pct": 0.0, "err_rate_pct": 1.0, "p95_ms": 5, "peak_conns": 10,
    "verdict": "reached_origin", "stopped_reason": None, "budget": {}, "agents": ["local"],
    "stages": [], "status_counts": {"200": 90}, "audit_path": "audit.jsonl",
}

STAGE = {
    "stage": 1, "attempt": 1,
    "plan": {"conns": 10, "rps": 100, "duration": 2, "modes": ["http"],
             "per_agent": [{"agent": "local", "conns": 10, "rps": 100}]},
    "elapsed_s": 2.0, "ok_total": 45, "err_total": 1, "bytes_total": 1000,
    "out_bytes_total": 0, "avg_rps": 22.5, "peak_rps": 30, "peak_conns": 10,
    "err_rate_pct": 2.17, "requests_total": 50, "challenge_total": 0,
    "challenge_rate_pct": 0.0, "origin_reach_pct": 90.0, "server_err_total": 0,
    "blocked_total": 4, "client_err_total": 0, "server_err_rate_pct": 0.0,
    "blocked_rate_pct": 8.0, "status_counts": {"200": 45, "403": 4, "0": 1},
    "p95_ms": 4, "shed_total": 0, "restarts": 0, "dropped_samples": 0,
    "workers": 1, "shards": 0, "agents_done": {"local": "done"},
    "interrupted": False, "stop_reason": None,
}

SCENARIO = {
    "v": 1, "name": "tiny", "title": "测试场景",
    "summary": "用于报告渲染测试。",
    "judge": "standard", "mode": "http",
    "report": {
        "sections": ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"],
        "conclusions": {
            "reached_origin": "防护缺口：{ok_total} 个请求成功命中，回源率 {origin_reach_pct}%，"
                              "被挡 {blocked_rate_pct}%，p95 {p95_ms}ms。",
        },
        "advice": {"reached_origin": "建议检查 WAF 规则是否覆盖该接口。"},
    },
}

SAMPLES = [
    {"t": 1000, "stage": 1, "attempt": 1, "agent": "local", "ok": 10, "err": 0,
     "blocked": 1, "bytes": 100},
    {"t": 1001, "stage": 1, "attempt": 1, "agent": "local", "ok": 20, "err": 0,
     "blocked": 2, "bytes": 200},
    {"t": 1002, "stage": 1, "attempt": 1, "agent": "local", "ok": 15, "err": 1,
     "blocked": 1, "bytes": 150},
]


def _write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False)
    return path


def _make_run(tag, summary=SUMMARY, stages=None, samples=None):
    """构造 run 目录：summary.json + 每个 stage 的 summary.json + 可选 samples.jsonl。"""
    run_dir = os.path.join(ROOT, tag)
    os.makedirs(run_dir)
    if summary is not None:
        _write_json(os.path.join(run_dir, "summary.json"), dict(summary))
    stage_dirs = []
    for idx, stage in enumerate(stages or []):
        conns = (stage.get("plan") or {}).get("conns", 1)
        stage_dir = os.path.join(run_dir, "stage-%02d-conns%d" % (idx + 1, conns))
        os.makedirs(stage_dir)
        _write_json(os.path.join(stage_dir, "summary.json"), dict(stage))
        stage_dirs.append(stage_dir)
    if samples:
        target = stage_dirs[0] if stage_dirs else os.path.join(run_dir, "stage-01-conns1")
        if not os.path.isdir(target):
            os.makedirs(target)
        with open(os.path.join(target, "samples.jsonl"), "w", encoding="utf-8") as fh:
            for row in samples:
                fh.write(json.dumps(row, ensure_ascii=False) + "\n")
    return run_dir


def _read(path):
    with open(path, "r", encoding="utf-8") as fh:
        return fh.read()


def _render(tag, summary=SUMMARY, stages=None, samples=None, scenario=SCENARIO):
    run_dir = _make_run(tag, summary=summary, stages=stages, samples=samples)
    return run_dir, report.generate_report(run_dir, scenario)


# --------------------------------------------------------------------------- #
def test_generates_self_contained_html():
    run_dir, path = _render("normal", stages=[STAGE])
    assert os.path.isabs(path) and os.path.exists(path)
    assert os.path.dirname(path) == os.path.abspath(run_dir)
    text = _read(path)
    assert "<!doctype html>" in text
    assert "<html" in text and 'lang="zh-CN"' in text
    assert '<meta charset="utf-8">' in text
    assert "<style>" in text
    assert "测试场景" in text
    for sid in ("conclusion", "metrics", "curve", "evidence", "advice", "appendix"):
        assert 'id="%s"' % sid in text, sid
    assert 'href="http' not in text and 'src="http' not in text


def test_escapes_dynamic_text():
    _run_dir, path = _render("escape", stages=[STAGE])
    text = _read(path)
    assert "&lt;img src=x onerror=alert(1)&gt;" in text
    assert "<img src=x" not in text


def test_scenario_placeholders_replaced():
    _run_dir, path = _render("placeholder", stages=[STAGE])
    text = _read(path)
    assert "{ok_total}" not in text and "{p95_ms}" not in text
    assert "90 个请求成功命中" in text
    assert "回源率 90%" in text
    assert "被挡 10%" in text
    assert "p95 5ms" in text


def test_partial_data_degrades():
    _run_dir, path = _render("partial", stages=None, scenario=None)
    text = _read(path)
    assert "本次未采集到" in text
    assert "本次未采集到逐秒数据。" in text
    assert "{ok_total}" not in text and "{requests_total}" not in text
    assert "90/100" in text

    empty = os.path.join(ROOT, "empty")
    os.makedirs(empty)
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        empty_path = report.generate_report(empty)
    assert os.path.exists(empty_path)
    assert "本次未采集到" in _read(empty_path)


def test_curve_renders_svg_polylines():
    _run_dir, path = _render("curve", stages=[STAGE], samples=SAMPLES)
    text = _read(path)
    assert "<svg" in text
    assert text.count("<polyline") == 2
    assert "本次未采集到逐秒数据。" not in text


def test_unknown_placeholder_and_section():
    scenario = {
        "v": 1, "name": "tiny", "title": "测试场景",
        "report": {
            "sections": ["conclusion", "not_a_section", "metrics"],
            "conclusions": {"reached_origin": "未知指标 {fire_rate} 原样保留。"},
            "advice": {},
        },
    }
    run_dir = _make_run("unknown", stages=[STAGE])
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        path = report.generate_report(run_dir, scenario)
    text = _read(path)
    assert "{fire_rate}" in text
    stderr = err.getvalue()
    assert "[report] WARN 未知占位符" in stderr
    assert "未知段落" in stderr
    assert "not_a_section" not in text
    assert 'id="conclusion"' in text and 'id="metrics"' in text
    assert 'id="curve"' in text


def test_illegal_utf8_samples_do_not_crash():
    run_dir = _make_run("badutf8", stages=[STAGE])
    good = json.dumps(SAMPLES[0], ensure_ascii=False)
    with open(os.path.join(run_dir, "stage-01-conns10", "samples.jsonl"), "wb") as fh:
        fh.write(good.encode("utf-8") + b"\n")
        fh.write(b"\xff\xfe\xfd not utf-8\n")
        fh.write(json.dumps(SAMPLES[1], ensure_ascii=False).encode("utf-8") + b"\n")
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        path = report.generate_report(run_dir, SCENARIO)
    text = _read(path)
    assert 'id="curve"' in text
    assert text.count("<polyline") == 2          # 坏字节之前的好样本仍被画出
    assert "编码非法" in err.getvalue()


def test_bad_sample_fields_warn_once():
    samples = [
        {"t": 1000, "ok": 10, "blocked": 1},
        {"t": "not-a-second", "ok": 1, "blocked": 0},
        {"t": 1001, "ok": "abc", "blocked": None},
        {"t": 1002, "ok": 5, "blocked": "x"},
    ]
    run_dir = _make_run("badfields", stages=[STAGE], samples=samples)
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        path = report.generate_report(run_dir, SCENARIO)
    stderr = err.getvalue()
    assert "时间戳非法" in stderr and "1 行" in stderr
    assert "字段 ok 有 1 行非法值" in stderr
    assert "字段 blocked 有 1 行非法值" in stderr
    assert stderr.count("时间戳非法") == 1        # 汇总一次，不逐行刷屏
    assert _read(path).count("<polyline") == 2


def test_section_failure_isolated():
    @report.section("boom")
    def boom(ctx):
        raise RuntimeError("故意炸")

    run_dir = _make_run("boom", stages=[STAGE])
    scenario = {"v": 1, "name": "tiny", "title": "测试场景",
                "report": {"sections": ["boom", "conclusion"]}}
    err = io.StringIO()
    try:
        with contextlib.redirect_stderr(err):
            path = report.generate_report(run_dir, scenario)
    finally:
        del report.SECTIONS["boom"]
    text = _read(path)
    assert 'id="boom"' in text and "本节生成失败" in text
    assert 'id="conclusion"' in text and "请求到达源站" in text   # 通用文案兜底
    assert "故意炸" in err.getvalue()


def test_stage_dir_without_summary_degrades():
    run_dir = _make_run("nostagesummary", stages=[STAGE])
    os.remove(os.path.join(run_dir, "stage-01-conns10", "summary.json"))
    err = io.StringIO()
    with contextlib.redirect_stderr(err):
        path = report.generate_report(run_dir, SCENARIO)
    text = _read(path)
    assert "本次未采集到" in text
    assert "阶段明细：本次未采集到" in text
    assert 'id="conclusion"' in text
    assert "缺少阶段汇总" in err.getvalue()


def test_appendix_target_without_port():
    summary = dict(SUMMARY)
    summary["plan"] = {"target": {"host": "x.invalid"}, "paths": ["/ok"],
                       "plan_hash": "sha256:abc"}
    _run_dir, path = _render("noport", summary=summary, stages=[STAGE])
    text = _read(path)
    assert "x.invalid:None" not in text
    assert "<code>x.invalid</code>" in text


if __name__ == "__main__":
    sys.exit(run([
        ("自包含 HTML", test_generates_self_contained_html),
        ("动态文本转义", test_escapes_dynamic_text),
        ("占位符替换", test_scenario_placeholders_replaced),
        ("部分数据降级", test_partial_data_degrades),
        ("SVG 曲线", test_curve_renders_svg_polylines),
        ("未知占位符/段落", test_unknown_placeholder_and_section),
        ("非法 UTF-8 样本不崩", test_illegal_utf8_samples_do_not_crash),
        ("坏样本字段 WARN 一次", test_bad_sample_fields_warn_once),
        ("段落异常隔离", test_section_failure_isolated),
        ("stage 缺 summary 降级", test_stage_dir_without_summary_degrades),
        ("附录目标无端口", test_appendix_target_without_port),
    ]))
