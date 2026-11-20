#!/usr/bin/env python3
"""从 Jenkins 工作区抓取 snowy 单仓源码中的关键文件（只读下载）。

用法: python jenkins_ws_crawl.py <ws_url> <out_dir>
- 递归遍历目录；跳过 .git / release-out / target / node_modules 等
- 只下载：Controller/Signin/Withdraw/Login/Capital/Wallet/Balance/User 相关
  java/xml/yml/yaml/sql/properties，以及全部 sql/*.sql、application*.yml、pom.xml
- 输出目录结构与下载清单
"""
import os
import re
import sys
import time
from urllib.parse import unquote, urljoin

import requests
import urllib3

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

WS = sys.argv[1].rstrip("/") + "/"
OUT = sys.argv[2]
AUTH = ("admin", "Harbor@12345#")
SKIP_DIRS = {".git", "release-out", "target", "node_modules", ".idea", ".mvn", "test-output"}
KEY_RE = re.compile(r"controller|signin|sign_in|withdraw|login|captcha|sms|token|auth|user|member|balance|capital|wallet|account|pay|order|redis|sql|application|pom|gateway|bootstrap|config", re.I)
EXT_OK = {".java", ".xml", ".yml", ".yaml", ".sql", ".properties", ".json", ".kt", ".groovy"}

s = requests.Session()
s.verify = False
s.auth = AUTH

downloaded = []
tree_lines = []
visited = 0


def page_links(url):
    r = s.get(url, timeout=30)
    if r.status_code != 200:
        return []
    links = []
    for m in re.finditer(r'href="([^"]+)"', r.text):
        href = m.group(1)
        absolute = urljoin(url, href)
        if not absolute.startswith(WS):
            continue
        rel_part = absolute[len(WS):]
        if not rel_part or rel_part.startswith(("../", "./", "?")):
            continue
        if "*fingerprint*" in rel_part or "*view*" in rel_part:
            continue
        links.append(rel_part)
    return links


def is_dir_rel(rel_part: str) -> bool:
    name = rel_part.rstrip("/").split("/")[-1]
    return "." not in name


def crawl(url, rel, depth=0):
    global visited
    if depth > 20 or visited > 20000:
        return
    for rel_part in page_links(url):
        if is_dir_rel(rel_part):
            name = rel_part.rstrip("/").split("/")[-1]
            if name in SKIP_DIRS:
                continue
            tree_lines.append(rel_part)
            crawl(WS + rel_part + "/", rel_part, depth + 1)
        else:
            visited += 1
            name = rel_part.split("/")[-1]
            ext = os.path.splitext(name)[1].lower()
            stem = os.path.splitext(name)[0]
            if ext in EXT_OK and (KEY_RE.search(stem) or rel_part.startswith("sql/") or stem in ("pom", ".gitignore", "Dockerfile")):
                local = os.path.join(OUT, rel_part.replace("/", os.sep))
                os.makedirs(os.path.dirname(local), exist_ok=True)
                try:
                    fr = s.get(WS + rel_part, timeout=60)
                    if fr.status_code == 200:
                        with open(local, "wb") as f:
                            f.write(fr.content)
                        downloaded.append((rel_part, len(fr.content)))
                except Exception as exc:  # noqa: BLE001
                    print("WARN download fail %s: %s" % (rel_part, exc), file=sys.stderr)


os.makedirs(OUT, exist_ok=True)
crawl(WS, "")
with open(os.path.join(OUT, "_tree.txt"), "w", encoding="utf-8") as f:
    f.write("\n".join(tree_lines))
print("dirs:", len(tree_lines), "files downloaded:", len(downloaded), "total bytes:", sum(n for _, n in downloaded))
for rel, n in downloaded:
    print("%8d  %s" % (n, rel))