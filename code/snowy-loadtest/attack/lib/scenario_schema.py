#!/usr/bin/env python3
"""attack/lib/scenario_schema.py — 场景包（v1）先验校验。

安全边界：场景包不能改写 allow_targets / limits / agents / target。
键白名单之外一律拒绝，错误写进 ScenarioError.fields（字段路径）。
health / budget 的取值区间复用 lib.schema，与 init.json 保持同一口径。
"""
import os

from . import schema as cfg_schema

NAME_PLACEHOLDER = "<scenario>"

ALLOWED_KEYS = {"v", "name", "title", "summary", "risk_note", "judge", "mode",
                "paths", "intensities", "health", "budget", "report"}
REPORT_KEYS = {"sections", "conclusions", "advice"}
PATH_KEYS = {"default"}
INTENSITY_KEYS = {"budget", "stages"}
STAGE_KEYS = {"conns", "rps", "duration", "mode"}


class ScenarioError(Exception):
    """场景包校验失败：.fields 是字段路径列表。"""

    def __init__(self, fields):
        self.fields = list(fields)
        super(ScenarioError, self).__init__(
            "场景包校验失败: " + "; ".join(self.fields))


def _is_int(v):
    return isinstance(v, int) and not isinstance(v, bool)


def _is_num(v):
    return isinstance(v, (int, float)) and not isinstance(v, bool)


def _mode_parts(mode):
    """mode 允许逗号分隔的组合，返回去空后的分量列表。"""
    return [p.strip() for p in mode.split(",") if p.strip()]


def _source_stem(source):
    """把 source（通常是文件路径）归一成文件名主干；占位符则不校验。"""
    if source is None or source == NAME_PLACEHOLDER:
        return None
    stem = os.path.splitext(os.path.basename(str(source)))[0]
    return stem or None


def _remap(field, key, text):
    """把 schema 的 'health.x: ...' 前缀换成场景包里的字段路径。"""
    if text == key:
        return field
    if text.startswith(key + ".") or text.startswith(key + "["):
        return field + text[len(key):]
    return field + ": " + text


def _check_via_config(errors, warnings, field, key, value):
    """复用 init.json 的 health/budget 类型与区间校验。"""
    if not isinstance(value, dict):
        errors.append(field + ": 应为对象")
        return
    try:
        warns = cfg_schema.validate({key: value})
    except cfg_schema.SchemaError as exc:
        errors.extend(_remap(field, key, f) for f in exc.fields)
        return
    warnings.extend(_remap(field, key, w) for w in warns)


def _check_top_keys(errors, data):
    for key in data:
        if key not in ALLOWED_KEYS:
            errors.append("%s: 未知键（场景包不允许声明）" % key)


def _check_identity(errors, data, source):
    if "v" not in data:
        errors.append("v: 缺失（必须为 1）")
    elif not _is_int(data["v"]) or data["v"] != 1:
        errors.append("v: 必须为 1，当前 %r" % (data["v"],))

    name = data.get("name")
    if not isinstance(name, str) or not name.strip():
        errors.append("name: 必须是非空字符串")
        return
    expected = _source_stem(source)
    if expected is not None and name != expected:
        errors.append("name: 必须与文件名一致（%r != %r）" % (name, expected))


def _check_text_fields(errors, data):
    for key in ("title", "summary", "risk_note"):
        if key in data and not isinstance(data[key], str):
            errors.append(key + ": 必须是字符串")
    for key in ("judge", "mode"):
        if key not in data:
            errors.append(key + ": 缺失")
        elif not isinstance(data[key], str) or not data[key].strip():
            errors.append(key + ": 必须是非空字符串")
    mode = data.get("mode")
    if isinstance(mode, str) and mode.strip() and not _mode_parts(mode):
        errors.append("mode: 必须包含至少一个模式名")


def _check_paths(errors, paths):
    if not isinstance(paths, dict):
        errors.append("paths: 必须是对象（只允许 default）")
        return
    for key in paths:
        if key not in PATH_KEYS:
            errors.append("paths.%s: 未知键（只允许 default）" % key)
    if "default" not in paths:
        errors.append("paths.default: 缺失")
        return
    default = paths["default"]
    if not isinstance(default, list) or not default:
        errors.append("paths.default: 必须是非空字符串列表")
        return
    for idx, item in enumerate(default):
        if not isinstance(item, str) or not item.strip():
            errors.append("paths.default[%d]: 必须是非空字符串" % idx)


def _check_stage(errors, field, stage):
    if not isinstance(stage, dict):
        errors.append(field + ": 应为对象")
        return
    for key in stage:
        if key not in STAGE_KEYS:
            errors.append("%s.%s: 未知键（只允许 conns/rps/duration/mode）"
                          % (field, key))
    if "conns" not in stage:
        errors.append(field + ".conns: 缺失")
    elif not _is_int(stage["conns"]) or stage["conns"] <= 0:
        errors.append(field + ".conns: 必须是正整数，当前 %r" % (stage["conns"],))
    if "rps" in stage and (not _is_num(stage["rps"]) or stage["rps"] < 0):
        errors.append(field + ".rps: 必须 >= 0，当前 %r" % (stage["rps"],))
    if "duration" in stage and (not _is_num(stage["duration"])
                                or stage["duration"] <= 0):
        errors.append(field + ".duration: 必须 > 0，当前 %r"
                      % (stage["duration"],))
    if "mode" in stage:
        mode = stage["mode"]
        if not isinstance(mode, str) or not _mode_parts(mode):
            errors.append(field + ".mode: 必须是非空模式字符串，当前 %r"
                          % (mode,))


def _check_intensities(errors, warnings, intensities):
    if not isinstance(intensities, dict) or not intensities:
        errors.append("intensities: 必须是非空对象")
        return
    for name, spec in intensities.items():
        if not isinstance(name, str) or not name.strip():
            errors.append("intensities: 力度名必须是非空字符串")
            continue
        field = "intensities.%s" % name
        if not isinstance(spec, dict):
            errors.append(field + ": 应为对象")
            continue
        for key in spec:
            if key not in INTENSITY_KEYS:
                errors.append("%s.%s: 未知键（只允许 budget/stages）"
                              % (field, key))
        if "budget" in spec:
            _check_via_config(errors, warnings, field + ".budget", "budget",
                              spec["budget"])
        if "stages" not in spec:
            errors.append(field + ".stages: 缺失")
            continue
        stages = spec["stages"]
        if not isinstance(stages, list) or not stages:
            errors.append(field + ".stages: 必须是非空列表")
            continue
        for idx, stage in enumerate(stages):
            _check_stage(errors, "%s.stages[%d]" % (field, idx), stage)


def _check_report(errors, report):
    if report is None:
        return
    if not isinstance(report, dict):
        errors.append("report: 应为对象")
        return
    for key in report:
        if key not in REPORT_KEYS:
            errors.append("report.%s: 未知键（只允许 sections/conclusions/advice）"
                          % key)
    if "sections" in report:
        sections = report["sections"]
        if not isinstance(sections, list) or not all(
                isinstance(s, str) and s.strip() for s in sections):
            errors.append("report.sections: 必须是字符串列表")
    for key in ("conclusions", "advice"):
        if key not in report:
            continue
        section = report[key]
        if not isinstance(section, dict):
            errors.append("report.%s: 应为对象" % key)
            continue
        for name, text in section.items():
            if not isinstance(name, str) or not isinstance(text, str):
                errors.append("report.%s.%s: 键与值都必须是字符串"
                              % (key, name))


def validate(data, source=NAME_PLACEHOLDER):
    """校验场景包；返回 warnings，错误抛 ScenarioError（.fields 是字段路径）。"""
    if not isinstance(data, dict):
        raise ScenarioError(["<root>: 场景包必须是 JSON 对象"])

    errors, warnings = [], []
    _check_top_keys(errors, data)
    _check_identity(errors, data, source)
    _check_text_fields(errors, data)
    if "paths" not in data:
        errors.append("paths: 缺失")
    else:
        _check_paths(errors, data["paths"])
    if "intensities" not in data:
        errors.append("intensities: 缺失")
    else:
        _check_intensities(errors, warnings, data["intensities"])
    if "health" in data:
        _check_via_config(errors, warnings, "health", "health", data["health"])
    if "budget" in data:
        _check_via_config(errors, warnings, "budget", "budget", data["budget"])
    _check_report(errors, data.get("report"))

    if errors:
        raise ScenarioError(errors)
    return warnings