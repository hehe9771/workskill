#!/usr/bin/env python3
"""attack/controller.py — 专家 CLI：参数解析 + 退出码映射（薄适配层）。

一次 run 的编排在 lib/core/run.py（execute_run / preview_plan）；这里只负责：
  * 把 argparse 结果映射成 options
  * dry-run 输出计划
  * 把 Refused / AgentStartError / ResumeError 映射成退出码与终端文案

退出码：0 成功 / 4 收尾有残留 / 21 schema 错 / 22 窗口外 / 23 协议版本不符 /
        24 agent 起不来 / 25 续跑目标已完成或不存在 / 20 目标未授权
"""
import argparse
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from lib import scenarios  # noqa: E402
from lib.core import (AgentStartError, Refused, ResumeError,  # noqa: E402
                      execute_run, preview_plan)
from lib.core.reporters import ConsoleReporter  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
DEFAULT_INIT = os.path.join(HERE, "conf", "init.json")


def _out(msg):
    print(msg, flush=True)


def _err(msg):
    sys.stderr.write(msg + "\n")
    sys.stderr.flush()


# --------------------------------------------------------------------------- #
# CRITICAL: controller 是薄适配层，不要在这里放业务逻辑
# --------------------------------------------------------------------------- #
def parse_args(argv=None):
    ap = argparse.ArgumentParser(description="attack controller：控制面")
    ap.add_argument("--init", default=DEFAULT_INIT)
    ap.add_argument("--profile", default=None)
    ap.add_argument("--scenario", default=None, help="场景包名（见 scenarios/）")
    ap.add_argument("--intensity", default=None,
                    help="场景力度（合法性由 scenarios.resolve 统一校验）")
    ap.add_argument("--html-report", dest="html_report", action="store_true",
                    help="运行结束后生成 report.html")
    ap.add_argument("--target", default=None)
    ap.add_argument("--mode", default=None)
    ap.add_argument("--method", default=None)
    ap.add_argument("--conns", type=int, default=None)
    ap.add_argument("--rps", type=float, default=None)
    ap.add_argument("--duration", type=float, default=None)
    ap.add_argument("--paths", nargs="*", default=None)
    ap.add_argument("--out", default=None)
    ap.add_argument("--resume", default=None, help="续跑某个 run_id")
    ap.add_argument("--allow", action="append", default=None)
    ap.add_argument("--i-own-target", dest="ack", action="store_true")
    ap.add_argument("--force-window", action="store_true")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--no-cooldown", action="store_true")
    ap.add_argument("--workers", type=int, default=None)
    ap.add_argument("--pipeline", type=int, default=None)
    ap.add_argument("--spoof-xff", action="store_true")
    ap.add_argument("--read-mode", choices=("none", "header", "body"), default=None)
    ap.add_argument("--tls-profile", default=None,
                    help="TLS 指纹档位: python/chrome/firefox/safari")
    ap.add_argument("--h2-streams", type=int, default=None, help="http2 每连接并发流数")
    ap.add_argument("--connect-timeout", type=float, default=None)
    ap.add_argument("--read-timeout", type=float, default=None)
    ap.add_argument("--error-backoff", type=float, default=None)
    ap.add_argument("--conns-div", type=int, default=1, help="已退役，收到只 WARN")
    ap.add_argument("--procs", type=int, default=None, help="v1 兼容：等价 --workers")
    ap.add_argument("--body-size", type=int, default=None)
    ap.add_argument("--payload-size", type=int, default=None)
    ap.add_argument("--range-count", type=int, default=None)
    ap.add_argument("--gzip-bomb", action="store_true")
    return ap.parse_args(argv)


def _options(args):
    """argparse 结果 → 核心 options（plan overrides + 执行相关键）。"""
    return {
        "target": args.target, "mode": args.mode, "method": args.method,
        "conns": args.conns, "rps": args.rps, "duration": args.duration,
        "paths": args.paths, "out": args.out, "profile": args.profile,
        "scenario": args.scenario, "intensity": args.intensity,
        "html_report": args.html_report,
        "workers": args.workers if args.workers is not None else args.procs,
        "tls_profile": args.tls_profile, "h2_streams": args.h2_streams,
        "pipeline": args.pipeline,
        "spoof_xff": args.spoof_xff or None, "read_mode": args.read_mode,
        "connect_timeout": args.connect_timeout, "read_timeout": args.read_timeout,
        "error_backoff": args.error_backoff,
        "body_size": args.body_size, "payload_size": args.payload_size,
        "range_count": args.range_count, "gzip_bomb": args.gzip_bomb,
        "resume": args.resume, "allow": args.allow, "ack": args.ack,
        "force_window": args.force_window, "no_cooldown": args.no_cooldown,
    }


def _resolve_scenario(cfg, options):
    """--intensity 只能随 --scenario 使用；场景合并交给 scenarios.resolve（21）。"""
    if options.get("intensity") and not options.get("scenario"):
        raise Refused(["intensity: 需要同时给 --scenario"], 21)
    return scenarios.resolve(cfg, options)


def _print_plan(plan):
    _out("[plan] " + json.dumps({
        "run_id": plan["run_id"], "target": plan["target"], "paths": plan["paths"],
        "agents": [a["id"] for a in plan["agents"]],
        "stages": plan["stages"], "budget": plan["budget"],
        "window": plan["window"], "plan_hash": plan["plan_hash"],
        "warnings": plan.get("schema_warnings"),
    }, ensure_ascii=False))
    _out("[dry-run] %d 级：%s" % (len(plan["stages"]), " → ".join(
        "%d连接/%sRPS/%ss" % (s["conns"], int(s["rps"]) or "不限", int(s["duration"]))
        for s in plan["stages"])))


def _emit_report(result, options):
    """run 结束后生成 HTML 报告；报告失败只记录，不改变 run 的退出码。"""
    from lib import report as report_mod

    pack = None
    scenario = options.get("scenario")
    if scenario:
        try:
            pack = scenarios.get(scenario["name"])
        except Exception as exc:  # noqa: BLE001 - 报告是附加产物，失败要吼但不停 run
            _err("WARN: 场景包加载失败，报告将使用通用文案：%s" % exc)
    try:
        path = report_mod.generate_report(result.run_dir, pack)
        _out("[report] %s" % path)
    except Exception as exc:  # noqa: BLE001 - 同上
        _err("[report] 生成失败：%s" % exc)


def main(argv=None):
    from lib import mocknet
    mocknet.maybe_install_from_env()   # ATTACK_MOCK=1 时全程零出网（测试用）
    from lib import plugins
    plugins.load_all()

    args = parse_args(argv)
    from lib import config as cfg_mod

    if args.conns_div and args.conns_div != 1:
        _err("WARN: --conns-div 已退役（controller 按 agent 数自动均分），本次忽略")

    cfg = cfg_mod.load(args.init)
    options = _options(args)
    try:
        cfg, options = _resolve_scenario(cfg, options)
        if args.dry_run:
            _print_plan(preview_plan(cfg, options))
            return 0
        result = execute_run(cfg, options, reporter=ConsoleReporter())
        if options.get("html_report"):
            _emit_report(result, options)
        return result.exit_code
    except Refused as exc:
        for line in exc.fields:
            _err(line)
        return exc.code
    except AgentStartError as exc:
        _err(str(exc))
        return 24
    except ResumeError as exc:
        _err(str(exc))
        return 25


if __name__ == "__main__":
    sys.exit(main())