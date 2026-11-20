#!/usr/bin/env python3
"""触发 Jenkins 参数化构建并等待完成（凭据取环境变量）。

环境变量: JENKINS_URL / JENKINS_USER / JENKINS_PASSWORD
用法: python trigger_build.py <job> <param=value> [...]
  同名参数多次传入即发送多个同名字段（PT_CHECKBOX 需要）。
"""
import os
import sys
import time

import requests
import urllib3

sys.stdout.reconfigure(encoding="utf-8", errors="replace")
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

URL = os.environ.get("JENKINS_URL", "").rstrip("/")
USER = os.environ.get("JENKINS_USER", "")
PWD = os.environ.get("JENKINS_PASSWORD", "")

if not URL or not USER or not PWD or len(sys.argv) < 2:
    sys.exit("缺少环境变量或参数")

job = sys.argv[1]
pairs = []
for a in sys.argv[2:]:
    k, _, v = a.partition("=")
    pairs.append((k, v))

s = requests.Session()
s.auth = (USER, PWD)

crumb = s.get(URL + "/crumbIssuer/api/json", timeout=20)
headers = {}
if crumb.status_code == 200:
    cj = crumb.json()
    headers[cj["crumbRequestField"]] = cj["crumb"]

r = s.post(URL + "/job/%s/buildWithParameters" % job, data=pairs, headers=headers,
           allow_redirects=False, timeout=30)
print("trigger HTTP", r.status_code, "location:", r.headers.get("Location"))
if r.status_code not in (200, 201, 302, 303):
    print(r.text[:500])
    sys.exit(1)

queue_url = None
if r.headers.get("Location"):
    queue_url = r.headers["Location"].rstrip("/")
else:
    q = s.get(URL + "/queue/api/json", timeout=20).json()
    for item in q.get("items", []):
        if item.get("task", {}).get("name") == job:
            queue_url = item.get("url")
            break
if not queue_url:
    sys.exit("未能定位队列项")

print("queue:", queue_url)
build_url = None
for _ in range(60):
    info = s.get(queue_url + "/api/json", timeout=20).json()
    ex = info.get("executable")
    if ex:
        build_url = ex["url"]
        print("build:", build_url)
        break
    if info.get("cancelled"):
        sys.exit("队列项被取消")
    time.sleep(2)
if not build_url:
    sys.exit("等待构建启动超时")

for _ in range(180):
    b = s.get(build_url + "api/json", params={"tree": "number,building,result,duration"}, timeout=20).json()
    if not b.get("building"):
        print("RESULT", b.get("number"), b.get("result"), "duration_s", b.get("duration", 0) / 1000.0)
        sys.exit(0 if b.get("result") == "SUCCESS" else 2)
    print("still building #%s ..." % b.get("number"))
    time.sleep(10)
sys.exit("等待构建结束超时")