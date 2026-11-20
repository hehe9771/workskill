#!/usr/bin/env python3
"""JTL 三态统计：success / biz_reject / tech_error，并按 label 输出 p50/p90/p95/p99。

背景：JMeter 的 afterRequest 会把业务拒绝（响应体命中业务关键词）置为成功并给
label 追加 "#biz"；直接按 success 统计会把"快速拒绝"混进成功样本，拉低均值/分位。
本脚本把样本分成三态，分位数只对 success 计算。

兼容 Python 3.6+（压测机 python3 为 3.6）。

用法:
  python3 jtl_stats.py result.jtl [更多.jtl ...] [--json out.json] [--include-aux]
"""
import argparse
import csv
import json
import sys
from collections import defaultdict


AUX_LABELS = {'pickAction', 'bindAccount', 'monitor_activeThreads'}


def pct(sorted_values, p):
    if not sorted_values:
        return 0
    if len(sorted_values) == 1:
        return sorted_values[0]
    idx = int(round((len(sorted_values) - 1) * p / 100.0))
    return sorted_values[idx]


def parse_jtl(path, include_aux):
    stats = defaultdict(lambda: {
        'n': 0, 'success': 0, 'biz': 0, 'tech': 0,
        'success_elapsed': [], 'biz_elapsed': [], 'tech_elapsed': [],
    })
    first_ts = None
    last_ts = None
    with open(path, newline='', encoding='utf-8', errors='replace') as handle:
        reader = csv.DictReader(handle)
        for row in reader:
            label = row.get('label') or ''
            base = label.split('#', 1)[0]
            if not include_aux and base in AUX_LABELS:
                continue
            is_biz = '#biz' in label
            ok = str(row.get('success', '')).lower() == 'true'
            elapsed = int(float(row.get('elapsed') or 0))
            ts = int(float(row.get('timeStamp') or 0))
            first_ts = ts if first_ts is None else min(first_ts, ts)
            last_ts = ts if last_ts is None else max(last_ts, ts)
            entry = stats[base]
            entry['n'] += 1
            if ok and is_biz:
                entry['biz'] += 1
                entry['biz_elapsed'].append(elapsed)
            elif ok:
                entry['success'] += 1
                entry['success_elapsed'].append(elapsed)
            else:
                entry['tech'] += 1
                entry['tech_elapsed'].append(elapsed)
    return {'path': path, 'first_ts': first_ts, 'last_ts': last_ts, 'labels': stats}


def summarize(result):
    rows = []
    for label, s in result['labels'].items():
        se = sorted(s['success_elapsed'])
        n = s['n']
        rows.append({
            'label': label,
            'n': n,
            'success': s['success'],
            'biz_reject': s['biz'],
            'tech_error': s['tech'],
            'tech_rate': (float(s['tech']) / n * 100) if n else 0.0,
            'biz_rate': (float(s['biz']) / n * 100) if n else 0.0,
            'avg_success_ms': (float(sum(se)) / len(se)) if se else 0.0,
            'p50': pct(se, 50),
            'p90': pct(se, 90),
            'p95': pct(se, 95),
            'p99': pct(se, 99),
            'max': se[-1] if se else 0,
        })
    return sorted(rows, key=lambda r: -r['n'])


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('jtl', nargs='+')
    parser.add_argument('--json', dest='json_out')
    parser.add_argument('--include-aux', action='store_true')
    args = parser.parse_args()

    output = []
    for path in args.jtl:
        result = parse_jtl(path, args.include_aux)
        rows = summarize(result)
        duration = max(1, round(((result['last_ts'] or 0) - (result['first_ts'] or 0)) / 1000.0))
        total = {k: sum(r[k] for r in rows) for k in ('n', 'success', 'biz_reject', 'tech_error')}
        total_rate = float(total['n']) / duration
        print('== %s' % path)
        print('   window=%ss samples=%s (aux %s) http_rate=%.1f/s'
              % (duration, total['n'], 'included' if args.include_aux else 'excluded', total_rate))
        print('   success=%s biz_reject=%s tech_error=%s (%.3f%%)'
              % (total['success'], total['biz_reject'], total['tech_error'],
                 float(total['tech_error']) / max(1, total['n']) * 100))
        print('')
        print('| label | n | success | biz_reject | tech_error | tech% | biz% | avg(success) | p50 | p90 | p95 | p99 | max |')
        print('|---|---|---|---|---|---|---|---|---|---|---|---|---|')
        for r in rows:
            print('| {label} | {n} | {success} | {biz_reject} | {tech_error} | {tech_rate:.2f}% | '
                  '{biz_rate:.1f}% | {avg_success_ms:.0f}ms | {p50} | {p90} | {p95} | {p99} | {max} |'.format(**r))
        print('')
        output.append({'path': path, 'duration_s': duration, 'totals': total,
                       'http_rate': total_rate, 'labels': rows})

    if args.json_out:
        with open(args.json_out, 'w', encoding='utf-8') as handle:
            json.dump(output, handle, ensure_ascii=False, indent=1)
        print('saved %s' % args.json_out)
    return 0


if __name__ == '__main__':
    sys.exit(main())