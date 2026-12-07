#!/usr/bin/env python3
"""attack/lib/report.py — 自包含 HTML 体检报告。

输入 run_dir（summary.json + stage-*/summary.json + samples.jsonl）与场景包；
输出 <run_dir>/report.html。报告零外链、所有动态文本先 html.escape。

扩展点：`@section("name")` 注册段落，函数签名 fn(ctx) -> HTML 片段；
场景包用 report.sections 声明渲染顺序，未声明的内置段落按默认顺序补齐，
未知段落名 WARN 后跳过；单个段落抛异常时该段显示「本节生成失败」，不影响整份报告。
内置段落实现在 lib/report_sections.py（本文件末尾导入即注册）。

降级规则：缺 summary.json / stage-*/summary.json / 字段缺失 / 无 samples 时，
对应内容显示「本次未采集到」（曲线为「本次未采集到逐秒数据。」），绝不抛异常。
"""
import glob
import html as html_mod
import json
import os
import re
import sys
import time

DEFAULT_SECTIONS = ["conclusion", "metrics", "curve", "evidence", "advice", "appendix"]

PLACEHOLDER_WHITELIST = frozenset([
    "blocked_rate_pct", "challenge_rate_pct", "origin_reach_pct",
    "server_err_rate_pct", "err_rate_pct", "peak_conns", "p95_ms",
    "ok_total", "requests_total",
])
_PLACEHOLDER_RE = re.compile(r"\{([A-Za-z_][A-Za-z0-9_]*)\}")

_COUNT_KEYS = ("ok_total", "err_total", "blocked_total", "challenge_total",
               "server_err_total", "client_err_total", "requests_total")
_NUM_KEYS = _COUNT_KEYS + ("blocked_rate_pct", "challenge_rate_pct",
                           "origin_reach_pct", "server_err_rate_pct",
                           "err_rate_pct", "p95_ms", "peak_conns")

SECTIONS = {}


# --------------------------------------------------------------------------- #
# 段落注册表与通用工具
# --------------------------------------------------------------------------- #
def section(name):
    """装饰器：把 fn(ctx) -> HTML 片段 注册为报告段落 name。"""
    def deco(fn):
        SECTIONS[name] = fn
        return fn
    return deco


def _warn(msg):
    sys.stderr.write("[report] WARN %s\n" % msg)
    sys.stderr.flush()


def _is_num(value):
    return isinstance(value, (int, float)) and not isinstance(value, bool)


def _esc(value):
    return html_mod.escape(str(value))


def _fmt_num(value):
    """数字转展示文本：整数不带小数点，浮点最多两位且去尾零。"""
    if isinstance(value, bool):
        return str(value)
    if isinstance(value, int):
        return str(value)
    if isinstance(value, float):
        if value == int(value):
            return str(int(value))
        return ("%.2f" % value).rstrip("0").rstrip(".")
    return str(value)


def fill_placeholders(text, metrics):
    """text 必须已 html.escape；白名单占位符替换，未知/缺值原样保留并 WARN。"""
    def repl(match):
        name = match.group(1)
        if name not in PLACEHOLDER_WHITELIST:
            _warn("未知占位符 {%s}（已原样保留）" % name)
            return match.group(0)
        if metrics.get(name) is None:
            _warn("占位符 {%s} 缺少指标值（已原样保留）" % name)
            return match.group(0)
        return _esc(_fmt_num(metrics[name]))
    return _PLACEHOLDER_RE.sub(repl, text)


def _pack_report(scenario):
    """从场景包里取 report 块；没有或不合法返回空字典。"""
    if not isinstance(scenario, dict):
        return {}
    block = scenario.get("report")
    return block if isinstance(block, dict) else {}


# --------------------------------------------------------------------------- #
# 上下文：读 run 产物（缺失一律降级，不抛异常）
# --------------------------------------------------------------------------- #
def _load_json(path):
    try:
        with open(path, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    except (IOError, ValueError) as exc:
        _warn("读取失败 %s: %s" % (path, exc))
        return None
    if not isinstance(data, dict):
        _warn("内容不是 JSON 对象 %s" % path)
        return None
    return data


def _load_samples(path):
    """逐行解析 samples.jsonl；坏行/坏编码只 WARN 并跳过，绝不让报告崩溃。"""
    rows = []
    if not os.path.exists(path):      # 缺 samples 是短阶段/中断的正常形态
        return rows
    try:
        with open(path, "rb") as fh:
            raw = fh.read()
    except IOError as exc:
        _warn("读取样本失败 %s: %s" % (path, exc))
        return rows
    bad_json = 0
    try:
        text = raw.decode("utf-8")
    except UnicodeDecodeError as exc:
        # 非法 UTF-8：整份文件降级，只取能安全解码的前缀，避免 UnicodeDecodeError 逃逸
        _warn("样本文件编码非法 %s: %s（仅使用可解码前缀）" % (path, exc))
        text = raw[:exc.start].decode("utf-8", "ignore")
    for line in text.splitlines():
        line = line.strip()
        if not line:
            continue
        try:
            row = json.loads(line)
        except ValueError:
            bad_json += 1
            continue
        if isinstance(row, dict):
            rows.append(row)
    if bad_json:
        _warn("跳过 %d 行坏样本 %s" % (bad_json, path))
    return rows


def _sum_stages(stages, key):
    values = [s.get(key) for s in stages if _is_num(s.get(key))]
    return sum(values) if values else None


def _max_stages(stages, key):
    values = [s.get(key) for s in stages if _is_num(s.get(key))]
    return max(values) if values else None


def _derive_metrics(summary, stages):
    """summary 优先；缺的计数用 stage 汇总兜底；比率缺了按计数推导。"""
    metrics = {}
    if isinstance(summary, dict):
        for key in _NUM_KEYS:
            if _is_num(summary.get(key)):
                metrics[key] = summary[key]
    for key in _COUNT_KEYS:
        if key not in metrics:
            value = _sum_stages(stages, key)
            if value is not None:
                metrics[key] = value
    for key in ("p95_ms", "peak_conns"):
        if key not in metrics:
            value = _max_stages(stages, key)
            if value is not None:
                metrics[key] = value
    if "requests_total" not in metrics:
        counts = [metrics.get(k) for k in ("ok_total", "err_total", "server_err_total",
                                           "blocked_total", "client_err_total",
                                           "challenge_total") if metrics.get(k) is not None]
        if counts:
            metrics["requests_total"] = sum(counts)
    requests = metrics.get("requests_total") or 0
    if requests:
        def pct(total):
            return round(100.0 * (total or 0) / requests, 2)
        metrics.setdefault("blocked_rate_pct", pct(metrics.get("blocked_total")))
        metrics.setdefault("challenge_rate_pct", pct(metrics.get("challenge_total")))
        metrics.setdefault("server_err_rate_pct", pct(metrics.get("server_err_total")))
        reachable = ((metrics.get("ok_total") or 0) + (metrics.get("server_err_total") or 0)
                     + (metrics.get("client_err_total") or 0))
        metrics.setdefault("origin_reach_pct", pct(reachable))
    if "err_rate_pct" not in metrics:
        ok, err = metrics.get("ok_total") or 0, metrics.get("err_total") or 0
        if ok or err:
            metrics["err_rate_pct"] = round(100.0 * err / max(1, ok + err), 2)
    return metrics


def build_context(run_dir, scenario=None):
    """读 summary.json、stage-*/summary.json、samples.jsonl，组装段落上下文。"""
    run_dir = os.path.abspath(run_dir)
    summary = _load_json(os.path.join(run_dir, "summary.json")) or {}
    stages = []
    for stage_dir in sorted(glob.glob(os.path.join(run_dir, "stage-*"))):
        if not os.path.isdir(stage_dir):
            continue
        stage_summary = os.path.join(stage_dir, "summary.json")
        if not os.path.exists(stage_summary):
            _warn("缺少阶段汇总 %s" % os.path.basename(stage_dir))
            continue
        data = _load_json(stage_summary)
        if data is None:
            continue
        data = dict(data)
        data["_dir"] = os.path.basename(stage_dir)
        stages.append(data)
    samples_path = os.path.join(run_dir, "samples.jsonl")
    if os.path.exists(samples_path):
        samples = _load_samples(samples_path)
    else:
        samples = []
        for stage_dir in sorted(glob.glob(os.path.join(run_dir, "stage-*"))):
            samples.extend(_load_samples(os.path.join(stage_dir, "samples.jsonl")))
    verdict = summary.get("verdict")
    return {
        "run_dir": run_dir,
        "summary": summary,
        "stages": stages,
        "samples": samples,
        "scenario": scenario if isinstance(scenario, dict) else None,
        "metrics": _derive_metrics(summary, stages),
        "verdict": verdict if isinstance(verdict, str) and verdict else None,
        "generated_at": time.strftime("%Y-%m-%d %H:%M:%S"),
    }


# --------------------------------------------------------------------------- #
# 文档组装
# --------------------------------------------------------------------------- #
_CSS = """
:root { color-scheme: light; }
body { margin: 0; padding: 24px; font-family: -apple-system, "Segoe UI", "Microsoft YaHei", sans-serif;
       color: #1f2328; background: #f6f8fa; line-height: 1.6; }
header, main, footer { max-width: 960px; margin: 0 auto; }
header { margin-bottom: 16px; }
h1 { font-size: 24px; margin: 0 0 4px; }
h2 { font-size: 18px; margin: 0 0 12px; border-left: 4px solid #0969da; padding-left: 8px; }
h3 { font-size: 15px; margin: 16px 0 8px; }
section { background: #fff; border: 1px solid #d0d7de; border-radius: 8px;
          padding: 16px 20px; margin-bottom: 16px; }
table { border-collapse: collapse; width: 100%; }
th, td { text-align: left; padding: 6px 8px; border-bottom: 1px solid #eaeef2; font-size: 14px; }
th { color: #57606a; font-weight: 600; }
.verdict strong { font-size: 16px; }
.muted { color: #57606a; font-size: 13px; }
footer { margin-top: 24px; color: #8c959f; font-size: 12px; }
code { font-family: Consolas, "Courier New", monospace; font-size: 13px; word-break: break-all; }
svg { max-width: 100%; height: auto; }
"""


def _page_title(ctx):
    scenario = ctx["scenario"] or {}
    title = scenario.get("title")
    if isinstance(title, str) and title.strip():
        return title
    return "攻击体检报告"


def _header_html(ctx):
    scenario = ctx["scenario"] or {}
    meta = []
    summary_text = scenario.get("summary")
    if isinstance(summary_text, str) and summary_text.strip():
        meta.append(_esc(summary_text))
    run_id = ctx["summary"].get("run_id")
    if run_id:
        meta.append("run_id：%s" % _esc(run_id))
    meta.append("生成于 %s" % _esc(ctx["generated_at"]))
    return ('<header><h1>%s</h1><p class="muted">%s</p></header>'
            % (_esc(_page_title(ctx)), " · ".join(meta)))


def _section_order(scenario):
    """场景声明的顺序优先，未声明的内置段落按默认顺序补齐；未知段落 WARN 跳过。"""
    order, seen = [], set()
    declared = _pack_report(scenario).get("sections")
    if isinstance(declared, list):
        for name in declared:
            if not isinstance(name, str):
                continue
            if name not in SECTIONS:
                _warn("未知段落 %r（已跳过）" % name)
                continue
            if name not in seen:
                order.append(name)
                seen.add(name)
    for name in DEFAULT_SECTIONS:
        if name in SECTIONS and name not in seen:
            order.append(name)
            seen.add(name)
    return order


def _render_document(ctx, parts):
    return ('<!doctype html>\n'
            '<html lang="zh-CN">\n'
            '<head>\n'
            '<meta charset="utf-8">\n'
            '<meta name="viewport" content="width=device-width, initial-scale=1">\n'
            '<title>' + _esc(_page_title(ctx)) + '</title>\n'
            '<style>\n' + _CSS + '\n</style>\n'
            '</head>\n'
            '<body>\n' + _header_html(ctx) + '\n'
            '<main>\n' + "\n".join(parts) + '\n</main>\n'
            '<footer>attack 体检报告 · 本文件自包含、无外链</footer>\n'
            '</body>\n</html>\n')


def generate_report(run_dir, scenario=None, out_path=None):
    """生成自包含 HTML 报告，默认写 <run_dir>/report.html，返回绝对路径。"""
    run_dir = os.path.abspath(run_dir)
    ctx = build_context(run_dir, scenario)
    parts = []
    for name in _section_order(ctx["scenario"]):
        fn = SECTIONS[name]
        try:
            parts.append(fn(ctx))
        except Exception as exc:  # noqa: BLE001 - 单段失败不能拖垮整份报告
            _warn("段落 %r 生成失败: %s: %s" % (name, type(exc).__name__, exc))
            parts.append('<section id="%s"><h2>%s</h2><p>本节生成失败</p></section>'
                         % (_esc(name), _esc(name)))
    document = _render_document(ctx, parts)
    path = os.path.abspath(out_path or os.path.join(run_dir, "report.html"))
    parent = os.path.dirname(path)
    if parent and not os.path.isdir(parent):
        os.makedirs(parent, exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        fh.write(document)
    return path


from . import report_sections as _report_sections  # noqa: E402,F401 - 导入即注册内置段落
