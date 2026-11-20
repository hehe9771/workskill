#!/usr/bin/env python3
"""列出 Jenkins 任务参数定义（凭据取环境变量）。

环境变量: JENKINS_URL / JENKINS_USER / JENKINS_PASSWORD
"""
import os
import sys

import requests
import urllib3

sys.stdout.reconfigure(encoding="utf-8", errors="replace")
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

URL = os.environ.get("JENKINS_URL", "").rstrip("/")
USER = os.environ.get("JENKINS_USER", "")
PWD = os.environ.get("JENKINS_PASSWORD", "")

if not URL or not USER or not PWD:
    sys.exit("缺少 JENKINS_URL / JENKINS_USER / JENKINS_PASSWORD")

s = requests.Session()
s.auth = (USER, PWD)

job = sys.argv[1] if len(sys.argv) > 1 else "ql-cloud-frontend"
r = s.get(URL + "/job/%s/api/json" % job,
          params={"tree": "name,nextBuildNumber,property[parameterDefinitions[name,type,defaultParameterValue[value]]]"},
          timeout=30)
print("HTTP", r.status_code)
if r.status_code != 200:
    print(r.text[:400])
    sys.exit(1)

import json
d = r.json()
print("job:", d.get("name"), "nextBuildNumber:", d.get("nextBuildNumber"))
for prop in d.get("property", []):
    for p in prop.get("parameterDefinitions", []) or []:
        dv = p.get("defaultParameterValue") or {}
        print("  %-28s %-22s default=%r" % (p.get("name"), p.get("type"), dv.get("value")))