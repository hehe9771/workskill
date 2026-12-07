#!/usr/bin/env python3
"""attack/tests/run_all.py — 一把跑完全部测试（默认 mock 模式：零出网）。

  python3 tests/run_all.py            # 全部套件（unit + mock），ATTACK_MOCK=1
  python3 tests/run_all.py tests/mock # 只跑 mock 套件
  python3 tests/run_all.py --json out/test-report.json

每个套件都必须在最后一行打印 "N/M 通过"；任何失败都会让整体退出码非 0。
"""
import argparse
import json
import os
import re
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(HERE)
PAT = re.compile(r"(\d+)/(\d+)\s*通过")
SUITES = [
    ("unit", "test_schema.py"), ("unit", "test_plan.py"), ("unit", "test_registry.py"),
    ("unit", "test_state.py"), ("unit", "test_transport.py"),
    ("unit", "test_agent.py"), ("unit", "test_controller.py"),
    ("unit", "test_core_types.py"),
    ("unit", "test_verdict.py"), ("unit", "test_outcome.py"),
    ("unit", "test_contract.py"), ("unit", "test_scenarios.py"),
    ("unit", "test_report.py"), ("unit", "test_wizard.py"),
    ("unit", "test_plugins.py"),
    ("unit", "test_analyze.py"), ("unit", "test_stability.py"),
    ("mock", "test_mocknet.py"), ("mock", "test_engine_mock.py"),
    ("mock", "test_agent_mock.py"), ("mock", "test_controller_mock.py"),
    ("mock", "test_status_classify.py"), ("mock", "test_cdn_waf.py"),
    ("mock", "test_improvements.py"), ("mock", "test_http2_tls.py"),
    ("mock", "test_e2e_features.py"), ("mock", "test_portability.py"),
    ("mock", "test_no_fingerprint.py"),
    ("mock", "test_cli_mock.py"), ("mock", "test_no_real_target.py"),
    ("mock", "test_core_pool.py"), ("mock", "test_core_api.py"),
    ("mock", "test_exit_codes.py"), ("mock", "test_scenario_packs.py"),
    ("mock", "test_scenario_cli.py"),
    ("mock", "test_e2e_wizard.py"),
    ("mock", "test_plugin_runtime.py"),
]
EXTRA = [("", "selftest.py")]


def run_one(folder, name):
    path = os.path.join(HERE, folder, name)
    env = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")
    t0 = time.time()
    proc = subprocess.run([sys.executable, path], capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=env,
                          cwd=ATTACK, timeout=1800)
    out = (proc.stdout or "") + (proc.stderr or "")
    m = None
    for line in out.strip().splitlines()[::-1]:
        m = PAT.search(line)
        if m:
            break
    passed, total = (int(m.group(1)), int(m.group(2))) if m else (0, 0)
    return {
        "suite": ("%s/%s" % (folder, name)).lstrip("/"),
        "rc": proc.returncode,
        "passed": passed,
        "total": total,
        "seconds": round(time.time() - t0, 1),
        "tail": out.strip().splitlines()[-3:],
    }


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("dirs", nargs="*", default=None, help="只跑这些目录：unit / mock")
    ap.add_argument("--json", dest="json_out", default=None)
    args = ap.parse_args(argv)

    folders = {s[0] for s in SUITES}
    unknown = [d for d in (args.dirs or []) if d not in folders]
    if unknown:
        print("ERROR: 未知套件目录 %s（可选: %s）"
              % (", ".join(unknown), ", ".join(sorted(folders))))
        return 2

    wanted = set(args.dirs or ["unit", "mock"])
    plan = [s for s in SUITES if s[0] in wanted]
    if wanted >= {"unit", "mock"}:
        plan += EXTRA

    rows, failed = [], 0
    for folder, name in plan:
        row = run_one(folder, name)
        ok = row["rc"] == 0 and row["total"] and row["passed"] == row["total"]
        row["ok"] = ok
        rows.append(row)
        if not ok:
            failed += 1
            print("[FAIL] %-34s rc=%d %d/%d  %.1fs"
                  % (row["suite"], row["rc"], row["passed"], row["total"], row["seconds"]))
            for line in row["tail"]:
                print("       | " + line)
        else:
            print("[PASS] %-34s %d/%d  %.1fs"
                  % (row["suite"], row["passed"], row["total"], row["seconds"]))

    total_pass = sum(r["passed"] for r in rows)
    total_cases = sum(r["total"] for r in rows)
    print("\n=== %d/%d 套件通过，%d/%d 用例通过，总耗时 %.1fs ==="
          % (len(rows) - failed, len(rows), total_pass, total_cases,
             sum(r["seconds"] for r in rows)))

    if args.json_out:
        os.makedirs(os.path.dirname(os.path.abspath(args.json_out)), exist_ok=True)
        with open(args.json_out, "w", encoding="utf-8") as fh:
            json.dump({"suites": rows, "passed": total_pass, "total": total_cases,
                       "mock_only": "ATTACK_MOCK=1"}, fh, ensure_ascii=False, indent=2)
        print("[json] %s" % os.path.abspath(args.json_out))
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())