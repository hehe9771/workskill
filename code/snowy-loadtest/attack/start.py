#!/usr/bin/env python3
"""attack/start.py — 产品入口：向导 → 场景合并 → 执行 → HTML 报告。

非技术用户入口：双击 start-attack.cmd 或 `python3 start.py`，回答几个问题即可。
专家仍走 controller.py（行为不变）。
"""
import argparse
import os
import sys
import webbrowser

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from lib import config as cfg_mod, report as report_mod, scenarios, wizard  # noqa: E402
from lib.core import AgentStartError, Refused, ResumeError, execute_run  # noqa: E402
from lib.core.reporters import ConsoleReporter  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
DEFAULT_INIT = os.path.join(HERE, "conf", "init.json")


def parse_args(argv=None):
    ap = argparse.ArgumentParser(description="attack 向导：对自有站点做一次攻击模拟体检")
    ap.add_argument("--init", default=DEFAULT_INIT)
    ap.add_argument("--scenario-dir", default=None,
                    help="场景包目录（默认 attack/scenarios 或 ATTACK_SCENARIO_DIR）")
    ap.add_argument("--out", default=None, help="产物目录（默认 out/<run_id>）")
    ap.add_argument("--no-open", action="store_true", help="不自动打开浏览器（测试用）")
    return ap.parse_args(argv)


def _open_report(path):
    url = "file:///" + path.replace("\\", "/")
    try:
        webbrowser.open(url)
    except Exception as exc:  # noqa: BLE001 - 打不开浏览器不影响报告已生成
        print("[warn] 无法自动打开浏览器：%s" % exc, file=sys.stderr, flush=True)


def main(argv=None):
    from lib import mocknet
    mocknet.maybe_install_from_env()   # ATTACK_MOCK=1 时全程零出网（测试用）
    from lib import plugins
    plugins.load_all()

    args = parse_args(argv)
    cfg = cfg_mod.load(args.init)

    try:
        options = wizard.run_wizard(cfg, directory=args.scenario_dir)
        if options is None:
            return 0
        if args.out:
            options["out"] = args.out
        cfg, options = scenarios.resolve(cfg, options, directory=args.scenario_dir)
        pack = scenarios.get(options["scenario"]["name"], directory=args.scenario_dir)
        result = execute_run(cfg, options, reporter=ConsoleReporter())
    except Refused as exc:
        for line in exc.fields:
            print(line, file=sys.stderr, flush=True)
        return exc.code
    except AgentStartError as exc:
        print(str(exc), file=sys.stderr, flush=True)
        return 24
    except ResumeError as exc:
        print(str(exc), file=sys.stderr, flush=True)
        return 25

    try:
        report_path = report_mod.generate_report(result.run_dir, pack)
    except Exception as exc:  # noqa: BLE001 - 报告失败不能吞掉，也不能覆盖 run 的退出码
        print("[report] 生成失败：%s" % exc, file=sys.stderr, flush=True)
        return result.exit_code

    print("[report] %s" % report_path, flush=True)
    if not args.no_open:
        _open_report(report_path)
    return result.exit_code


if __name__ == "__main__":
    sys.exit(main())
