#!/usr/bin/env python3
"""从 Rancher 获取指定集群的 kubeconfig 文件。

用法: python rancher_kubeconfig.py <base_url> <username> <password> <out_file> [cluster_name]
"""
import json
import sys

import requests
import urllib3

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

BASE = sys.argv[1].rstrip("/")
USER = sys.argv[2]
PASS = sys.argv[3]
OUT = sys.argv[4]
WANT = sys.argv[5] if len(sys.argv) > 5 else ""

s = requests.Session()
s.verify = False
s.headers.update({"Content-Type": "application/json"})

r = s.post(
    BASE + "/v3-public/localProviders/local?action=login",
    data=json.dumps({"username": USER, "password": PASS, "ttl": 3600000}),
    timeout=20,
)
r.raise_for_status()
token = r.json()["token"]
s.headers["Authorization"] = "Bearer " + token

rc = s.get(BASE + "/v3/clusters?limit=100", timeout=20)
rc.raise_for_status()
clusters = rc.json().get("data", [])
print("clusters:")
for c in clusters:
    print("  %s  %s  state=%s" % (c.get("id"), c.get("name"), c.get("state")))

target = None
for c in clusters:
    if WANT and (WANT in (c.get("name") or "") or WANT == c.get("id")):
        target = c
        break
if target is None:
    target = clusters[0] if clusters else None
if not target:
    print("ERROR: 无集群", file=sys.stderr)
    sys.exit(3)

rk = s.post(BASE + "/v3/clusters/%s?action=generateKubeconfig" % target["id"], timeout=20)
rk.raise_for_status()
config = rk.json()["config"]
with open(OUT, "w", encoding="utf-8") as f:
    f.write(config)
print("kubeconfig saved: %s (cluster %s %s)" % (OUT, target.get("id"), target.get("name")))