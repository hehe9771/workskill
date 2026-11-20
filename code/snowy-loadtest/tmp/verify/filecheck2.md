# 文件与配置核验报告（filecheck2）

- 核验对象：`D:\mydoc\workskill\doc\压测调整记录-snowy-cloud-3000并发-2026-11-09.md`（仅"部署/脚本/备份"相关陈述）
- 仓库：`D:\mydoc\workskill\code\snowy-loadtest`
- 核验方式：只读，未修改任何文件
- 核验时间：2026-11-09

---

## 一、逐条核对

### 1. `tools\gen_jmx.py` — 结论：基本符合，1 处口径偏差

| 检查点 | 结论 | 证据 |
|---|---|---|
| 动作权重 10/35/35/20 | **符合**（稳态分支） | `D:\mydoc\workskill\code\snowy-loadtest\tools\gen_jmx.py:177-185`：`r<10 login`、`r<45 browse`（10~45=35）、`r<80 signin`（35）、`else withdraw`（20） |
| 浏览拆分 20/50/30 | **符合** | `gen_jmx.py:187`：`b<20 home : (b<70 list : detail)` → 20/50/30 |
| 思考时间 3000ms + Uniform(0~5000) | **符合** | `gen_jmx.py:126-129`：`UniformRandomTimer`，`ConstantTimer.delay="3000"`、`RandomTimer.range="5000"` |
| rampup 默认 60 | **符合** | `gen_jmx.py:120`：`${__P(rampup,60)}` |
| duration 默认 600 | **符合**（脚本默认值） | `gen_jmx.py:122`（主线程组）、`:407`（监控线程组）均为 `${__P(duration,600)}` |
| 提现金额默认 30.00 | **符合** | `gen_jmx.py:79`：`${__P(withdraw_money,30.00)}` |
| trial 取 `$.data.requestNo`，非空才 apply | **符合**（双保险） | `gen_jmx.py:322-329` JSR223 解析 `json?.data?.requestNo`，空置 `EMPTY`；`:296` IfController 条件 `!= "EMPTY" && != ""`；`:452` 另有 JSONPath extractor 同路径 |
| XFF / X-Real-IP 默认 47.93.113.97 | **符合** | `gen_jmx.py:108-109` |

**偏差 P5（低）**：文档 §1 表格写"duration=300s"，脚本默认 **600s**，300s 只能由 `-Jduration=300` 覆盖得到；表格未区分"实际运行参数 vs 脚本默认值"。

**补充观察（非错误）**：无 token 的首轮分支为 35/35/30（无 login 份额，`gen_jmx.py:170-176`）；有 token 后才是 10/35/35/20。文档未说明该分支，但稳态口径正确。

---

### 2. `tools\patch_mgmt_probes.py` — 结论：1 项不符

| 检查点 | 结论 | 证据 |
|---|---|---|
| MANAGEMENT_SERVER_PORT=19001 | **符合** | `tools\patch_mgmt_probes.py:21`（`MGMT_PORT`，可被同名环境变量覆盖） |
| MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE=health,info | **符合** | 同文件 `:45` |
| MANAGEMENT_SERVER_TOMCAT_THREADS_MAX=32 | **符合** | 同文件 `:47` |
| SERVER_TOMCAT_ACCEPT_COUNT=1000 | **符合** | 同文件 `:49` |
| 探针 timeoutSeconds=10 / failureThreshold=6 | **符合** | 同文件 `:62-63`，liveness/readiness/startup 三个探针统一 replace |
| **SERVER_TOMCAT_THREADS_MAX 默认值** | **不符** | 脚本 `:48` 为 **400**，文档 §4.1 第 97 行为 **200** |

**关键补充**：`add_env()` 只在环境变量**不存在**时才追加（`patch_mgmt_probes.py:39-42`），不覆盖既有值。因此"实际集群值是 200 还是 400"**无法从文件核实**——仓库内没有任何 Deployment dump 含该变量（`tmp\backup\ql-web-app-deploy-before-20261108.yaml` 无匹配）。

---

### 3. ConfigMap 备份 — 结论：符合

`D:\mydoc\workskill\code\snowy-loadtest\tmp\backup\snowy-cloud-runtime-cm-before-compress-20261109.yaml:3`

- `grep -c useCompression` = **0** → 确认备份为改动前状态（符合"备份=改动前"）。
- QL_DB_URL 关键参数：`useUnicode=true`、`characterEncoding=utf-8`、`useSSL=false`、`allowPublicKeyRetrieval=true`、`serverTimezone=Asia/Shanghai`、`nullCatalogMeansCurrent=true`、`useInformationSchema=true`、`rewriteBatchedStatements=true`、`socketTimeout=30000`；库地址 `rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com:3306/ql-cloud-ent`。
- 交叉验证：`tmp\cm-patch.json` 为同一 URL 末尾追加 `&useCompression=true`，与文档"末尾追加"表述一致。

---

### 4. 备份文件存在性 — 结论：全部存在

| 文件 | 状态 | 大小 |
|---|---|---|
| `client_user_password_before_20261108.json` | 存在 | 1,618,166 B |
| `member_user_ext_balance_before_20261108.json` | 存在 | 651,050 B |
| `client_user_ext_payee_before_20261109.json` | 存在 | 1,438,886 B（文档写 1.4MB，吻合） |
| `FINANCE_WITHDRAW_PLATFORM_before_dailycap0_20261109.json` | 存在 | 1,033 B |
| `finance_user_cash_archived_ids_20261109.txt` | 存在 | 285,535 B |
| `nacos-ql-member-app-prod.yaml-before-20261109.yaml` | 存在 | 11,978 B |
| `nacos-ql-order-app-prod.yaml-before-20261109-order.json` | 存在 | 11,985 B |

附录 A 其余列出的文件也全部存在：`nacos-ql-biz-app-prod.yaml-before-20261109-rollback.yaml`、`nacos-ql-member-app-prod.yaml-before-20261109-step2.yaml`、`nacos-ql-signin-app-prod.yaml-before-20261109.yaml`、`nacos-ql-web-app-prod.yaml-before-20261109.yaml`、`ql-web-app-deploy-before-20261108.yaml`、`shop_config_setting_before_20261108.json` / `shop_config_setting.json`。

---

### 5. Nacos druid 原值 — 结论：原值 50/10 符合；改后值无文件证据

| 文件 | druid 原值 | 证据 |
|---|---|---|
| `nacos-ql-member-app-prod.yaml-before-20261109.yaml` | max-active **50** / min-idle **10** | 第 141-142 行 |
| `nacos-ql-member-app-prod.yaml-before-20261109-step2.yaml` | 同为 50 / 10 | 第 141-142 行 |
| `nacos-ql-order-app-prod.yaml-before-20261109-order.json` | max-active **50** / min-idle **10** | 第 140-141 行 |
| `nacos-ql-biz-app-prod.yaml-before-20261109-rollback.yaml` | max-active **400** / min-idle **20** | 第 147-148 行 |

- 全仓库 `grep` 无 `max-active: 80` / `min-idle: 40` 匹配 → **改后值 80/20 与 80/40 无文件证据**（改后是运行态，未落盘为备份）。
- 附带：文档 §5 只写 biz "400（默认）"，未提其 min-idle 为 20。

---

### 6. 附录 B 诊断脚本 — 结论：全部存在

| 脚本 | 状态 | 大小 |
|---|---|---|
| `tmp\db_canary.py` | 存在 | 1,410 B |
| `tmp\capture_slow_sql.py` | 存在 | 1,103 B |
| `tmp\sql_frequency.py` | 存在 | 1,587 B |
| `tmp\db_sample.py` | 存在 | 1,225 B |
| `tmp\db_sample2.py` | 存在 | 1,534 B |
| `tools\jvm_capture.sh` | 存在 | 3,236 B（确认支持 `thread` 子命令，第 53-57 行） |

---

## 二、问题清单

| # | 严重度 | 问题 | 位置 | 修正建议 |
|---|---|---|---|---|
| P1 | **高** | `SERVER_TOMCAT_THREADS_MAX` 文档写 200，脚本写 400，二者矛盾且无第三份证据可裁 | 文档 §4.1 第 97 行 vs `tools\patch_mgmt_probes.py:48` | 二选一：改文档为 400，或改脚本为 200；并补"实际值以 `kubectl get deploy -o jsonpath` 为准" |
| P2 | 中 | `SERVER_TOMCAT_THREADS_MAX` 实际生效值无法从文件核实（脚本 `add_env` 不覆盖既有值） | `patch_mgmt_probes.py:39-42` | 文档标注为"脚本默认值"，不要写成"当前值" |
| P3 | 中 | §3.1 称 levelLimitEnabled / timeLimitEnabled "原值 true"，但所指备份文件里两者已都是 `false`（备份时点是"置 dailyTotalCap=0 之前"，不是"本轮所有改动之前"） | `tmp\backup\FINANCE_WITHDRAW_PLATFORM_before_dailycap0_20261109.json` | 明确该备份时点；"原值 true"需另附更早快照，否则降级为"无文件证据" |
| P4 | 中 | Druid 改后值 80/20、80/40 **无文件证据** | 文档 §5 | 标注"改后值无备份文件证据，仅有 Nacos API 操作记录" |
| P5 | 低 | §1 写 duration=300s，脚本默认 600s，未区分"运行参数 vs 脚本默认" | 文档 §1 表格 | 加注 `-Jduration=300` 覆盖 |
| P6 | 低 | §5 biz 行只写 `400（默认）`，未提 `min-idle=20` 未变 | 文档 §5 | 补全为 `400 / 20` |

P1 是唯一会直接导致"按文档复核脚本"对不上的硬矛盾。

---

## 三、遗漏项清单

来自 `D:\mydoc\workskill\doc\` 下其它三份压测文档、确属近期压测相关但本文档未提的调整：

| # | 遗漏项 | 出处 | 为什么该进本文档 |
|---|---|---|---|
| M1 | **21 个 Deployment limits=cpu 4 / memory 8Gi**（requests 100m/100Mi），且 `kubectl set resources` 会把 init 容器 `prepare-business-dirs` 默认成 4C8Gi 导致全部 Pending，已改为 requests 100m/100Mi + limits 500m/512Mi | `压测全流程梳理-2026-11-07.md:307-318` | §10 OOM 的直接输入量：每 Pod 8Gi × 60+ JVM Pod 远超单节点 30GB。缺这条，§10 教训①无数字支撑 |
| M2 | **签到包数据准备**（`member_first_order_sign` 5000 行，日限按"签到包"而非按人，每包每天 1 次） | `压测全流程梳理-2026-11-07.md:412, 431` | §2 数据参数列了密码/余额/收款账户/账号池/冻结账号/归档单，唯独漏了签到包；而 §9 有 17,710 个 signin 样本，说明它必然存在 |
| M3 | **"业务拒绝 ≠ 技术错误"的结果口径**：35% 签到份额中绝大多数是"今日签到次数已用完"，属预期路径 | `压测全流程梳理-2026-11-07.md:36`；`压测设计-snowy-cloud-5000并发-2026-11-06.md` 错误三分类 | §9 只统计"技术错误"，未定义分类口径，外部读者无法判断 0.05% 如何筛出 |
| M4 | **容器级 Prometheus 采集**（`tools/collect_k8s_metrics.py`：CPU/内存/重启次数，Rancher Prometheus） | `压测监控补全-2026-11-07.md:147-174` | §7 监控表缺此项，而它正是发现 §10 OOM 的唯一前置手段；监控补全被写成"已完成"，本文档未承接 |
| M5 | **JVM 采集完整子命令集**：`probe`(VM.version)、`jfr-start/check/dump/stop`、`cleanup` | `压测监控补全-2026-11-07.md:174-215`；`tools\jvm_capture.sh:4-13` | §7 只写 `thread`，丢掉 JFR 与清理流程（残留 jattach/.jfr 属合规风险） |
| M6 | **每 Pod DB 连接数观测**（`total_established`，补 NAT 盲区：processlist 只能看到集群 EIP 聚合的 66 条，无法区分 Pod） | `压测监控补全-2026-11-07.md:121-136` | §5 把 druid 从 50 调到 80，却无手段验证 80 是否吃满/是否打爆 `max_connections` |
| M7 | **监控已知限制**：Prometheus 原生 JVM 指标不可行；processlist 无法区分 Pod | `压测监控补全-2026-11-07.md:228-240, 121` | §7/§8 无此标注，易把聚合数据误读为单服务数据 |
| M8 | **施压机由 3 引擎改为 2 引擎**（脚本默认 `ENGINES=3`，本次用 `ENGINES=2`） | `setup\run-test.sh:3,12`；`压测全流程梳理-2026-11-07.md` P1-3 | §1 只说"2 引擎 3000=2×1500"，未说明为何偏离默认 3 引擎（单机 32c128G 能力是否够、是否有倾斜风险） |
| M9 | **B5 提现成功路径临时开闸并还原**：`FINANCE_TRANSFER_FEE.balanceWithdrawEnabled` 临时改 true、`FINANCE_WITHDRAW_PLATFORM` 临时新增后删除 | `压测全流程梳理-2026-11-07.md:631, 847-848` | §3 只写最终值，未提该 key 曾被整行删除/新增；回滚手册缺 `FINANCE_TRANSFER_FEE` 这一项 |
| M10 | 集群前置修复：Nacos 库指向新 RDS、运行配置库地址、Nacos 用户密码哈希、xxl-job Nacos 配置（走 Nacos API） | `压测全流程梳理-2026-11-07.md:268-307` | 属 11-06/11-07 前置环境修复，非本次 3000 调整；可作为"背景/前置条件"一句带过，避免读者以为环境开箱即用 |

M1/M4 是两份文档之间最实质的断裂：本文档讲了 OOM 事故，却没写导致 OOM 的资源 limits 配置，也没写本该提前发现它的容器监控。

---

## 四、一句话总结

脚本与备份的事实性陈述绝大多数成立（权重、思考时间、trial 门控、XFF、CM 备份、7 份备份文件、附录 B 六个脚本全部核实），唯一硬矛盾是 `SERVER_TOMCAT_THREADS_MAX` 文档 200 vs 脚本 400；证据侧有三处弱点（Druid 改后值、FINANCE 两个开关的"原值 true"、Tomcat 实际生效值均无文件佐证）；最大缺口是与《压测全流程梳理-2026-11-07》《压测监控补全-2026-11-07》之间的断裂——**4C/8Gi 资源 limits、容器 Prometheus 监控、签到包数据准备、业务拒绝口径**四项未承接，其中前两项正是本次 OOM 事故的因与眼。