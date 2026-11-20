#!/usr/bin/env python3
"""一次性资源右尺寸 + 扩容脚本（可审计、可回滚）。

策略：
- 只改 containers[0] 的 resources（不动 init 容器，避免 prepare-business-dirs 被放大导致 Pending）
- 保留镜像自带的 JAVA_TOOL_OPTIONS（含 MaxRAMPercentage=60），不硬编码 -Xmx；
  这样堆随 limit 自动缩放（4Gi→2.4Gi、3Gi→1.8Gi、2.5Gi→1.5Gi、1.5Gi→0.9Gi）
- 副本与 resources 合并成一次 patch，避免两次滚动

用法:
  python apply_rightsizing.py            # 只打印计划（dry-run）
  python apply_rightsizing.py --apply    # 执行
"""
import argparse
import json
import subprocess
import sys

NS = 'snowy-cloud'
KC = r'D:\mydoc\workskill\code\snowy-loadtest\conf\kubeconfig-snowy.yaml'

HEAVY = ('1', '2Gi', '2', '4Gi')       # cpu_req, mem_req, cpu_lim, mem_lim
REGULAR = ('500m', '1536Mi', '1', '3Gi')
GATEWAY = ('500m', '1Gi', '1', '2560Mi')
NONCORE = ('200m', '512Mi', '500m', '1536Mi')
STATIC = ('50m', '64Mi', '200m', '256Mi')

PLAN = {
    'ql-member-app': (6, HEAVY),
    'ql-order-app': (6, HEAVY),
    'ql-biz-app': (3, HEAVY),
    'ql-web-app': (6, REGULAR),
    'ql-signin-app': (3, REGULAR),
    'ql-pay-app': (4, REGULAR),
    'ql-investment-app': (3, REGULAR),
    'ql-gateway-app': (4, GATEWAY),
    'ql-actuator-app': (2, NONCORE),
    'ql-advertise-app': (2, NONCORE),
    'ql-cs-app': (2, NONCORE),
    'ql-flw-app': (2, NONCORE),
    'ql-legacy-sync-app': (2, NONCORE),
    'ql-sentinel-app': (2, NONCORE),
    'ql-ten-app': (2, NONCORE),
    'ql-urp-app': (2, NONCORE),
    'ql-xxl-job-app': (4, NONCORE),
    'ql-admin-web': (2, STATIC),
    'ql-uniapp-front': (2, STATIC),
    'supplier-admin-web': (2, STATIC),
}


def kubectl(args, timeout=180):
    cmd = ['kubectl', '--kubeconfig', KC] + args
    proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    return proc.returncode, proc.stdout.strip(), proc.stderr.strip()


def container_name(deploy):
    rc, out, err = kubectl(['-n', NS, 'get', 'deploy', deploy, '-o',
                            'jsonpath={.spec.template.spec.containers[0].name}'], timeout=30)
    if rc != 0:
        raise RuntimeError('get deploy %s failed: %s' % (deploy, err[:200]))
    return out


def remove_env(deploy, name):
    rc, out, _ = kubectl(['-n', NS, 'get', 'deploy', deploy, '-o',
                          'jsonpath={range .spec.template.spec.containers[0].env[*]}{.name}{"\\n"}{end}'], timeout=30)
    names = [x for x in out.splitlines() if x]
    if name not in names:
        return
    idx = names.index(name)
    patch = json.dumps([{'op': 'remove', 'path': '/spec/template/spec/containers/0/env/%d' % idx}])
    rc, _, err = kubectl(['-n', NS, 'patch', 'deploy', deploy, '--type=json', '-p', patch], timeout=60)
    print('   remove env %s from %s: %s' % (name, deploy, 'ok' if rc == 0 else err[:150]))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()

    print('%-24s %-6s %-22s %-22s' % ('deployment', 'repl', 'requests(cpu/mem)', 'limits(cpu/mem)'))
    for deploy, (replicas, res) in PLAN.items():
        cpu_req, mem_req, cpu_lim, mem_lim = res
        print('%-24s %-6d %-22s %-22s' % (deploy, replicas, cpu_req + '/' + mem_req, cpu_lim + '/' + mem_lim))
    if not args.apply:
        print('\n(dry-run; add --apply to execute)')
        return 0

    # 恢复 signin 的镜像默认 JAVA_TOOL_OPTIONS（此前灰度时被部署级 env 覆盖）
    remove_env('ql-signin-app', 'JAVA_TOOL_OPTIONS')

    for deploy, (replicas, res) in PLAN.items():
        cname = container_name(deploy)
        cpu_req, mem_req, cpu_lim, mem_lim = res
        body = {
            'spec': {
                'replicas': replicas,
                'template': {'spec': {'containers': [{
                    'name': cname,
                    'resources': {
                        'requests': {'cpu': cpu_req, 'memory': mem_req},
                        'limits': {'cpu': cpu_lim, 'memory': mem_lim},
                    },
                }]}},
            }
        }
        rc, out, err = kubectl(['-n', NS, 'patch', 'deploy', deploy, '--type=strategic',
                                '-p', json.dumps(body)], timeout=60)
        print('[patch] %-24s replicas=%d %s' % (deploy, replicas, 'ok' if rc == 0 else ('FAIL: ' + err[:200])))
        if rc == 0:
            rc2, out2, err2 = kubectl(['-n', NS, 'rollout', 'status', 'deploy/' + deploy, '--timeout=240s'], timeout=260)
            print('[rollout] %-22s %s' % (deploy, 'ready' if rc2 == 0 else ('FAIL: ' + err2[:200])))
    return 0


if __name__ == '__main__':
    sys.exit(main())