#!/usr/bin/env python3
"""GitLab 网页登录并列出可见项目（账号密码方式；API token 不可用时使用）。

用法: python gitlab_list.py <base_url> <username> <password>
输出: 每个项目的 http_url_to_repo 与 path_with_namespace
"""
import re
import sys

import requests

BASE = sys.argv[1].rstrip("/")
USER = sys.argv[2]
PASS = sys.argv[3]

s = requests.Session()
s.headers.update({"User-Agent": "Mozilla/5.0"})
s.verify = False  # 内网 GitLab https 可能自签

r = s.get(BASE + "/users/sign_in", timeout=20)
r.raise_for_status()
m = re.search(r'name="authenticity_token" value="([^"]+)"', r.text)
if not m:
    m = re.search(r'"csrf-token" content="([^"]+)"', r.text)
if not m:
    print("ERROR: 未找到 authenticity_token", file=sys.stderr)
    sys.exit(2)
token = m.group(1)

r2 = s.post(
    BASE + "/users/sign_in",
    data={
        "authenticity_token": token,
        "user[login]": USER,
        "user[password]": PASS,
        "user[remember_me]": "1",
    },
    timeout=20,
    allow_redirects=True,
)
if "sign_in" in r2.url:
    print("ERROR: 登录失败（可能密码错误或需要二次验证）", file=sys.stderr)
    sys.exit(3)

r3 = s.get(BASE + "/dashboard/projects.json", timeout=20)
if r3.status_code == 200 and r3.text.strip().startswith(("[" , "{")):
    import json
    try:
        data = r3.json()
        items = data if isinstance(data, list) else data.get("projects", [])
        for p in items:
            print(json.dumps({
                "name": p.get("name"),
                "path_with_namespace": p.get("path_with_namespace"),
                "http_url": p.get("http_url_to_repo"),
            }, ensure_ascii=False))
        sys.exit(0)
    except Exception as exc:  # noqa: BLE001
        print("WARN: projects.json 解析失败: %s" % exc, file=sys.stderr)

# 回退：解析 dashboard HTML 项目链接
r4 = s.get(BASE + "/dashboard/projects", timeout=20)
links = sorted(set(re.findall(r'href="(/[^"/]+/[^"/]+)"', r4.text)))
for link in links:
    if any(k in link for k in ("/users/", "/help", "/explore", "/dashboard", "/admin", "/assets")):
        continue
    print(BASE + link + ".git")