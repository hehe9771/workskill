#!/usr/bin/env python3
"""attack/lib/report_sections.py — 内置报告段落（注册到 lib.report.SECTIONS）。

段落接口：fn(ctx: dict) -> str（HTML 片段），ctx 由 lib.report.build_context 产出。
所有动态文本先 html.escape；缺失数据一律降级为「本次未采集到」，不得抛异常。
"""
import json

from .report import (_esc, _fmt_num, _pack_report, _warn, fill_placeholders,
                     section)

GENERIC_CONCLUSIONS = {
    "no_traffic": "本次没有采集到有效请求（{requests_total} 条），无法判断防护效果；请先确认目标可达，失败原因见证据段落。",
    "blocked_at_edge": "边缘防护生效：约 {blocked_rate_pct}% 的请求被拦截，源站没有承受这部分流量。",
    "reached_origin": "请求到达源站：约 {origin_reach_pct}% 的请求拿到正常响应（{ok_total}/{requests_total}），说明当前防护没有拦住这类流量。",
    "reached_origin_slow": "流量到达源站且响应明显变慢（p95 {p95_ms}ms），继续加压可能影响业务可用性。",
    "target_degraded": "目标开始返回 5xx（{server_err_rate_pct}%），继续加压会扩大故障，已停止。",
    "mixed": "结果混合：部分请求被挡、部分到达源站（回源 {origin_reach_pct}%），请结合状态码分布定位差异。",
    "connection_errors": "连接异常比例较高（{err_rate_pct}%），目标可能已拒绝新连接或触发保护。",
    "connections_held": "连接被长期持有：峰值 {peak_conns} 条并发连接没有立即被断开，连接超时/上限策略可以再收紧。",
    "waf_challenge": "WAF 在工作：{challenge_rate_pct}% 的请求命中挑战页，流量被停在边缘。",
    "no_waf_detected": "未发现 WAF 拦截迹象：{origin_reach_pct}% 的请求直达源站。",
    "cache_bypassable": "缓存可以被绕过：{origin_reach_pct}% 的请求直达源站。",
}

GENERIC_ADVICE = {
    "no_traffic": "确认网址、端口与网络连通性后重试。",
    "blocked_at_edge": "边缘防护工作正常；可继续评估正常用户的误伤率。",
    "reached_origin": "建议检查 WAF/限流规则是否覆盖该接口的访问频率维度。",
    "reached_origin_slow": "关注响应时间最长的接口，检查数据库与下游依赖的容量。",
    "target_degraded": "先在低峰期或预发环境复测，并检查应用层连接池与超时配置。",
    "mixed": "结合证据段落的状态码分布，定位哪些请求被挡、哪些进入源站。",
    "connection_errors": "目标可能已进入保护状态；建议在隔离环境复测以定位触发条件。",
    "connections_held": "调低 read_timeout/keepalive_timeout，限制单 IP 并发连接数。",
    "waf_challenge": "挑战页较多说明防护在工作；可评估挑战策略是否误伤真实用户。",
    "no_waf_detected": "建议启用 WAF 的 CC/访问频率规则，或确认流量是否绕过 CDN 直连源站。",
    "cache_bypassable": "源站需要自带的缓存与限流策略，不能只依赖 CDN。",
    "__default__": "结合证据段落复核本次结果，再决定是否复测。",
}

VERDICT_LABELS = {
    "no_traffic": "没有有效流量",
    "blocked_at_edge": "边缘防护有效",
    "reached_origin": "到达源站",
    "reached_origin_slow": "到达源站且变慢",
    "target_degraded": "目标已受影响",
    "mixed": "结果混合",
    "connection_errors": "连接异常",
    "connections_held": "连接被长期持有",
    "waf_challenge": "WAF 挑战页生效",
    "no_waf_detected": "未发现 WAF",
    "cache_bypassable": "缓存可绕过",
}

STOP_REASONS = {
    "budget": "触发预算上限，已自动停止",
    "killswitch:file": "本地急停开关（STOP 文件）",
    "killswitch:remote": "远端急停开关",
    "stop": "收到外部停止信号",
    "sentinel": "收到停止哨兵",
    "fd": "资源保护：文件描述符耗尽",
    "rss": "资源保护：内存占用超限",
    "resource:fd": "资源保护：文件描述符耗尽",
    "resource:rss": "资源保护：内存占用超限",
    "timeout": "阶段超时，已自动停止",
    "interrupted": "操作者中断（Ctrl-C）",
    "done": "正常完成",
}

_METRIC_ROWS = (
    ("ok_total", "成功请求", ""),
    ("err_total", "连接错误", ""),
    ("blocked_total", "被拦截", ""),
    ("challenge_total", "挑战页", ""),
    ("server_err_total", "服务端错误", ""),
    ("client_err_total", "客户端错误", ""),
    ("requests_total", "请求总数", ""),
    ("blocked_rate_pct", "被挡比例", "%"),
    ("challenge_rate_pct", "挑战页比例", "%"),
    ("origin_reach_pct", "回源比例", "%"),
    ("server_err_rate_pct", "服务端错误率", "%"),
    ("err_rate_pct", "错误率", "%"),
    ("p95_ms", "p95 延迟", "ms"),
    ("peak_conns", "峰值连接", ""),
)

_EVIDENCE_HEAD = ("阶段", "并发", "RPS", "时长(s)", "成功", "错误", "被挡",
                  "请求", "错误率(%)", "p95(ms)", "停止原因")


# --------------------------------------------------------------------------- #
# 段落内工具
# --------------------------------------------------------------------------- #
def _section_html(name, title, body):
    return '<section id="%s"><h2>%s</h2>%s</section>' % (_esc(name), _esc(title), body)


def _stop_text(reason):
    if reason is None:
        return "—"
    text = STOP_REASONS.get(str(reason))
    return text if text else str(reason)


def _show(value):
    """表格单元格：缺值显示 —，数字按 _fmt_num，其余 str。"""
    if value is None or value == "":
        return "—"
    if isinstance(value, (int, float)) and not isinstance(value, bool):
        return _fmt_num(value)
    return str(value)


def _as_int(value, bad=None, field=""):
    """样本计数转 int；非法值归 0 并记入 bad[field]，由调用方汇总后 WARN。"""
    if value is None or value == "":
        return 0
    try:
        return int(value)
    except (TypeError, ValueError):
        if bad is not None:
            bad[field] = bad.get(field, 0) + 1
        return 0


def _svg_curve(points):
    """points: [(t, ok, blocked)] → 两条 polyline 的 inline SVG（无外链）。"""
    width, height, pad = 640, 220, 36
    t0, t1 = points[0][0], points[-1][0]
    ymax = max([1] + [p[1] for p in points] + [p[2] for p in points])
    plot_w, plot_h = width - 2 * pad, height - 2 * pad

    def x_at(t):
        if t1 <= t0:
            return pad + plot_w / 2.0
        return pad + plot_w * (t - t0) / float(t1 - t0)

    def y_at(v):
        return pad + plot_h - plot_h * (v / float(ymax))

    def polyline(color, idx):
        coords = " ".join("%.1f,%.1f" % (x_at(p[0]), y_at(p[idx])) for p in points)
        return ('<polyline fill="none" stroke="%s" stroke-width="2" points="%s"/>'
                % (color, coords))

    return ('<svg viewBox="0 0 %d %d" role="img" aria-label="逐秒请求曲线">'
            '<rect x="%d" y="%d" width="%d" height="%d" fill="#fafafa" stroke="#d0d7de"/>'
            '<text x="%d" y="%d" font-size="11" fill="#57606a">%s</text>'
            '<text x="%d" y="%d" font-size="11" fill="#57606a">0</text>'
            '%s%s</svg>'
            % (width, height, pad, pad, plot_w, plot_h,
               pad, pad - 8, _esc(_fmt_num(ymax)),
               pad, pad + plot_h + 16,
               polyline("#2e7d32", 1), polyline("#c62828", 2)))


# --------------------------------------------------------------------------- #
# 内置段落
# --------------------------------------------------------------------------- #
@section("conclusion")
def conclusion(ctx):
    summary, verdict = ctx["summary"], ctx["verdict"]
    if not summary or not verdict:
        return _section_html("conclusion", "结论", "<p>本次未采集到</p>")
    texts = _pack_report(ctx["scenario"]).get("conclusions") or {}
    text = texts.get(verdict) if isinstance(texts, dict) else None
    if not isinstance(text, str) or not text.strip():
        text = GENERIC_CONCLUSIONS.get(verdict)
    if not text:
        text = "判定结果：%s；场景包未提供该结论的文案。" % verdict
    body = ['<p class="verdict">判定：<strong>%s</strong>（%s）</p>'
            % (_esc(VERDICT_LABELS.get(verdict, verdict)), _esc(verdict)),
            "<p>%s</p>" % fill_placeholders(_esc(text), ctx["metrics"])]
    if summary.get("stopped_reason"):
        body.append('<p class="muted">提前停止原因：%s</p>'
                    % _esc(_stop_text(summary.get("stopped_reason"))))
    return _section_html("conclusion", "结论", "".join(body))


@section("metrics")
def metrics(ctx):
    values = ctx["metrics"]
    rows = []
    for key, label, unit in _METRIC_ROWS:
        if values.get(key) is None:
            continue
        rows.append("<tr><th>%s</th><td>%s%s</td></tr>"
                    % (_esc(label), _esc(_fmt_num(values[key])), _esc(unit)))
    if not rows:
        return _section_html("metrics", "关键指标", "<p>本次未采集到</p>")
    table = ('<table><thead><tr><th>指标</th><th>数值</th></tr></thead>'
             "<tbody>%s</tbody></table>" % "".join(rows))
    return _section_html("metrics", "关键指标", table)


@section("curve")
def curve(ctx):
    buckets = {}
    bad_t, bad_count = 0, {}
    for row in ctx["samples"]:
        try:
            t = int(row.get("t"))
        except (TypeError, ValueError):
            bad_t += 1
            continue
        bucket = buckets.setdefault(t, [0, 0])
        bucket[0] += _as_int(row.get("ok"), bad_count, "ok")
        bucket[1] += _as_int(row.get("blocked"), bad_count, "blocked")
    if bad_t:
        _warn("曲线跳过 %d 行时间戳非法的样本" % bad_t)
    for field in sorted(bad_count):
        _warn("曲线字段 %s 有 %d 行非法值，已按 0 计" % (field, bad_count[field]))
    if not buckets:
        return _section_html("curve", "逐秒曲线", "<p>本次未采集到逐秒数据。</p>")
    points = [(t, value[0], value[1]) for t, value in sorted(buckets.items())]
    legend = ('<p class="muted">绿线 = 每秒成功请求（ok），红线 = 每秒被挡请求'
              "（blocked）；缺秒不补点。</p>")
    return _section_html("curve", "逐秒曲线", _svg_curve(points) + legend)


@section("evidence")
def evidence(ctx):
    blocks = []
    if ctx["stages"]:
        head = "".join("<th>%s</th>" % _esc(h) for h in _EVIDENCE_HEAD)
        rows = []
        for stage in ctx["stages"]:
            plan = stage.get("plan") if isinstance(stage.get("plan"), dict) else {}
            cells = [stage.get("_dir", ""), plan.get("conns"), plan.get("rps"),
                     plan.get("duration"), stage.get("ok_total"), stage.get("err_total"),
                     stage.get("blocked_total"), stage.get("requests_total"),
                     stage.get("err_rate_pct"), stage.get("p95_ms")]
            row = "".join("<td>%s</td>" % _esc(_show(c)) for c in cells)
            stop = stage.get("stop_reason")
            row += "<td>%s</td>" % _esc(_stop_text(stop) if stop else "—")
            rows.append("<tr>%s</tr>" % row)
        blocks.append("<h3>阶段明细</h3><table><thead><tr>%s</tr></thead>"
                      "<tbody>%s</tbody></table>" % (head, "".join(rows)))
    else:
        blocks.append("<p>阶段明细：本次未采集到</p>")
    status = ctx["summary"].get("status_counts")
    if isinstance(status, dict) and status:
        rows = "".join("<tr><td>%s</td><td>%s</td></tr>"
                       % (_esc(code), _esc(_show(count)))
                       for code, count in sorted(status.items(), key=lambda kv: str(kv[0])))
        blocks.append("<h3>状态码分布</h3><table><thead><tr><th>状态码</th><th>次数</th>"
                      "</tr></thead><tbody>%s</tbody></table>" % rows)
    else:
        blocks.append("<p>状态码分布：本次未采集到</p>")
    return _section_html("evidence", "证据", "".join(blocks))


@section("advice")
def advice(ctx):
    verdict = ctx["verdict"]
    if not ctx["summary"] or not verdict:
        return _section_html("advice", "建议", "<p>本次未采集到</p>")
    texts = _pack_report(ctx["scenario"]).get("advice") or {}
    text = texts.get(verdict) if isinstance(texts, dict) else None
    if not isinstance(text, str) or not text.strip():
        text = GENERIC_ADVICE.get(verdict) or GENERIC_ADVICE["__default__"]
    return _section_html("advice", "建议",
                         "<p>%s</p>" % fill_placeholders(_esc(text), ctx["metrics"]))


def _add_row(rows, label, value):
    if value is None or value == "" or value == [] or value == {}:
        return
    if not isinstance(value, str):
        value = json.dumps(value, ensure_ascii=False)
    rows.append("<tr><th>%s</th><td><code>%s</code></td></tr>" % (_esc(label), _esc(value)))


@section("appendix")
def appendix(ctx):
    summary = ctx["summary"]
    if not summary:
        return _section_html("appendix", "附录", "<p>本次未采集到</p>")
    plan = summary.get("plan") if isinstance(summary.get("plan"), dict) else {}
    target = plan.get("target") if isinstance(plan.get("target"), dict) else {}
    rows = []
    _add_row(rows, "run_id", summary.get("run_id"))
    if target.get("host"):
        if target.get("port") is not None and target.get("port") != "":
            endpoint = "%s:%s" % (target.get("host"), target.get("port"))
        else:
            endpoint = str(target.get("host"))
        _add_row(rows, "目标", endpoint)
    paths = plan.get("paths")
    if isinstance(paths, list) and paths:
        _add_row(rows, "请求路径", ", ".join(str(p) for p in paths))
    _add_row(rows, "计划指纹", plan.get("plan_hash"))
    identity = summary.get("scenario")
    if isinstance(identity, dict):
        _add_row(rows, "场景", "%s / %s" % (identity.get("name"), identity.get("intensity")))
    _add_row(rows, "审计文件", summary.get("audit_path"))
    _add_row(rows, "agent", summary.get("agents"))
    _add_row(rows, "预算", summary.get("budget"))
    if summary.get("stopped_reason"):
        _add_row(rows, "停止原因", _stop_text(summary.get("stopped_reason")))
    _add_row(rows, "运行目录", ctx.get("run_dir"))
    _add_row(rows, "报告生成时间", ctx.get("generated_at"))
    if not rows:
        return _section_html("appendix", "附录", "<p>本次未采集到</p>")
    return _section_html("appendix", "附录",
                         "<table><tbody>%s</tbody></table>" % "".join(rows))
