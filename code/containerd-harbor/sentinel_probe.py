# -*- coding: utf-8 -*-
"""Sentinel 控制台只读数据采集：登录 -> 应用列表 -> 各应用资源 QPS/机器/簇点 -> 汇总输出。"""
import json
import sys
import urllib.parse
import urllib.request
import http.cookiejar

BASE = "http://47.99.229.241:30519"
USER = "admin"
PWD = "MvU+We34_ahz#aPK"

cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))


def post_form(path, data):
    body = urllib.parse.urlencode(data).encode()
    req = urllib.request.Request(BASE + path, data=body, method="POST")
    try:
        with opener.open(req, timeout=15) as r:
            return r.status, r.read().decode("utf-8", "replace")
    except Exception as e:
        return -1, str(e)


def get_json(path):
    req = urllib.request.Request(BASE + path)
    req.add_header("Accept", "application/json")
    try:
        with opener.open(req, timeout=15) as r:
            return json.loads(r.read().decode("utf-8", "replace"))
    except Exception as e:
        return {"_err": str(e)}


def main():
    # 1. 登录（+ 和 # 需按表单编码，urlencode 已处理）
    st, body = post_form("/auth/login", {"username": USER, "password": PWD})
    print(f"login: {st} {body[:120]}")
    if st != 200:
        return 1

    # 2. 应用列表
    apps = get_json("/app/briefinfos.json")
    print("\n=== 应用列表 ===")
    print(json.dumps(apps, ensure_ascii=False)[:800])
    app_names = []
    for item in apps if isinstance(apps, list) else []:
        name = item.get("app") or item.get("appName")
        if name:
            app_names.append(name)
    if not app_names:
        # 兼容 {code,data} 包装
        d = apps.get("data") if isinstance(apps, dict) else None
        if isinstance(d, list):
            for item in d:
                name = item.get("app") or item.get("appName")
                if name:
                    app_names.append(name)
    print(f"apps={app_names}")

    # 3. 每个应用：机器列表 + 资源 QPS top
    for app in app_names:
        print(f"\n===== {app} =====")
        machines = get_json(f"/app/{urllib.parse.quote(app)}.json")
        if isinstance(machines, dict) and not machines.get("_err"):
            for m in (machines.get("machines") or [])[:5]:
                print(f"  machine: {m.get('hostname')} {m.get('ip')}:{m.get('port')} healthy={m.get('healthy')}")
        top = get_json(f"/metric/queryTopResourceMetric.json?app={urllib.parse.quote(app)}")
        print(f"  top-resources: {json.dumps(top, ensure_ascii=False)[:1200]}")


if __name__ == "__main__":
    sys.exit(main())
