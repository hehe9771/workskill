#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""Chrome 页面保活：通过 CDP 周期性刷新目标标签页，防止链接断开。

用法:
  python keepalive.py                     # 常驻循环（默认 600 秒一次）
  python keepalive.py --once              # 执行一次刷新后退出（验证 / 手动补刷用）
  python keepalive.py --url <URL>         # 固定保活目标 URL（未打开时自动开新标签）

配置默认值可被环境变量覆盖: KEEPALIVE_CDP_PORT / KEEPALIVE_INTERVAL / KEEPALIVE_URL / KEEPALIVE_LOG
"""
import argparse
import json
import os
import sys
import time
import urllib.request
from urllib.parse import urlsplit

import websocket  # websocket-client

RECV_TIMEOUT_SEC = 10


def build_parser():
    p = argparse.ArgumentParser(description="Chrome 页面保活（CDP 周期刷新）")
    p.add_argument("--port", type=int,
                   default=int(os.environ.get("KEEPALIVE_CDP_PORT", "9222")),
                   help="CDP 调试端口")
    p.add_argument("--interval", type=int,
                   default=int(os.environ.get("KEEPALIVE_INTERVAL", "600")),
                   help="刷新间隔（秒）")
    p.add_argument("--url", default=os.environ.get("KEEPALIVE_URL", ""),
                   help="固定保活的 URL，逗号分隔可多个（留空则自动选最近的网页标签）")
    p.add_argument("--log", default=os.environ.get("KEEPALIVE_LOG", ""),
                   help="日志文件路径（留空仅输出到控制台）")
    p.add_argument("--once", action="store_true",
                   help="只执行一次刷新后退出")
    return p


class KeepaliveLogger:
    """时间戳日志：控制台 + 可选文件。文件写失败不中断主流程，但必须显式报错。"""

    def __init__(self, path):
        self.path = path

    def write(self, msg):
        line = time.strftime("%Y-%m-%d %H:%M:%S") + " " + msg
        print(line, flush=True)
        if self.path:
            try:
                with open(self.path, "a", encoding="utf-8") as f:
                    f.write(line + "\n")
            except OSError as e:
                print(f"[log-error] 无法写日志文件 {self.path}: {e}", file=sys.stderr, flush=True)


def http_json(base, path, method="GET", timeout=5):
    req = urllib.request.Request(base + path, method=method)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8"))


def open_page(port, url):
    """通过浏览器级 WS Target.createTarget 打开新标签（HTTP /json/new 在新版 Chrome 上不导航）。"""
    ver = http_json(f"http://127.0.0.1:{port}", "/json/version")
    ws = websocket.create_connection(ver["webSocketDebuggerUrl"], timeout=RECV_TIMEOUT_SEC + 2)
    try:
        ws.send(json.dumps({"id": 1, "method": "Target.createTarget", "params": {"url": url}}))
        deadline = time.time() + RECV_TIMEOUT_SEC
        while time.time() < deadline:
            msg = json.loads(ws.recv())
            if msg.get("id") == 1:
                if "error" in msg:
                    raise RuntimeError(f"Target.createTarget 失败: {msg['error']}")
                return msg["result"]["targetId"]
        raise RuntimeError("Target.createTarget 响应超时")
    finally:
        ws.close()


def _origin_path(u):
    """去 query/fragment，用于 SPA 页面路由变化时的宽松匹配。"""
    s = urlsplit(str(u))
    return (s.scheme, s.netloc.lower(), s.path.rstrip("/") or "/")


def _match(target_url, pinned_url):
    """同源且 path 双向前缀匹配（容忍登录跳转、SPA 内部路由）。"""
    a, b = _origin_path(target_url), _origin_path(pinned_url)
    if a[:2] != b[:2]:
        return False
    pa, pb = a[2], b[2]
    return pa == pb or pa == "/" or pb == "/" or pa.startswith(pb + "/") or pb.startswith(pa + "/")


def pick_targets(port, pinned_urls, logf):
    """返回要保活的 target 列表；pinned_urls 非空时确保每个都已打开。"""
    base = f"http://127.0.0.1:{port}"

    def list_pages():
        targets = http_json(base, "/json")
        return [t for t in targets
                if t.get("type") == "page"
                and str(t.get("url", "")).startswith(("http://", "https://"))]

    if not pinned_urls:
        # /json 列表首个 ≈ 最近活跃的网页标签
        pages = list_pages()
        return [pages[0]] if pages else []
    result = []
    for u in pinned_urls:
        match = next((t for t in list_pages() if _match(t.get("url"), u)), None)
        if match is None:
            tid = open_page(port, u)
            logf.write(f"固定页面未打开，已自动开新标签: {u}")
            time.sleep(1)
            match = next((t for t in list_pages() if t.get("id") == tid), None)
            if match is None:
                raise RuntimeError(f"新开标签未出现在 target 列表: {u}")
        result.append(match)
    return result


def reload_page(ws_url):
    """通过 CDP Page.reload 刷新页面。成功返回 True，失败抛异常。"""
    ws = websocket.create_connection(ws_url, timeout=RECV_TIMEOUT_SEC + 2)
    try:
        ws.send(json.dumps({"id": 1, "method": "Page.reload", "params": {"ignoreCache": False}}))
        deadline = time.time() + RECV_TIMEOUT_SEC
        while time.time() < deadline:
            try:
                raw = ws.recv()
            except websocket.WebSocketTimeoutException:
                continue
            if not raw:
                continue
            msg = json.loads(raw)
            if msg.get("id") == 1:
                if "error" in msg:
                    raise RuntimeError(f"Page.reload 返回错误: {msg['error']}")
                return True
        raise RuntimeError("等待 Page.reload 响应超时")
    finally:
        ws.close()


def run_all(port, pinned_urls, logf):
    targets = pick_targets(port, pinned_urls, logf)
    if not targets:
        logf.write("等待中: 尚无打开的网页标签（仅统计 http/https 页面）")
        return False
    for t in targets:
        url = str(t.get("url", ""))
        title = str(t.get("title", ""))[:60]
        try:
            reload_page(t["webSocketDebuggerUrl"])
            logf.write(f"刷新成功: {title} | {url}")
        except Exception as e:
            logf.write(f"刷新失败: {url} | {e!r}")
    return True


def main():
    args = build_parser().parse_args()
    logf = KeepaliveLogger(args.log)
    pinned = [u.strip() for u in args.url.split(",") if u.strip()]
    mode = f"固定URL×{len(pinned)}" if pinned else "自动选最近标签"
    logf.write(f"保活启动: port={args.port} interval={args.interval}s {mode} once={args.once}")
    while True:
        try:
            run_all(args.port, pinned, logf)
        except Exception as e:
            logf.write(f"循环异常(下轮重试): {e!r}")
        if args.once:
            break
        time.sleep(args.interval)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        pass
