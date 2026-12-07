#!/usr/bin/env python3
"""attack/tests/selftest.py — 起本地靶场，逐项验证改造后的四件事。

覆盖：
  1. bootstrap 环境检测能跑、报告结构完整
  2. init.json 加载 / profile 分级解析 / 逐级提升校验
  3. 9 个打击模式正常发包（只打热点 path，无业务动作）
  4. 分级加压：3 级跑完；目标不可达时第 1 级就被健康闸门拦下

用法: python3 tests/selftest.py
"""
import json
import os
import socket
import subprocess
import sys
import tempfile
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(HERE)
RUNNER = os.path.join(ATTACK, "runner.py")
AGENT_MAIN = os.path.join(ATTACK, "agent.py")
BOOTSTRAP = os.path.join(ATTACK, "bootstrap.py")
CONF = os.path.join(ATTACK, "conf", "init.json")
OUT = os.path.join(ATTACK, "out")
sys.path.insert(0, ATTACK)   # 让 selftest 能直接 import lib.*
from lib import mocknet  # noqa: E402

mocknet.install()            # 整套自检零出网：目标是不存在的 mock-target.invalid
HOST = mocknet.MOCK_HOST
PORT = 8443


def _child_env():
    """子进程统一 UTF-8 输出，避免 Windows GBK 解码把中文日志打爆。"""
    env = dict(os.environ)
    env["PYTHONIOENCODING"] = "utf-8"
    env["ATTACK_MOCK"] = "1"
    return env


def _run(cmd, timeout, env=None):
    e = _child_env()
    e.update(env or {})
    return subprocess.run(cmd, capture_output=True, text=True,
                          encoding="utf-8", errors="replace",
                          env=e, timeout=timeout)


def report(name, ok, detail=""):
    print("[%s] %-18s %s" % ("PASS" if ok else "FAIL", name, detail))
    return (name, ok)


# --------------------------------------------------------------------------- #
# 1. bootstrap 环境检测
# --------------------------------------------------------------------------- #
def case_bootstrap():
    out = os.path.join(OUT, "selftest-env.json")
    proc = _run([sys.executable, BOOTSTRAP, "--init", CONF, "--json", out], 180)
    data = {}
    if os.path.exists(out):
        with open(out, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    checks = {c["check"]: c for c in data.get("checks", [])}
    ok = (proc.returncode in (0, 10, 11)
          and "python" in checks and checks["python"]["ok"]
          and "pip" in checks
          and len(data.get("checks", [])) >= 8)
    detail = "rc=%d checks=%d blocking=%s" % (proc.returncode, len(checks),
                                              data.get("blocking_failures"))
    if not ok:
        print((proc.stdout or "")[-800:])
        print((proc.stderr or "")[-800:])
    return report("bootstrap", ok, detail)


# --------------------------------------------------------------------------- #
# 2. 配置加载与分级校验
# --------------------------------------------------------------------------- #
def case_config():
    code = (
        "import json, sys\n"
        "sys.path.insert(0, r'%s')\n"
        "from lib import config as c\n"
        "cfg = c.load(r'%s')\n"
        "st = c.build_stages(cfg, 'ramp')\n"
        "limits = dict(c.DEFAULTS['limits']); limits.update(cfg.get('limits') or {})\n"
        "c.validate_stages(st, limits)\n"
        "print(json.dumps({\n"
        "  'profiles': sorted(cfg['profiles'].keys()),\n"
        "  'stages': len(st),\n"
        "  'monotonic': all(st[i]['conns'] <= st[i+1]['conns'] for i in range(len(st)-1)),\n"
        "  'paths': len(cfg['paths']),\n"
        "  'target': c.build_target(cfg),\n"
        "  'single': c.build_stages(cfg, None, cli_conns=99, cli_rps=1000, cli_duration=7)[0],\n"
        "}))\n" % (ATTACK, CONF))
    proc = _run([sys.executable, "-c", code], 60)
    if proc.returncode != 0:
        print(proc.stderr[-800:])
        return report("config", False, "解析失败")
    data = json.loads(proc.stdout.strip().splitlines()[-1])
    ok = (data["stages"] >= 3 and data["monotonic"] and data["paths"] >= 1
          and data["single"]["conns"] == 99 and data["target"]["port"] > 0)
    return report("config", ok, "profiles=%s stages=%d paths=%d"
                  % (",".join(data["profiles"]), data["stages"], data["paths"]))


# --------------------------------------------------------------------------- #
# 3. 九种打击模式
# --------------------------------------------------------------------------- #
def run_runner(extra, port, duration=3.0, init=CONF, out=None):
    out = out or os.path.join(OUT, "selftest-" + extra[1])
    cmd = [sys.executable, RUNNER, "--init", init,
           "--target", "http://%s:%d/" % (HOST, port),
           "--allow", HOST, "--i-own-target",
           "--duration", str(duration), "--rps", "300", "--out", out] + extra
    return _run(cmd, duration + 120), out


def case_modes(port):
    cases = [
        ("http", ["--mode", "http", "--conns", "40", "--pipeline", "1"]),
        ("http-post", ["--mode", "http", "--method", "POST", "--conns", "20"]),
        ("cachebypass", ["--mode", "cachebypass", "--conns", "30", "--spoof-xff"]),
        ("connhold", ["--mode", "connhold", "--conns", "10"]),
        ("slowloris", ["--mode", "slowloris", "--conns", "5"]),
        ("slowpost", ["--mode", "slowpost", "--conns", "5"]),
        ("range", ["--mode", "range", "--conns", "10", "--range-count", "20"]),
        ("mixed", ["--mode", "http,cachebypass", "--conns", "20", "--procs", "2"]),
        ("udp", ["--mode", "udp", "--conns", "2", "--payload-size", "64"]),
    ]
    results = []
    for name, extra in cases:
        t0 = time.time()
        try:
            proc, out = run_runner(extra, port)
        except subprocess.TimeoutExpired:
            results.append(report(name, False, "超时"))
            continue
        sm = os.path.join(out, "summary.json")
        ok_total = 0
        if os.path.exists(sm):
            with open(sm, "r", encoding="utf-8") as fh:
                data = json.load(fh)
            stages = data.get("stages") or []
            ok_total = stages[0]["ok_total"] if stages else data.get("ok_total", 0)
        ok = proc.returncode == 0 and ok_total > 0
        if not ok:
            print((proc.stdout or "")[-700:])
            print((proc.stderr or "")[-700:])
        results.append(report(name, ok, "ok=%d %.1fs" % (ok_total, time.time() - t0)))
    return results


# --------------------------------------------------------------------------- #
# 4. 分级加压 + 健康闸门
# --------------------------------------------------------------------------- #
def write_init(port, stages, health=None, target=None):
    data = {
        "target": target or {"scheme": "http", "host": HOST, "port": port,
                             "method": "GET", "sni": ""},
        "paths": ["/", "/api/webapp/shop/product/clientPage?current=1&size=20"],
        "profiles": {"test": {"stages": stages}},
        "health": health or {"abort_error_rate_pct": 60.0, "degrade_tolerance": 0.95,
                             "cooldown_s": 1, "warmup_s": 1, "min_stage_seconds": 2},
        "limits": {"max_rps": 200000, "max_conns": 20000, "max_procs": 32,
                   "max_duration": 600, "max_body_size": 1048576, "max_pipeline": 8},
        "allow_targets": [HOST, "%s:%d" % (HOST, port)],
        "runtime": {"procs": 2, "max_restarts": 2, "read_mode": "header", "pipeline": 1,
                    "spoof_xff": True, "output_dir": "out"},
    }
    fd, path = tempfile.mkstemp(prefix="attack-init-", suffix=".json")
    with os.fdopen(fd, "w", encoding="utf-8") as fh:
        json.dump(data, fh, ensure_ascii=False)
    return path


def case_ramp(port):
    init = write_init(port, [
        {"conns": 20, "rps": 300, "duration": 4},
        {"conns": 40, "rps": 500, "duration": 4},
        {"conns": 60, "rps": 700, "duration": 4},
    ])
    out = os.path.join(OUT, "selftest-ramp")
    cmd = [sys.executable, RUNNER, "--init", init, "--profile", "test",
           "--i-own-target", "--out", out, "--no-cooldown"]
    proc = _run(cmd, 240)
    sm = os.path.join(out, "summary.json")
    data = {}
    if os.path.exists(sm):
        with open(sm, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    stages = data.get("stages") or []
    ok = (proc.returncode == 0 and data.get("stages_run") == 3
          and all(s["ok_total"] > 0 for s in stages)
          and [s["plan"]["conns"] for s in stages] == [20, 40, 60])
    if not ok:
        print((proc.stdout or "")[-900:])
        print((proc.stderr or "")[-900:])
    os.unlink(init)
    return report("ramp", ok, "stages_run=%s rps=%s" % (data.get("stages_run"),
                  [round(s["avg_rps"]) for s in stages]))


def case_health_abort():
    dead = PORT  # mock 下由 ATTACK_MOCK_REFUSE=1 制造「目标全部拒连」
    init = write_init(dead, [{"conns": 20, "rps": 0, "duration": 4}],
                      health={"abort_error_rate_pct": 8.0, "degrade_tolerance": 0.5,
                              "cooldown_s": 1, "warmup_s": 1, "min_stage_seconds": 2})
    out = os.path.join(OUT, "selftest-abort")
    cmd = [sys.executable, RUNNER, "--init", init, "--profile", "test",
           "--i-own-target", "--out", out]
    proc = _run(cmd, 180, env={"ATTACK_MOCK_REFUSE": "1"})
    sm = os.path.join(out, "summary.json")
    data = {}
    if os.path.exists(sm):
        with open(sm, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    reason = data.get("stopped_reason") or ""
    ok = data.get("stages_run") == 1 and "error_rate" in reason
    os.unlink(init)
    return report("health-abort", ok, "stages_run=%s reason=%s"
                  % (data.get("stages_run"), (reason or "-")[:60]))


def _init_file(name, port, stages, budget=None, window=None, health=None):
    cfg = {
        "target": {"scheme": "http", "host": HOST, "port": port, "method": "GET"},
        "paths": ["/", "/api/x"],
        "profiles": {"test": {"stages": stages}},
        "health": health or {"abort_error_rate_pct": 90.0, "degrade_tolerance": 0.99,
                             "cooldown_s": 0, "warmup_s": 0, "min_stage_seconds": 1},
        "limits": {"max_conns": 5000, "max_rps": 20000, "max_duration": 120,
                   "max_procs": 8, "max_body_size": 1048576, "max_pipeline": 8},
        "budget": budget or {"max_requests": 0, "max_bytes": 0, "max_total_seconds": 0},
        "runtime": {"workers": 1, "read_mode": "header", "pipeline": 1, "spoof_xff": True,
                    "output_dir": OUT},
        "allow_targets": [HOST, "%s:%d" % (HOST, port)],
        "agents": [{"id": "local", "kind": "local"}],
    }
    if window:
        cfg["window"] = window
    path = os.path.join(OUT, name + ".json")
    os.makedirs(OUT, exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(cfg, fh, ensure_ascii=False)
    return path


def _ctl(args, timeout=120, env=None):
    e = dict(_child_env())          # 含 ATTACK_MOCK=1：这批子进程同样零出网
    e["PYTHONIOENCODING"] = "utf-8"
    e.update(env or {})
    return subprocess.run([sys.executable, RUNNER] + args, capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=e, timeout=timeout)


def _read_json(path):
    with open(path, "r", encoding="utf-8") as fh:
        return json.load(fh)


def case_budget_stop(port):
    init = _init_file("budget", port, [{"conns": 20, "rps": 0, "duration": 20}],
                      budget={"max_requests": 300, "max_bytes": 0, "max_total_seconds": 0})
    out = os.path.join(OUT, "selftest-budget")
    t0 = time.time()
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    data = _read_json(os.path.join(out, "summary.json"))
    spent = data["budget"]["spent"]["requests"]
    ok = (proc.returncode == 0 and (data["stopped_reason"] or "").startswith("budget")
          and elapsed < 18 and 300 <= spent <= 345)
    return report("budget-stop", ok, "spent=%d %.1fs reason=%s" %
                  (spent, elapsed, data.get("stopped_reason")))


def case_killswitch(port):
    init = _init_file("ks", port, [{"conns": 20, "rps": 0, "duration": 30}])
    out = os.path.join(OUT, "selftest-killswitch")
    os.makedirs(out, exist_ok=True)
    sentinel = os.path.join(out, "STOP")
    if os.path.exists(sentinel):
        os.unlink(sentinel)

    def poke():
        time.sleep(2.0)
        open(sentinel, "w").close()

    threading.Thread(target=poke, daemon=True).start()
    t0 = time.time()
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    elapsed = time.time() - t0
    data = _read_json(os.path.join(out, "summary.json"))
    ok = (proc.returncode == 0 and (data["stopped_reason"] or "").startswith("killswitch")
          and elapsed < 12)
    return report("killswitch-file", ok, "%.1fs reason=%s" % (elapsed, data.get("stopped_reason")))


def case_agent_eof(port):
    from lib import transport
    argv = [sys.executable, AGENT_MAIN, "--stdio", "--i-own-target",
            "--allow", "%s:%d" % (HOST, port),
            "--sentinel", os.path.join(OUT, "selftest-agent.stop")]
    ch = transport.LocalChannel(argv, cwd=ATTACK,
                                env=dict(os.environ, PYTHONIOENCODING="utf-8"))
    try:
        hello = ch.read_line(timeout=10)
        assert hello and hello.get("type") == "hello", hello
        ch.write_line({
            "v": 1, "type": "lease", "stage_id": 1,
            "target": {"host": HOST, "port": port, "tls": False,
                       "path": "/", "method": "GET", "sni": ""},
            "conns": 10, "rps": 0, "duration": 30, "mode": "http",
            "paths": ["/"], "opts": {}, "budget_share": {},
            "ack": "I_OWN_THIS_TARGET", "sentinel": os.path.join(OUT, "selftest-agent.stop"),
        })
        ack = ch.read_line(timeout=10)
        assert ack and ack.get("accepted"), ack
        time.sleep(1.0)
        t0 = time.time()
        ch.proc.stdin.close()  # 模拟 controller 消失
        while ch.proc.poll() is None and time.time() - t0 < 5:
            time.sleep(0.05)
        gone = ch.proc.poll() is not None
        dt = time.time() - t0
        return report("agent-eof", gone and dt < 3.0, "退出 %.1fs" % dt)
    finally:
        ch.close()


def case_resume(port):
    init = _init_file("resume", port, [{"conns": 10, "rps": 300, "duration": 10}])
    out = os.path.join(OUT, "selftest-resume")
    if os.path.isdir(out):
        for name in os.listdir(out):
            p = os.path.join(out, name)
            if os.path.isfile(p):
                os.unlink(p)
    proc = subprocess.Popen([sys.executable, RUNNER, "--init", init, "--profile", "test",
                             "--i-own-target", "--out", out],
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
                            env=dict(os.environ, PYTHONIOENCODING="utf-8"))
    time.sleep(2.5)
    proc.terminate()
    try:
        proc.wait(timeout=10)
    except subprocess.TimeoutExpired:
        proc.kill()
    time.sleep(1.0)
    state = _read_json(os.path.join(out, "state.json"))
    interrupted = state.get("phase") == "STAGE_RUNNING"
    run_id = state.get("run_id")
    resumed = _ctl(["--init", init, "--profile", "test", "--i-own-target",
                    "--out", out, "--resume", run_id])
    final = _read_json(os.path.join(out, "state.json"))
    events = [json.loads(l)["event"] for l in
              open(os.path.join(out, "events.jsonl"), encoding="utf-8")]
    ok = (interrupted and resumed.returncode == 0
          and final.get("phase") == "DONE" and "resume" in events)
    return report("resume", ok, "phase=%s→%s resume_rc=%d events=%d"
                  % (state.get("phase"), final.get("phase"), resumed.returncode, len(events)))


def case_schema_reject(port):
    init = _init_file("schema", port, [{"conns": "abc", "duration": 2}])
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target",
                 "--out", os.path.join(OUT, "selftest-schema")])
    ok = proc.returncode == 21 and "conns" in (proc.stderr or "")
    return report("schema-reject", ok, "rc=%d" % proc.returncode)


def case_window_refuse(port):
    init = _init_file("window", port, [{"conns": 5, "rps": 100, "duration": 2}],
                      window={"start": "00:01", "end": "00:02"})
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target",
                 "--out", os.path.join(OUT, "selftest-window")])
    return report("window-refuse", proc.returncode == 22, "rc=%d" % proc.returncode)


def case_backpressure():
    """通道队列有界：不读的情况下灌 5000 行，dropped 必须 > 0 且不 OOM。"""
    from lib import transport
    script = ("import sys\n"
              "for i in range(5000):\n"
              "    sys.stdout.write('{\"i\":%d}\\n' % i)\n"
              "sys.stdout.flush()\n"
              "import time\ntime.sleep(3)\n")
    ch = transport.LocalChannel([sys.executable, "-u", "-c", script])
    try:
        time.sleep(1.5)  # 故意不读
        dropped = ch.dropped
        got = 0
        while ch.read_line(timeout=0.05) is not None:
            got += 1
            if got > 5000:
                break
        ok = dropped > 0 and got <= transport.QUEUE_MAX + 5
        return report("queue-backpressure", ok,
                      "dropped=%d 收到=%d 上限=%d" % (dropped, got, transport.QUEUE_MAX))
    finally:
        ch.close()


def case_resource_guard(port):
    init = _init_file("guard", port, [{"conns": 20, "rps": 0, "duration": 20},
                                      {"conns": 40, "rps": 0, "duration": 5}])
    out = os.path.join(OUT, "selftest-guard")
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out],
                env={"ATTACK_FAKE_FD": "960", "ATTACK_FAKE_FD_LIMIT": "1000"})
    data = _read_json(os.path.join(out, "summary.json"))
    ok = (proc.returncode == 0
          and (data.get("stopped_reason") or "").startswith("resource:fd")
          and data.get("stages_run") == 1)
    return report("resource-guard", ok, "reason=%s stages=%s"
                  % (data.get("stopped_reason"), data.get("stages_run")))


def case_audit_written(port):
    init = _init_file("audit", port, [{"conns": 5, "rps": 100, "duration": 2}])
    out = os.path.join(OUT, "selftest-audit")
    proc = _ctl(["--init", init, "--profile", "test", "--i-own-target", "--out", out])
    rows = [json.loads(l) for l in
            open(os.path.join(out, "audit.jsonl"), encoding="utf-8")]
    events = [r["event"] for r in rows]
    ok = (proc.returncode == 0 and events[0] == "run_start" and events[-1] == "run_end"
          and "stage_done" in events
          and rows[0]["plan_hash"].startswith("sha256:")
          and rows[0]["operator"])
    return report("audit-written", ok, "%s" % ",".join(events))


def main():
    print("selftest target: mock://%s:%d（零出网，ATTACK_MOCK=1）\n" % (HOST, PORT))
    port = PORT

    results = []
    results.append(case_bootstrap())
    results.append(case_config())
    print()
    results.extend(case_modes(port))
    print()
    results.append(case_ramp(port))
    results.append(case_health_abort())
    print()
    results.append(case_budget_stop(port))
    results.append(case_killswitch(port))
    results.append(case_agent_eof(port))
    results.append(case_resume(port))
    results.append(case_schema_reject(port))
    results.append(case_window_refuse(port))
    results.append(case_backpressure())
    results.append(case_resource_guard(port))
    results.append(case_audit_written(port))

    bad = [n for n, ok in results if not ok]
    print("\n%d/%d 通过" % (len(results) - len(bad), len(results)))
    if bad:
        print("失败: %s" % ", ".join(bad))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())