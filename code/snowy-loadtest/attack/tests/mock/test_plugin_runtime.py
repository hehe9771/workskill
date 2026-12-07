#!/usr/bin/env python3
"""mock：插件加载点（runner --list-modes / bootstrap 清单 / agent lease）。"""
import json
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ATTACK = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, ATTACK)
sys.path.insert(0, os.path.join(ATTACK, "tests", "unit"))

from harness import run  # noqa: E402
from lib import mocknet, safety  # noqa: E402
from lib.core import pool  # noqa: E402

PY = sys.executable
ENV = dict(os.environ, PYTHONIOENCODING="utf-8", ATTACK_MOCK="1")

MODE_PLUGIN = '''from lib import registry

@registry.register("test-echo", params=())
async def _run(ctx, wid):
    return None
'''


def make_plugin_dir():
    root = tempfile.mkdtemp(prefix="attack-plugin-rt-")
    os.makedirs(os.path.join(root, "modes"))
    with open(os.path.join(root, "modes", "echo.py"), "w", encoding="utf-8") as fh:
        fh.write(MODE_PLUGIN)
    return root


def test_list_modes_sees_plugin():
    root = make_plugin_dir()
    proc = subprocess.run([PY, os.path.join(ATTACK, "runner.py"), "--list-modes"],
                          capture_output=True, text=True, encoding="utf-8",
                          env=dict(ENV, ATTACK_PLUGIN_DIR=root), timeout=60)
    assert proc.returncode == 0, proc.stdout + proc.stderr
    names = [row["name"] for row in json.loads(proc.stdout)]
    assert "test-echo" in names, names
    assert "http" in names, names


def test_bootstrap_requires_scenarios_and_plugins():
    sys.path.insert(0, ATTACK)
    import bootstrap
    for item in ("scenarios", "plugins/modes", "plugins/judges",
                 "plugins/reports", "start.py"):
        assert item in bootstrap.REQUIRED_FILES, item


def test_agent_loads_plugin_mode():
    mocknet.install()
    os.environ["ATTACK_MOCK"] = "1"
    root = make_plugin_dir()
    old = os.environ.get("ATTACK_PLUGIN_DIR")
    os.environ["ATTACK_PLUGIN_DIR"] = root
    sentinel = os.path.join(tempfile.gettempdir(), "attack-plugin-runtime.stop")
    plan = {"target": {"host": mocknet.MOCK_HOST, "port": 8443, "tls": False,
                       "method": "GET", "sni": mocknet.MOCK_HOST},
            "paths": ["/"], "runtime": {"workers": 1}}
    ch = None
    try:
        ch, hello = pool.launch({"id": "local", "kind": "local"}, plan, sentinel)
        assert hello["v"] == pool.PROTOCOL_VERSION
        ch.write_line({
            "v": pool.PROTOCOL_VERSION, "type": "lease", "stage_id": 1,
            "target": plan["target"], "conns": 1, "rps": 0, "duration": 1,
            "mode": "test-echo", "paths": ["/"], "opts": {}, "budget_share": {},
            "ack": safety.ACK_TOKEN, "sentinel": sentinel, "lease_id": "t1",
        })
        msg = ch.read_line(timeout=10.0)
        assert msg and msg.get("type") == "ack", msg
        assert msg.get("accepted") is True, msg
    finally:
        if ch is not None:
            pool.stop_all([("local", ch)])
        if old is None:
            os.environ.pop("ATTACK_PLUGIN_DIR", None)
        else:
            os.environ["ATTACK_PLUGIN_DIR"] = old


if __name__ == "__main__":
    sys.exit(run([
        ("list-modes 看到插件", test_list_modes_sees_plugin),
        ("bootstrap 清单含新目录", test_bootstrap_requires_scenarios_and_plugins),
        ("agent 能执行插件模式", test_agent_loads_plugin_mode),
    ]))
