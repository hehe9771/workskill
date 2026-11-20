#!/usr/bin/env python3
"""Pre-flight gate for load tests (read-only).

Blocks a run when the environment is unhealthy (nodes not ready, node memory high,
pods not running, middleware down). Exit code 10 = refuse to start the test.

Usage:
  python preflight_guard.py --kubeconfig conf/kubeconfig-snowy.yaml
  python preflight_guard.py --node-mem-max 65 --json out.json
  python preflight_guard.py --skip-middleware
"""
import argparse
import json
import subprocess
import sys


def run(cmd, timeout=30):
    try:
        proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
        return proc.returncode, proc.stdout, proc.stderr
    except Exception as exc:  # noqa: BLE001 - report failures, never swallow
        return -1, '', str(exc)


class Report:
    def __init__(self):
        self.items = []
        self.failed = False

    def add(self, name, ok, detail, fatal=True):
        self.items.append({'check': name, 'ok': ok, 'fatal': fatal, 'detail': detail})
        if not ok and fatal:
            self.failed = True
        mark = 'PASS' if ok else ('FAIL' if fatal else 'WARN')
        print('[%s] %s: %s' % (mark, name, detail))


def kubectl(kubeconfig, args, timeout=30):
    cmd = ['kubectl']
    if kubeconfig:
        cmd += ['--kubeconfig', kubeconfig]
    return run(cmd + args, timeout)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--kubeconfig', default='conf/kubeconfig-snowy.yaml')
    parser.add_argument('--namespace', default='snowy-cloud')
    parser.add_argument('--node-mem-max', type=float, default=65.0)
    parser.add_argument('--json', dest='json_out')
    parser.add_argument('--skip-middleware', action='store_true')
    args = parser.parse_args()

    report = Report()

    # 1. nodes ready
    rc, out, err = kubectl(args.kubeconfig, ['get', 'nodes', '--no-headers'])
    if rc != 0:
        report.add('nodes-ready', False, 'kubectl failed: %s' % (err.strip()[:200] or out.strip()[:200]))
    else:
        nodes = []
        for line in out.strip().splitlines():
            parts = line.split()
            if len(parts) >= 2:
                nodes.append((parts[0], parts[1]))
        not_ready = [n for n, s in nodes if s != 'Ready']
        report.add('nodes-ready', not not_ready,
                   '%d/%d Ready%s' % (len(nodes) - len(not_ready), len(nodes),
                                      '' if not not_ready else ', not ready: ' + ','.join(not_ready)))

    # 2. node memory
    rc, out, err = kubectl(args.kubeconfig, ['top', 'nodes', '--no-headers'])
    if rc != 0:
        report.add('node-memory', False, 'metrics unavailable: %s' % (err.strip()[:160] or out.strip()[:160]))
    else:
        over, values = [], []
        for line in out.strip().splitlines():
            parts = line.split()
            if len(parts) >= 5:
                name, pct = parts[0], parts[4].rstrip('%')
                try:
                    value = float(pct)
                except ValueError:
                    continue
                values.append('%s=%s%%' % (name, pct))
                if value > args.node_mem_max:
                    over.append('%s=%s%%' % (name, pct))
        report.add('node-memory', not over,
                   ('all <=%.0f%%: %s' % (args.node_mem_max, ' '.join(values))) if not over
                   else 'over %.0f%%: %s' % (args.node_mem_max, ','.join(over)))

    # 3. pods
    rc, out, err = kubectl(args.kubeconfig, ['-n', args.namespace, 'get', 'pods', '--no-headers'])
    if rc != 0:
        report.add('pod-status', False, 'kubectl failed: %s' % (err.strip()[:200] or out.strip()[:200]))
    else:
        bad, restarts = [], 0
        for line in out.strip().splitlines():
            parts = line.split()
            if len(parts) < 4:
                continue
            name, status, restart = parts[0], parts[2], parts[3]
            try:
                restarts += int(restart)
            except ValueError:
                pass
            if status not in ('Running', 'Completed', 'Succeeded'):
                bad.append('%s(%s)' % (name, status))
        report.add('pod-status', not bad,
                   'all Running/Completed' if not bad else 'bad pods: ' + ','.join(bad[:8]))
        report.add('pod-restarts', restarts == 0,
                   'cumulative restarts=%d%s' % (restarts, '' if restarts == 0 else ' (confirm if historical)'),
                   fatal=False)

    # 4. middleware
    if not args.skip_middleware:
        rc, out, _ = kubectl(args.kubeconfig, ['-n', args.namespace, 'get', 'pods', '-l', 'app=nacos',
                                               '-o', 'jsonpath={.items[0].metadata.name}'])
        pod = out.strip()
        if pod:
            rc, out, err = kubectl(args.kubeconfig, ['-n', args.namespace, 'exec', pod, '--', 'curl', '-fsS',
                                                     '--max-time', '5',
                                                     'http://localhost:8848/nacos/v1/console/health/readiness'], timeout=20)
            report.add('nacos-health', rc == 0, 'readiness OK' if rc == 0 else (err.strip()[:150] or 'curl failed'))
        else:
            report.add('nacos-health', False, 'no pod with app=nacos')

        rc, out, _ = kubectl(args.kubeconfig, ['-n', args.namespace, 'get', 'pods', '-l', 'app=redis',
                                               '-o', 'jsonpath={.items[0].metadata.name}'])
        pod = out.strip()
        if pod:
            rc, out, err = kubectl(args.kubeconfig, ['-n', args.namespace, 'exec', pod, '--', 'redis-cli', 'ping'], timeout=20)
            text = (out + err).strip()
            reachable = rc == 0 and ('PONG' in text or 'NOAUTH' in text)
            report.add('redis-health', reachable, text[:100] or 'no response')
        else:
            report.add('redis-health', False, 'no pod with app=redis')

    print('')
    verdict = 'PREFLIGHT FAIL' if report.failed else 'PREFLIGHT PASS'
    print('%s (%d checks)' % (verdict, len(report.items)))
    if args.json_out:
        with open(args.json_out, 'w', encoding='utf-8') as handle:
            json.dump({'verdict': verdict, 'checks': report.items}, handle, ensure_ascii=False, indent=1)
    return 10 if report.failed else 0


if __name__ == '__main__':
    sys.exit(main())