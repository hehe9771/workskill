#!/usr/bin/env python3
"""attack/lib/plugins.py — 固定目录插件加载器（modes / judges / reports）。

契约：
  * 只扫描固定目录（默认 attack/plugins，可用 ATTACK_PLUGIN_DIR 覆盖），
    不扫描用户任意路径；
  * 每个插件文件在导入时用现有注册表自注册：
      - modes:   from lib import registry; @registry.register("name", ...)
      - judges:  from lib import verdict; @verdict.judge("name")
      - reports: from lib import report; @report.section("name")
  * 单文件导入失败：stderr 记录并继续，不阻断其它插件；
  * 幂等：同一文件只导入一次。
"""
import importlib.util
import os
import sys
import traceback

from . import report, registry, verdict

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
KINDS = ("modes", "judges", "reports")
_REGISTRIES = {"modes": registry.MODES, "judges": verdict.JUDGES,
               "reports": report.SECTIONS}
_loaded = set()


def plugin_dir():
    return os.environ.get("ATTACK_PLUGIN_DIR") or os.path.join(HERE, "plugins")


def _load_file(path, kind, index):
    """导入单个插件文件；返回 (新注册的名字列表, 错误信息或 None)。"""
    if path in _loaded:
        return [], None
    registry_obj = _REGISTRIES[kind]
    before = set(registry_obj)
    mod_name = "attack_plugin_%s_%d_%s" % (
        kind, index, os.path.splitext(os.path.basename(path))[0])
    try:
        spec = importlib.util.spec_from_file_location(mod_name, path)
        if spec is None or spec.loader is None:
            raise ImportError("无法为插件创建 import spec")
        module = importlib.util.module_from_spec(spec)
        sys.modules[mod_name] = module
        spec.loader.exec_module(module)
    except Exception as exc:  # noqa: BLE001 - 坏插件要记录并跳过，不阻断运行
        sys.stderr.write("[plugins] 加载失败 %s: %s\n%s"
                         % (path, exc, traceback.format_exc()[-800:]))
        return [], str(exc)
    finally:
        _loaded.add(path)
    return sorted(set(registry_obj) - before), None


def load_all(root=None):
    """加载 root/{modes,judges,reports}/*.py；返回注册结果与错误列表。"""
    root = root or plugin_dir()
    result = {"modes": [], "judges": [], "reports": [], "errors": []}
    for kind in KINDS:
        directory = os.path.join(root, kind)
        if not os.path.isdir(directory):
            continue
        for index, name in enumerate(sorted(os.listdir(directory))):
            if not name.endswith(".py") or name.startswith("_"):
                continue
            added, error = _load_file(os.path.join(directory, name), kind, index)
            if error is None:
                result[kind].extend(added)
            else:
                result["errors"].append((os.path.join(directory, name), error))
    return result