# 压测代码备份（2026-11-09）

> 来源：`D:\mydoc\workskill\code\snowy-loadtest`
> 备份时间：2026-11-09
> 用途：固化本次 snowy-cloud 压测所用的全部脚本、JMX、监控配置与诊断工具，便于复用与审计。

## 目录结构

```
压测代码备份-20261109\
├── tools\                 生成器、分析、运维工具（Python / Shell）
│   ├── gen_jmx.py             JMX 生成器（权重可参数化：w_login/w_browse/w_signin）
│   ├── jtl_stats.py           JTL 三态统计（success/biz_reject/tech_error + p50/p90/p95/p99；兼容 Python 3.6）
│   ├── preflight_guard.py     压测准入闸（节点/Pod/Nacos/Redis；失败 exit 10）
│   ├── apply_rightsizing.py   资源右尺寸 + 扩副本（dry-run / --apply；仅 patch containers[0]）
│   ├── patch_mgmt_probes.py   管理端口 19001 + 探针迁移
│   ├── jvm_capture.sh         jattach 线程栈/堆/JFR（不改镜像）
│   ├── remote.py              SSH 执行/上传（密码走 REMOTE_PASS 环境变量）
│   ├── warmup_login.py        登录预热（固定 IP，规避换 IP 锁）
│   ├── collect_db_pool.py / collect_k8s_metrics.py / collect_pod_db_sockets.py
│   ├── db_verify.py           RDS 结构与数据量核对
│   └── rancher_kubeconfig.py  从 Rancher 生成 kubeconfig（用完需删除）
├── setup\                 压测机部署与运行脚本
│   ├── start-servers.sh       启动/停止 3 个 JMeter server（1099/1098/1097，堆 10g）
│   ├── run-test.sh            分布式运行封装（ENGINES/REMOTE_HOSTS/-J→-G/线程均分）
│   ├── 01-baseline.sh / 02-install-jmeter.sh / make-html-report.sh
│   └── local-echo.conf
├── jmx\                   测试计划
│   ├── snowy_5000.jmx         现行版（无 CTT 限速，等同上轮 snowy_nopaced.jmx）
│   ├── snowy_5000_paced.jmx   带 ConstantThroughputTimer 的试验版（已知会导致线程提前退出，勿用于正式压测）
│   ├── smoke.jmx / selfcheck.jmx
├── monitor\               InfluxDB + Grafana
│   ├── docker-compose.yml
│   └── provisioning\（datasources/influxdb.yml、dashboards/jmeter-overview.json 等）
└── diagnostics\           压测期诊断脚本
    ├── db_canary.py           外部 DB 探针（区分 RDS 整体饱和 vs 单 SQL）
    ├── sql_frequency.py       processlist 按 SQL 聚合并发占用
    ├── capture_slow_sql.py    抓 TIME≥阈值 的完整 SQL
    └── db_sample.py / db_sample2.py   processlist 状态分布与 SQL 聚合采样
```

## 未包含的内容（有意排除）

| 项 | 原因 |
|---|---|
| `conf\kubeconfig-snowy.yaml` | 含集群访问凭据，不随代码备份 |
| `data\accounts.csv` / `accounts_meta.csv` | 含 5,000 个真实手机号/用户 ID（PII），不随代码备份 |
| `tmp\` | 压测日志、JTL 副本、数据库备份 JSON/ID 清单、线程栈等运行产物（体积大且含数据） |
| `src\jenkins-ws` / `zips` | 外部 CI 抓取物，与压测代码无关 |

如需完整复现，账号数据需按 `account,password,user_id` 重新生成；数据库备份见 `D:\mydoc\workskill\code\snowy-loadtest\tmp\backup\`（另行保管）。

## 运行前提

- JMeter 5.6.3 + JDK 11（压测机 47.93.113.97，3 个 server 常驻）；
- Python 3.6+（`jtl_stats.py` 兼容 3.6；`gen_jmx.py` 支持 3.7+）；
- `remote.py` 依赖 paramiko，密码通过 `REMOTE_PASS` 环境变量传入，禁止硬编码；
- 目标入口用 `-Jhost=wx.juqinglan.com`，压测机 `/etc/hosts` 固定到 47.99.229.241，不要用公网 DNS。

## 常用命令

```bash
# 生成 JMX（默认权重 10/35/35；提现为余量）
python tools/gen_jmx.py jmx/snowy_5000.jmx

# 3000 VU × 5 分钟，B1 模型（10/50/35/5），2 引擎
ENGINES=2 REMOTE_HOSTS=127.0.0.1:1099,127.0.0.1:1098 \
  bash setup/run-test.sh jmx/snowy_5000.jmx /tmp/run1 3000 \
  -Jduration=300 -Jhost=wx.juqinglan.com -Jdata_dir=/opt/jmeter/data-5000 \
  -Jw_login=10 -Jw_browse=50 -Jw_signin=35

# 三态 + 分位数统计
python tools/jtl_stats.py /tmp/run1/result.jtl --json /tmp/run1/stats.json

# 压测准入
python tools/preflight_guard.py --kubeconfig <kubeconfig> --node-mem-max 65
```

## 已知问题（复用前必读）

1. **`-Jw_withdraw` 不存在**：提现占比 = `100 - w_login - w_browse - w_signin`，改提现请改前三个权重。
2. **`ConstantThroughputTimer` 会导致 JMeter 线程提前退出**（三次实测，withdraw 样本为 0）；`snowy_5000_paced.jmx` 仅留作证据，不要用于正式压测。
3. **`dailyTotalCap=0` 在当前部署版本会被判"额度已用完"**，不要用它当"关闭开关"。
4. 业务拒绝（`#biz`）必须与成功分开统计，否则均值/分位数会被"快速拒绝"美化。