#!/usr/bin/env python
"""对 PrometheusRule 做两处修正：
1. 每条告警补一个 level 标签（值等于 severity），让 PrometheusAlert 内置飞书模板能显示级别
2. Pod_terminated 排除 reason=Completed，避免已完成的 init 容器误报
"""
import re
from pathlib import Path

path = Path(r"D:\mydoc\workskill\code\alerting\02-prometheusrule.yaml")
text = path.read_text(encoding="utf-8")

# 1) 在每行 severity 后补 level（仅告警的 labels 段，缩进 12 空格）
lines = text.splitlines()
out = []
count = 0
for line in lines:
    out.append(line)
    m = re.match(r"^(\s{12})severity:\s*(\S+)\s*$", line)
    if m:
        out.append(f"{m.group(1)}level: {m.group(2)}")
        count += 1

text = "\n".join(out) + "\n"

# 2) Pod_terminated 排除 Completed
old = "expr: kube_pod_container_status_terminated_reason == 1"
new = 'expr: kube_pod_container_status_terminated_reason{reason!="Completed"} == 1'
if old in text:
    text = text.replace(old, new)
    print("Pod_terminated 已排除 Completed")
else:
    print("警告：未找到 Pod_terminated 表达式")

path.write_text(text, encoding="utf-8")
print(f"已补 level 标签 {count} 处")