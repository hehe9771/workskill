#!/usr/bin/env python3
"""mock 套件 5：CLI / 工具链（dry-run、list-modes、analyze、gen_jmx、bootstrap、脚本语法）。

全部在 mocknet 下跑：不解析真实域名、不发起任何真实连接。
"""
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet  # noqa: E402

PY = sys.executable
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")
TMP = os.path.join(ATTACK, "out", "mock-cli")


def ctl(args, timeout=120):
    return subprocess.run([PY] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=ENV, timeout=timeout)


def make_init(name, host=None, port=8443):
    cfg = {
        "target": {"scheme": "http", "host": host or mocknet.MOCK_HOST, "port": port},
        "paths": ["/a", "/b"],
        "profiles": {"smoke": {"stages": [{"conns": 10, "rps": 200, "duration": 3}]}},
        "health": {"abort_error_rate_pct": 90, "cooldown_s": 0, "min_stage_seconds": 1},
        "budget": {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 60,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1,
                    "output_dir": TMP},
        "allow_targets": [mocknet.MOCK_HOST, "%s:%d" % (mocknet.MOCK_HOST, port)],
        "agents": [{"id": "local", "kind": "local"}],
    }
    os.makedirs(TMP, exist_ok=True)
    path = os.path.join(TMP, name + ".json")
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh, ensure_ascii=False)
    return path


# --------------------------------------------------------------------------- #
def test_dry_run_prints_plan():
    init = make_init("cli")
    proc = ctl([os.path.join(ATTACK, "runner.py"), "--init", init, "--profile", "smoke",
                "--i-own-target", "--dry-run"])
    assert proc.returncode == 0, proc.stderr
    assert "[dry-run]" in proc.stdout and "10连接" in proc.stdout, proc.stdout
    plan = json.loads(proc.stdout.split("[plan] ", 1)[1].split("\n", 1)[0])
    assert plan["plan_hash"].startswith("sha256:")
    assert plan["target"]["host"] == mocknet.MOCK_HOST


def test_list_modes_all_nine():
    proc = ctl([os.path.join(ATTACK, "runner.py"), "--list-modes"])
    assert proc.returncode == 0, proc.stderr
    modes = {m["name"] for m in json.loads(proc.stdout)}
    assert {"http", "cachebypass", "slowloris", "slowpost", "connhold",
            "tlshs", "range", "udp"} <= modes, modes


def test_analyze_reads_mock_run():
    """先跑一次极短的 mock run，再让 analyze 读它的产物。"""
    init = make_init("analyze")
    out = os.path.join(TMP, "run-analyze")
    proc = ctl([os.path.join(ATTACK, "runner.py"), "--init", init, "--profile", "smoke",
                "--i-own-target", "--out", out, "--duration", "2", "--conns", "5"])
    assert proc.returncode == 0, proc.stderr
    stage = [d for d in os.listdir(out) if d.startswith("stage-")][0]
    rep = ctl([os.path.join(ATTACK, "analyze.py"), os.path.join(out, stage)])
    assert rep.returncode == 0, rep.stderr
    assert "peak_rps" in rep.stdout


def test_gen_jmx_valid():
    out = os.path.join(TMP, "flood.jmx")
    init = make_init("jmx")
    proc = ctl([os.path.join(ATTACK, "gen_jmx_flood.py"), out, "--init", init])
    assert proc.returncode == 0, proc.stderr
    tree = ET.parse(out)
    names = [e.get("name") for e in tree.iter("stringProp")]
    assert any(n and "ThreadGroup.num_threads" in n for n in names), names[:5]
    assert any(n and "HTTPSampler.path" in n for n in names)
    assert "run-test.sh" in proc.stdout


def test_bootstrap_checks_no_network():
    init = make_init("boot")
    out = os.path.join(TMP, "env.json")
    proc = ctl([os.path.join(ATTACK, "bootstrap.py"), "--init", init, "--json", out])
    assert proc.returncode in (0, 10, 11), (proc.returncode, proc.stderr)
    data = json.load(open(out, encoding="utf-8"))
    names = {c["check"] for c in data["checks"]}
    assert {"python", "pip", "cpu", "disk"} <= names, names
    # 没有 --check-target 就不该有任何连接尝试
    assert "target-tcp" not in names


def test_run_attack_script_syntax():
    script = os.path.join(ATTACK, "run-attack.sh")
    assert os.path.exists(script)
    bash = None
    for cand in ("bash", "sh"):
        try:
            subprocess.run([cand, "-c", "true"], capture_output=True, check=True)
            bash = cand
            break
        except Exception:  # noqa: BLE001
            continue
    if not bash:
        return  # 没有 shell 就跳过（Windows 无 git-bash 时）
    # 用 stdin 喂脚本：避开 WSL 的路径翻译与 UTF-16 输出（Windows 上 bash 常是 wsl.exe）
    body = open(script, "r", encoding="utf-8").read().replace("\r\n", "\n")
    # 必须传 bytes：text 模式会在 Windows 上把 \n 翻回 \r\n，bash 会报 $'{\r' 语法错
    proc = subprocess.run([bash, "-n", "-"], input=body.encode("utf-8"), capture_output=True)
    err = (proc.stderr or b"").decode("utf-8", "replace")
    assert proc.returncode == 0, (proc.returncode, err[-400:])


def test_summary_has_compat_keys():
    init = make_init("compat")
    out = os.path.join(TMP, "run-compat")
    ctl([os.path.join(ATTACK, "runner.py"), "--init", init, "--profile", "smoke",
         "--i-own-target", "--out", out, "--duration", "2", "--conns", "5"])
    data = json.load(open(os.path.join(out, "summary.json"), encoding="utf-8"))
    for key in ("stages", "stages_run", "ok_total", "err_total", "peak_rps",
                "stopped_reason", "run_id", "audit_path", "budget", "agents"):
        assert key in data, key
    stage = data["stages"][0]
    for key in ("stage", "plan", "ok_total", "avg_rps", "peak_rps", "err_rate_pct"):
        assert key in stage, key
    assert "conns" in stage["plan"]


def test_state_and_events_written():
    init = make_init("state")
    out = os.path.join(TMP, "run-state")
    ctl([os.path.join(ATTACK, "runner.py"), "--init", init, "--profile", "smoke",
         "--i-own-target", "--out", out, "--duration", "2", "--conns", "5"])
    state = json.load(open(os.path.join(out, "state.json"), encoding="utf-8"))
    assert state["phase"] == "DONE"
    events = [json.loads(l)["event"] for l in
              open(os.path.join(out, "events.jsonl"), encoding="utf-8")]
    assert events[0] == "run_init" and events[-1] == "run_end", events


if __name__ == "__main__":
    mocknet.install()
    sys.exit(run([
        ("dry-run plan", test_dry_run_prints_plan),
        ("list modes", test_list_modes_all_nine),
        ("analyze", test_analyze_reads_mock_run),
        ("gen jmx", test_gen_jmx_valid),
        ("bootstrap no net", test_bootstrap_checks_no_network),
        ("run-attack.sh syntax", test_run_attack_script_syntax),
        ("summary compat keys", test_summary_has_compat_keys),
        ("state + events", test_state_and_events_written),
    ]))