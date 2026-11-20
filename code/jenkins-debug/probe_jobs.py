#!/usr/bin/env python3
"""探测 Jenkins 任务列表与最新构建状态。

环境变量:
  JENKINS_URL   如 http://jenkins.juqinglan.com
  JENKINS_USER  Jenkins 用户名
  JENKINS_TOKEN 密码或 API Token
"""
import os
import sys

import requests
import urllib3

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

URL = os.environ.get("JENKINS_URL", "").rstrip("/")
USER = os.environ.get("JENKINS_USER", "")
TOKEN = os.environ.get("JENKINS_TOKEN", "")

if not URL or not USER or not TOKEN:
    sys.exit("缺少环境变量 JENKINS_URL / JENKINS_USER / JENKINS_TOKEN")

s = requests.Session()
s.auth = (USER, TOKEN)
s.verify = False

r = s.get(URL + "/api/json", params={"tree": "jobs[name,url,color]},depth=2"}, timeout=30)
print("HTTP", r.status_code)
if r.status_code != 200:
    print(r.text[:500])
    sys.exit(1)

import json
data = r.json()
for j in data.get("jobs", []):
    print("%-30s %-10s %s" % (j.get("name"), j.get("color"), j.get("url")))