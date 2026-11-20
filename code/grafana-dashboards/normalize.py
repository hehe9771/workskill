#!/usr/bin/env python
"""把 Obsidian 附件里的三个 Grafana 面板归一化后输出为可导入的 JSON。"""
import json
import os
from pathlib import Path

SRC = Path(r"D:\mydoc\Obsidian\3-架构部署与安装\attachments")
OUT = Path(r"D:\mydoc\workskill\code\grafana-dashboards")

FILES = {
    "a-server-monitor.json": "WEBRESOURCE9adc8e7841ba8ed8f2d042f02058fe051.txt",
    "a-microservice-monitor.json": "WEBRESOURCE3155a1e1e84e27e734e64a64069849382.txt",
    "a-k8s-resource.json": "WEBRESOURCEe1efaa0986bc6831f0a99ff5a29dcb9f3.txt",
}


def main() -> int:
    OUT.mkdir(parents=True, exist_ok=True)
    for out_name, src_name in FILES.items():
        data = json.loads((SRC / src_name).read_text(encoding="utf-8"))

        # Grafana 导入时不使用 id，置空避免与已有面板冲突
        data["id"] = None
        data.pop("__inputs", None)
        data.pop("__requires", None)

        title = data.get("title")
        uid = data.get("uid")
        panels = len(data.get("panels", []))
        if not title or not uid:
            raise SystemExit(f"{src_name}: 缺少 title/uid")

        target = OUT / out_name
        target.write_text(
            json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8"
        )
        print(f"{out_name:32s} title={title}  uid={uid}  panels={panels}  "
              f"size={target.stat().st_size}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())