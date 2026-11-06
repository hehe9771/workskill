#!/usr/bin/env python3
"""从 Jenkins 工作区下载指定目录的 ZIP（*zip* 链接）并解压到本地。

用法: python jenkins_zip_fetch.py <ws_root> <out_dir> <path1> <path2> ...
"""
import os
import sys
import zipfile

import requests
import urllib3

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

WS = sys.argv[1].rstrip("/")
OUT = sys.argv[2]
paths = sys.argv[3:]
AUTH = ("admin", "Harbor@12345#")

s = requests.Session()
s.verify = False
s.auth = AUTH
os.makedirs(OUT, exist_ok=True)

for p in paths:
    p = p.strip("/")
    name = p.split("/")[-1]
    url = "%s/%s/*zip*/%s.zip" % (WS, p, name)
    dest = os.path.join(OUT, name + ".zip")
    try:
        r = s.get(url, stream=True, timeout=300)
        if r.status_code != 200:
            print("FAIL %s -> HTTP %s" % (p, r.status_code))
            continue
        size = 0
        with open(dest, "wb") as f:
            for chunk in r.iter_content(1024 * 256):
                f.write(chunk)
                size += len(chunk)
        print("OK %s  %.1f MB" % (p, size / 1024.0 / 1024.0))
        with zipfile.ZipFile(dest) as z:
            z.extractall(os.path.join(OUT, "extracted"))
    except Exception as exc:  # noqa: BLE001
        print("ERROR %s: %s" % (p, exc), file=sys.stderr)