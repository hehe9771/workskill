#!/bin/bash
echo '=== configs.py 校验相关代码 ==='
docker run --rm --entrypoint sh goharbor/prepare:v2.4.1 -c "grep -n 'hostname\|yaml.load\|def parse_yaml_config\|KeyError\|raise' /usr/src/app/utils/configs.py | head -40"
echo
echo '=== prepare.py 入口 ==='
docker run --rm --entrypoint sh goharbor/prepare:v2.4.1 -c "sed -n '1,60p' /usr/src/app/commands/prepare.py"
echo
echo '=== 实际解析结果 ==='
docker run --rm -v /tmp/hbtest/input:/input --entrypoint python goharbor/prepare:v2.4.1 -c "import yaml;d=yaml.safe_load(open('/input/harbor.yml'));print('hostname=',repr(d.get('hostname')));print('keys=',sorted(d.keys()))"