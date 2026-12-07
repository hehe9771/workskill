#!/usr/bin/env python3
"""attack/runner.py — 兼容壳（v1 命令照跑）。

  python3 runner.py --init conf/init.json --profile ramp --i-own-target   → controller
  python3 runner.py --agent --stdio ...                                  → agent
  python3 runner.py --list-modes                                         → 模式注册表

真正的实现分别在 controller.py 与 agent.py；这里只做转发，不放业务逻辑。
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)


def main(argv=None):
    argv = list(sys.argv[1:] if argv is None else argv)

    if "--list-modes" in argv:
        from lib import engine, plugins, registry  # engine 导入即完成内置注册
        plugins.load_all()
        import json
        print(json.dumps(registry.info(), ensure_ascii=False, indent=2))
        return 0

    if "--agent" in argv:
        argv = [a for a in argv if a != "--agent"]
        from agent import main as agent_main
        return agent_main(argv)

    from controller import main as controller_main
    return controller_main(argv)


if __name__ == "__main__":
    sys.exit(main())