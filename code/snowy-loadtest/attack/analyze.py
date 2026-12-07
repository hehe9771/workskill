#!/usr/bin/env python3
"""attack/analyze.py — 从 samples.jsonl 汇总打击效果。

用法:
  python3 analyze.py out/20261206-101500
  python3 analyze.py out/run1 out/run2 --json merged.json

判断口径（和压测一样只看三态）：打出去的请求（ok）、失败的连接（err）、
以及 RPS 是否随并发线性上升后掉头 —— 掉头点就是目标被打穿的位置。
"""
import argparse
import json
import os
import sys


def load_samples(run_dir):
    path = os.path.join(run_dir, "samples.jsonl")
    rows = []
    if not os.path.exists(path):
        return rows
    with open(path, "r", encoding="utf-8") as fh:
        for lineno, line in enumerate(fh, 1):
            line = line.strip()
            if not line:
                continue
            try:
                rows.append(json.loads(line))
            except ValueError as exc:
                sys.stderr.write("[analyze] 跳过坏行 %s:第 %d 行: %s\n"
                                 % (path, lineno, exc))
    return rows


def summarize_run(run_dir):
    rows = load_samples(run_dir)
    summary_path = os.path.join(run_dir, "summary.json")
    summary = {}
    if os.path.exists(summary_path):
        with open(summary_path, "r", encoding="utf-8") as fh:
            summary = json.load(fh)
    if not rows and not summary:
        return None

    rps = [r.get("ok", 0) for r in rows]
    errs = [r.get("err", 0) for r in rows]
    bytes_ = [r.get("bytes", 0) for r in rows]
    n = len(rps) or 1

    # 找掉头点：RPS 峰值出现的位置之后，连续 3 秒低于峰值 70%
    peak = max(rps) if rps else 0
    peak_idx = rps.index(peak) if rps else 0
    collapse_at = None
    for i in range(peak_idx, len(rps) - 2):
        if all(rps[i + k] < peak * 0.7 for k in range(3)):
            collapse_at = i
            break

    return {
        "run": os.path.abspath(run_dir),
        "seconds": n,
        "peak_rps": peak,
        "avg_rps": round(sum(rps) / n, 1),
        "total_ok": sum(rps),
        "total_err": sum(errs),
        "err_rate_pct": round(100.0 * sum(errs) / max(1, sum(rps) + sum(errs)), 2),
        "throughput_mb_s_peak": round(max(bytes_) / 1048576.0, 2) if bytes_ else 0.0,
        "throughput_mb_s_avg": round((sum(bytes_) / n) / 1048576.0, 2) if bytes_ else 0.0,
        "collapse_at_s": collapse_at,
        "declared": {k: summary.get(k) for k in ("avg_rps", "peak_rps", "peak_conns")} if summary else {},
    }


def fmt_table(results):
    head = ("run", "peak_rps", "avg_rps", "err%", "MB/s", "collapse")
    lines = ["%-46s %10s %10s %7s %8s %9s" % head]
    for r in results:
        lines.append("%-46s %10d %10.1f %7.2f %8.2f %9s"
                     % (os.path.basename(r["run"]), r["peak_rps"], r["avg_rps"],
                        r["err_rate_pct"], r["throughput_mb_s_avg"],
                        "s%d" % r["collapse_at_s"] if r["collapse_at_s"] is not None else "-"))
    return "\n".join(lines)


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("runs", nargs="+", help="runner --out 产物目录")
    ap.add_argument("--json", dest="json_out", default=None)
    args = ap.parse_args(argv)

    results = [s for s in (summarize_run(d) for d in args.runs) if s]
    if not results:
        print("没有任何可解析的产物（需要 <out>/samples.jsonl）", file=sys.stderr)
        return 2

    print(fmt_table(results))
    if len(results) > 1:
        print("\n合计: ok=%d err=%d 峰值RPS=%d"
              % (sum(r["total_ok"] for r in results),
                 sum(r["total_err"] for r in results),
                 max(r["peak_rps"] for r in results)))

    if args.json_out:
        with open(args.json_out, "w", encoding="utf-8") as fh:
            json.dump(results, fh, ensure_ascii=False, indent=2)
        print("\n[json] %s" % os.path.abspath(args.json_out))
    return 0


if __name__ == "__main__":
    sys.exit(main())