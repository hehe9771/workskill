#!/usr/bin/env python3
"""attack/agent.py — 执行面：执行一个 stage，按秒回报，随时可被停。

协议见 docs/superpowers/specs/2026-12-06-attack-framework-v2-design.md §5.2。
硬约束：
  * stdout 只写协议（一行一个 JSON）；日志一律 stderr
  * stdin 读到 EOF / 收到 stop / 哨兵文件出现 / deadline 到 → 1 秒内关闭全部连接退出
  * lease 自己再校验一遍（白名单 + ack + 参数硬顶），不全信 controller

用法（正常由 controller 拉起）:
  python3 agent.py --stdio --allow mock-target.invalid:8443 --i-own-target [--sentinel /var/run/x.stop]
"""
import argparse
import asyncio
import json
import os
import platform
import queue
import sys
import threading
import time
import traceback

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from lib import engine, registry  # noqa: E402

PROTOCOL_VERSION = 1
AGENT_VERSION = "2.0.0"
ACK_TOKEN = "I_OWN_THIS_TARGET"
DEFAULT_SENTINEL = ("/var/run/snowy-attack.stop" if os.name == "posix"
                    else os.path.join(os.environ.get("TEMP", "."), "snowy-attack.stop"))


def _log(msg):
    sys.stderr.write("[agent] %s\n" % msg)
    sys.stderr.flush()


# --------------------------------------------------------------------------- #
# 协议输出（单写者，加锁）
# --------------------------------------------------------------------------- #
class Wire(object):
    def __init__(self, stream=None):
        self.stream = stream or sys.stdout
        self._lock = threading.Lock()

    def send(self, obj):
        line = json.dumps(obj, ensure_ascii=False)
        with self._lock:
            self.stream.write(line + "\n")
            self.stream.flush()


class QueueWire(object):
    """把协议报文塞进 mp.Queue（子进程用，避免依赖 stdout）。"""

    def __init__(self, queue_obj, shard):
        self.q = queue_obj
        self.shard = shard
        self._lock = threading.Lock()

    def send(self, obj):
        row = dict(obj)
        row["shard"] = self.shard
        self.q.put(row)


class ProcStop(object):
    """把 mp.Event 包成 StageRun 认识的 stop 接口。"""

    def __init__(self, event):
        self._ev = event

    def is_set(self):
        return self._ev.is_set()

    def set(self):
        self._ev.set()

    def clear(self):
        self._ev.clear()


def _shard_entry(lease, conns, share, q, ev, shard_id):
    """子进程入口：跑一份分片，采样与结算都走队列。"""
    from lib import mocknet
    mocknet.maybe_install_from_env()
    try:
        sub = dict(lease)
        sub["conns"] = conns
        if share:
            sub["budget_share"] = share
        run = StageRun(sub, QueueWire(q, shard_id), ProcStop(ev))
        run.run()
    except Exception:  # noqa: BLE001 - 分片崩了要回传，不能静默
        q.put({"type": "shard_crash", "shard": shard_id,
               "err": traceback.format_exc()[-800:]})


# --------------------------------------------------------------------------- #
# 资源探针
# --------------------------------------------------------------------------- #
_PROBE_WARNED = set()


def _warn_once(key, msg):
    """探针降级只吼一次，避免每秒刷屏。"""
    if key in _PROBE_WARNED:
        return
    _PROBE_WARNED.add(key)
    _log(msg)


def proc_stats():
    """返回 (rss_mb, fd_count)；Windows 无 /proc 时返回 (None, None)。

    ATTACK_FAKE_FD / ATTACK_FAKE_RSS 是测试钩子：让资源看护在没有 /proc 的机器上
    也能被验证（生产不设这两个变量）。
    """
    fake_fd = os.environ.get("ATTACK_FAKE_FD")
    fake_rss = os.environ.get("ATTACK_FAKE_RSS")
    if fake_fd or fake_rss:
        return (float(fake_rss) if fake_rss else None,
                int(fake_fd) if fake_fd else None)
    rss = fd = None
    try:
        with open("/proc/self/status", "r", encoding="utf-8") as fh:
            for line in fh:
                if line.startswith("VmRSS:"):
                    rss = int(line.split()[1]) / 1024.0
                    break
    except Exception as exc:  # noqa: BLE001 - 无 /proc 时降级
        _warn_once("rss", "读取 /proc 失败（%s），内存看护降级" % exc)
        rss = None
    try:
        fd = len(os.listdir("/proc/self/fd"))
    except Exception as exc:  # noqa: BLE001
        _warn_once("fd", "读取 /proc/self/fd 失败（%s），FD 看护降级" % exc)
        fd = None
    return rss, fd


def fd_limit():
    fake = os.environ.get("ATTACK_FAKE_FD_LIMIT")
    if fake:
        return int(fake)
    try:
        import resource
        return resource.getrlimit(resource.RLIMIT_NOFILE)[0]
    except Exception as exc:  # noqa: BLE001
        _warn_once("fd_limit", "读取 fd 上限失败（%s），不做 FD 看护" % exc)
        return None


# --------------------------------------------------------------------------- #
# 单个 stage
# --------------------------------------------------------------------------- #
class StageRun(object):
    def __init__(self, lease, wire, stop_event):
        self.lease = lease
        self.wire = wire
        self.stop_event = stop_event
        self.stage_id = lease.get("stage_id")
        self.reason = "done"
        self.result = {}

    # ---- 校验 ------------------------------------------------------------- #
    def validate(self, allow, ack_ok, limits):
        target = self.lease.get("target") or {}
        host = str(target.get("host") or "").lower()
        port = int(target.get("port") or 0)
        if self.lease.get("ack") != ACK_TOKEN or not ack_ok:
            return "ack 校验失败（agent 未获授权或 lease 未带确认串）"
        if not allow:
            return "agent 未配置 --allow"
        if not any(_matches(host, port, a) for a in allow):
            return "目标 %s:%s 不在 agent 白名单 %s" % (host, port, list(allow))
        if int(self.lease.get("conns") or 0) <= 0:
            return "conns 必须 > 0"
        if limits:
            if int(self.lease.get("conns") or 0) > int(limits.get("max_conns") or 0) > 0:
                return "conns 超过硬顶 %s" % limits.get("max_conns")
            if float(self.lease.get("rps") or 0) > float(limits.get("max_rps") or 0) > 0:
                return "rps 超过硬顶 %s" % limits.get("max_rps")
        for mode in [m.strip() for m in str(self.lease.get("mode") or "http").split(",") if m.strip()]:
            if mode not in registry.MODES:
                return "未知模式 %s" % mode
        return None

    # ---- 执行 ------------------------------------------------------------- #
    def run(self):
        lease = self.lease
        target = engine.Target(
            host=lease["target"]["host"], port=lease["target"]["port"],
            tls=bool(lease["target"].get("tls")), path=lease["target"].get("path") or "/",
            method=lease["target"].get("method") or "GET",
            sni=lease["target"].get("sni") or lease["target"]["host"],
            host_header=lease["target"].get("host_header") or "")
        opts = dict(lease.get("opts") or {})
        opts.setdefault("paths", lease.get("paths") or ["/"])

        mode = str(lease.get("mode") or "http")
        conns = max(1, int(lease.get("conns") or 1))
        duration = float(lease.get("duration") or 0)
        rps = float(lease.get("rps") or 0)
        share = lease.get("budget_share") or {}
        fd_soft_pct = float(opts.get("fd_soft_pct") or 70)
        fd_hard_pct = float(opts.get("fd_hard_pct") or 90)
        rss_budget = float(opts.get("rss_budget_mb") or 0)

        if rps > 0:
            loops = rps / max(1, int(opts.get("pipeline") or 1))
            per_conn = loops / conns
            opts["interval"] = 1.0 / per_conn if per_conn > 0 else 0.0
        else:
            opts["interval"] = 0.0

        ctx = engine.Ctx(target, mode, opts)
        # 精确预算：把 controller 分给本 agent 的额度变成每条请求的前置检查
        if share.get("requests"):
            ctx.request_cap = int(share["requests"])
        if share.get("bytes"):
            ctx.byte_cap = int(share["bytes"])
        if mode in engine.TLS_MODES or target.tls:
            ctx.ssl_ctx = engine.make_ssl_ctx(insecure=True)

        started = time.time()
        deadline = started + duration if duration else None
        modes = [m.strip() for m in mode.split(",") if m.strip()]
        per_mode = _distribute(conns, len(modes))
        limit_fd = fd_limit()

        async def _runner():
            ctx.stop = asyncio.Event()
            tasks = []
            for mname, share_conns in zip(modes, per_mode):
                spec = registry.MODES[mname]
                tasks += [asyncio.ensure_future(spec(ctx, i)) for i in range(share_conns)]
            last_snap = ctx.stats.snap()
            last_out = ctx.out_bytes
            last_ts = time.time()
            try:
                while True:
                    await asyncio.sleep(0.5)
                    now = time.time()
                    if self.stop_event.is_set():
                        self.reason = self.reason if self.reason != "done" else "stop"
                        break
                    if deadline and now >= deadline:
                        break

                    # 预算兜底裁剪（controller 侧 1 秒判定窗口内不能超发）
                    spent_req = ctx.stats.ok + ctx.stats.err
                    if share.get("requests") and spent_req >= int(share["requests"]):
                        self.reason = "budget"
                        break
                    if share.get("bytes") and ctx.out_bytes >= int(share["bytes"]):
                        self.reason = "budget"
                        break

                    # 资源看护
                    rss, fd = proc_stats()
                    if fd and limit_fd:
                        used = fd / float(limit_fd) * 100.0
                        if used >= fd_hard_pct:
                            self.reason = "fd"
                            break
                        if used >= fd_soft_pct:
                            shed = max(1, conns // 10)
                            closed = engine.shed_idle(ctx, shed)
                            _log("soft shed %d 连接（FD %.0f%%）" % (closed, used))
                    if rss and rss_budget and rss >= rss_budget:
                        self.reason = "rss"
                        break

                    # 每秒上报：传输层 + 应用层分类 + 这一秒的 p50/p95
                    if now - last_ts >= 1.0:
                        iv = ctx.stats.take_interval()
                        snap = ctx.stats.snap()
                        self.wire.send({
                            "v": PROTOCOL_VERSION, "type": "sample",
                            "stage_id": self.stage_id, "t": now,
                            "ok": iv["ok"], "err": iv["err"],
                            "server_err": iv["server_err"], "blocked": iv["blocked"],
                            "client_err": iv["client_err"], "challenge": iv["challenge"],
                            "status": iv["status"],
                            "p50_ms": iv["p50_ms"], "p95_ms": iv["p95_ms"],
                            "lat": iv.get("lat"), "lat_avg_ms": iv["lat_avg_ms"],
                            "requests": iv["requests"],
                            "bytes": iv["bytes"],          # 总流量（请求 + 响应）
                            "out_bytes": int(ctx.out_bytes - last_out),  # 出向，预算用
                            "conns_open": snap["conns_open"],
                            "rss_mb": rss, "fd": fd,
                            "shed": ctx.shed_count,
                        })
                        last_snap, last_out, last_ts = snap, ctx.out_bytes, now
            finally:
                ctx.stop.set()
                for t in tasks:
                    t.cancel()
                results = await asyncio.gather(*tasks, return_exceptions=True)
                if any(isinstance(r, engine.BudgetStop) for r in results):
                    self.reason = "budget"

        loop = asyncio.new_event_loop()
        try:
            loop.run_until_complete(_runner())
        finally:
            loop.close()

        snap = ctx.stats.snap()
        self.result = {
            "v": PROTOCOL_VERSION, "type": "stage_done", "stage_id": self.stage_id,
            "ok": snap["ok"], "err": snap["err"], "bytes": snap["bytes"],
            "out_bytes": int(ctx.out_bytes),
            "elapsed": round(time.time() - started, 2),
            "restarts": 0, "reason": self.reason, "shed": ctx.shed_count,
            "conns_total": snap["conns_total"],
            # 应用层分类：controller 的 stage 汇总以这份精确值为准
            "server_err": snap["server_err"], "blocked": snap["blocked"],
            "client_err": snap["client_err"], "challenge": snap["challenge"],
            "requests": snap["requests"],
            "status_counts": snap["status_counts"],
            "p50_ms": snap["p50_ms"], "p95_ms": snap["p95_ms"],
        }
        return self.result


def _distribute(total, n):
    base = int(total) // n
    rest = int(total) % n
    return [base + (1 if i < rest else 0) for i in range(n)]


def run_with_workers(run, workers, parent_stop):
    """workers>1：每个分片一个子进程（跨平台，不依赖 multiprocessing 的 pickle）。

    Windows 上 mp.Process 传递模块内函数会因为 `__main__` 无法 unpickle 而失败，
    所以这里用「子进程 + JSON 行」：与 controller↔agent 的协议同构，代价是每个分片
    多一次进程启动（毫秒级）。
    """
    import subprocess
    import tempfile

    from lib import transport

    n = max(1, int(workers))
    conns = max(n, int(run.lease.get("conns") or n))
    parts = _distribute(conns, n)
    share = run.lease.get("budget_share") or {}
    sub_share = {}
    if share.get("requests"):
        sub_share["requests"] = max(1, int(share["requests"]) // n)
    if share.get("bytes"):
        sub_share["bytes"] = max(1, int(share["bytes"]) // n)

    allow = "%s:%s" % (run.lease["target"]["host"], run.lease["target"]["port"])
    argv_base = [sys.executable, os.path.abspath(__file__), "--stdio", "--i-own-target",
                 "--allow", allow, "--workers", "1",
                 "--sentinel", run.lease.get("sentinel") or DEFAULT_SENTINEL]
    channels, tmp_paths = [], []
    for idx, c in enumerate(parts):
        sub = dict(run.lease)
        sub["conns"] = c
        if sub_share:
            sub["budget_share"] = sub_share
        fd, path = tempfile.mkstemp(prefix="attack-shard-", suffix=".json")
        with os.fdopen(fd, "w", encoding="utf-8") as fh:
            json.dump(sub, fh)
        tmp_paths.append(path)
        channels.append(transport.LocalChannel(argv_base + ["--shard-lease", path],
                                               cwd=os.path.dirname(os.path.abspath(__file__))))

    finals, crashes = [], []
    deadline = time.time() + float(run.lease.get("duration") or 0) + 30
    while time.time() < deadline:
        if parent_stop.is_set():
            break
        # 只要还有任何一个分片通道没 EOF，就继续收；不能用「某次读超时」当结束条件
        for ch in channels:
            if ch.eof:
                continue
            while True:
                msg = ch.read_line(timeout=0.05)
                if msg is None:
                    break
                kind = msg.get("type")
                if kind == "sample":
                    run.wire.send(msg)
                elif kind == "stage_done":
                    finals.append(msg)
                elif kind == "shard_crash":
                    crashes.append(msg)
        if all(ch.eof for ch in channels):
            break

    for ch in channels:
        ch.close()
    for path in tmp_paths:
        try:
            os.unlink(path)
        except OSError:
            pass

    def total(key):
        return sum(int(f.get(key) or 0) for f in finals)

    reason = "done"
    for f in finals:
        if f.get("reason") in ("budget", "fd", "rss"):
            reason = f["reason"]
            break

    return {
        "v": PROTOCOL_VERSION, "type": "stage_done", "stage_id": run.stage_id,
        "ok": total("ok"), "err": total("err"), "bytes": total("bytes"),
        "out_bytes": total("out_bytes"),
        "server_err": total("server_err"), "blocked": total("blocked"),
        "client_err": total("client_err"), "challenge": total("challenge"),
        "requests": total("requests"), "shed": total("shed"),
        "status_counts": _merge_status(finals),
        "p50_ms": max([int(f.get("p50_ms") or 0) for f in finals] or [0]),
        "p95_ms": max([int(f.get("p95_ms") or 0) for f in finals] or [0]),
        "elapsed": round(max([float(f.get("elapsed") or 0) for f in finals] or [0]), 2),
        "restarts": 0, "reason": reason, "workers": n,
        "shards": len(finals), "crashes": len(crashes),
        "conns_total": total("conns_total"),
    }


def _merge_status(rows):
    out = {}
    for row in rows:
        for code, count in (row.get("status_counts") or {}).items():
            out[str(code)] = out.get(str(code), 0) + int(count)
    return out


def _matches(host, port, entry):
    entry = str(entry).strip().lower()
    if not entry:
        return False
    if entry == host or entry == "%s:%d" % (host, port):
        return True
    if entry.startswith("*.") and host.endswith(entry[1:]):
        return True
    return False


# --------------------------------------------------------------------------- #
# 主循环
# --------------------------------------------------------------------------- #
class Agent(object):
    def __init__(self, args, wire=None):
        self.args = args
        self.wire = wire or Wire()
        self.inbox = queue.Queue()
        self.stop_event = threading.Event()
        self.current = None
        self.sentinel = args.sentinel

    def _stdin_pump(self):
        try:
            for line in sys.stdin:
                self.inbox.put(line)
        finally:
            self.inbox.put(None)

    def _sentinel_hit(self):
        return bool(self.sentinel) and os.path.exists(self.sentinel)

    def send_hello(self):
        # 只上报「能力」，不上报「身份」：主机名 / PID / 平台一律不发
        self.wire.send({
            "v": PROTOCOL_VERSION, "type": "hello", "agent_version": AGENT_VERSION,
            "agent_id": getattr(self.args, "agent_id", None) or "local-agent",
            "cpu": os.cpu_count(), "has_proc": os.path.isdir("/proc/self"),
        })

    def handle_lease(self, msg):
        # 上一个 stage 还没退干净就先等，避免两个 stage 抢同一批连接
        deadline = time.time() + 5.0
        while self.current is not None and time.time() < deadline:
            time.sleep(0.05)
        run = StageRun(msg, self.wire, self.stop_event)
        reason = run.validate(self.args.allow, self.args.own_target,
                              {"max_conns": 0, "max_rps": 0})
        if reason:
            self.wire.send({"v": PROTOCOL_VERSION, "type": "ack",
                            "stage_id": msg.get("stage_id"), "accepted": False,
                            "reason": reason})
            _log("拒绝 lease: %s" % reason)
            return None
        self.wire.send({"v": PROTOCOL_VERSION, "type": "ack",
                        "stage_id": msg.get("stage_id"), "accepted": True})
        self.stop_event.clear()
        self.current = run
        t = threading.Thread(target=self._run_stage, args=(run,), daemon=True)
        t.start()
        return t

    def _run_stage(self, run):
        try:
            workers = int(getattr(self.args, "workers", 1) or 1)
            if workers > 1:
                result = run_with_workers(run, workers, self.stop_event)
            else:
                result = run.run()
        except Exception:  # noqa: BLE001 - 阶段异常要回报，不能悄悄死
            _log("stage 异常:\n" + traceback.format_exc())
            result = {"v": PROTOCOL_VERSION, "type": "stage_done",
                      "stage_id": run.stage_id, "ok": 0, "err": 0, "bytes": 0,
                      "elapsed": 0, "restarts": 0, "reason": "error"}
        self.wire.send(result)
        self.current = None

    def loop(self):
        threading.Thread(target=self._stdin_pump, daemon=True).start()
        self.send_hello()
        while True:
            if self._sentinel_hit():
                _log("哨兵文件出现，停止")
                self.stop_event.set()
                break
            try:
                line = self.inbox.get(timeout=0.25)
            except queue.Empty:
                continue
            if line is None:
                _log("stdin EOF，停止（controller 可能已退出）")
                self.stop_event.set()
                break
            line = line.strip()
            if not line:
                continue
            try:
                msg = json.loads(line)
            except ValueError:
                _log("忽略非法 JSON 行: %r" % line[:120])
                continue
            mtype = msg.get("type")
            if mtype == "lease":
                self.handle_lease(msg)
            elif mtype == "stop":
                _log("收到 stop: %s（只停当前 stage，agent 继续待命）" % msg.get("reason"))
                self.stop_event.set()
                # 等当前 stage 收尾再接受下一个 lease；但不退出进程
                deadline = time.time() + 5.0
                while self.current is not None and time.time() < deadline:
                    time.sleep(0.05)
            elif mtype == "bye":
                self.stop_event.set()
                break
            elif mtype == "ping":
                self.wire.send({"v": PROTOCOL_VERSION, "type": "pong", "t": time.time()})

        # 收尾：等当前 stage 退出，再发 bye
        deadline = time.time() + 3.0
        while self.current is not None and time.time() < deadline:
            time.sleep(0.05)
        self.wire.send({"v": PROTOCOL_VERSION, "type": "bye", "t": time.time()})
        return 0


def run_shard_file(path, args):
    """分片模式：父 agent 用子进程拉起，lease 从文件读，报文走 stdout。"""
    with open(path, "r", encoding="utf-8-sig") as fh:   # 容忍 BOM
        lease = json.load(fh)
    run = StageRun(lease, Wire(), threading.Event())
    result = run.run()
    run.wire.send(result)      # 分片自己把 stage_done 交回父进程
    return 0


def main(argv=None):
    from lib import mocknet
    mocknet.maybe_install_from_env()   # ATTACK_MOCK=1 时全程零出网（测试用）
    from lib import plugins
    plugins.load_all()

    ap = argparse.ArgumentParser(description="attack agent：执行面")
    ap.add_argument("--stdio", action="store_true", help="stdio JSONL 协议模式（默认）")
    ap.add_argument("--allow", action="append", default=None,
                    help="允许打击的 host[:port]，可多次；agent 自己也会校验")
    ap.add_argument("--i-own-target", dest="own_target", action="store_true")
    ap.add_argument("--sentinel", default=DEFAULT_SENTINEL)
    ap.add_argument("--workers", type=int, default=1,
                    help="进程内并发分片数；本轮实现为 1（>1 会告警并按 1 跑）")
    ap.add_argument("--id", dest="agent_id", default=None,
                    help="本 agent 的标识（默认 local-agent）；不要填主机名/IP")
    ap.add_argument("--quiet", action="store_true")
    ap.add_argument("--shard-lease", default=None, help=argparse.SUPPRESS)
    args = ap.parse_args(argv)

    if not args.allow:
        ap.error("必须给 --allow（agent 侧纵深防御，不信任 controller）")
    if not args.own_target:
        ap.error("必须给 --i-own-target")

    if args.shard_lease:
        return run_shard_file(args.shard_lease, args)
    return Agent(args).loop()


if __name__ == "__main__":
    sys.exit(main())