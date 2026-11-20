# 数据库事实核验（dbcheck2）

- 核验对象：`D:\mydoc\workskill\doc\压测调整记录-snowy-cloud-3000并发-2026-11-09.md` 中的数据库相关事实
- 数据库：`rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com` / 库 `ql-cloud-ent` / 用户 root
- 核验时间：2026-11-09 04:32（北京时间）
- 方式：pymysql 只读查询，**全程无任何写操作**

---

## 1. FINANCE_WITHDRAW_PLATFORM JSON —— 符合

| 字段 | 实测值 | 结论 |
|---|---|---|
| levelLimitEnabled | false | 符合 |
| ipLimitEnabled | false | 符合 |
| payeeSuccessLimitEnabled | false | 符合 |
| timeLimitEnabled | false | 符合 |
| balanceMinAmount | 30 | 符合 |
| balanceUserDailyMax | 50000000 | 符合 |
| dailyTotalCap | 50000000 | 符合 |

该 set_key 在 `shop_config_setting` 中仅一行（无多租户重复行），JSON 可正常解析。

## 2. FINANCE_RISK 行 —— 符合（"原表无此行"无法核实）

- 行存在：**是**
- 顶层 `enabled`：**true**
- 顶层键：enabled / fixedThreshold / highMultiple / rules / thresholdMode / triggerOnApply / triggerOnAuditPass
- `rules` 类型为数组，**长度 = 6**
- 逐条规则：

| ruleCode | enabled | autoAction |
|---|---|---|
| LARGE_WITHDRAW | true | LIMIT_WITHDRAW |
| FREQUENT_TRANSFER | true | ALERT |
| ABNORMAL_AMOUNT | true | LIMIT_WITHDRAW |
| **SAME_IP_MULTI_ACCOUNT** | **false** | FREEZE_ACCOUNT |
| BALANCE_SURGE | true | ALERT |
| NEW_ACCOUNT_LARGE_OPERATION | false | ALERT |

- SAME_IP_MULTI_ACCOUNT 详情：conditionType=IP_ACCOUNT_COUNT、primaryValue=24、secondaryValue=3、riskLevel=high
- 说明：文档"原表没有 FINANCE_RISK 行"属历史状态，当前库无法回溯，判定**无法核实**；新增后的现状完全符合文档描述。

## 3. finance_user_cash 索引 —— 符合

| 索引名 | 实际列 | non_unique | 结论 |
|---|---|---|---|
| idx_cash_status_ctime | (apply_status, create_time) | 1 | 符合 |
| idx_cash_paystatus_finish | (pay_status, pay_finish_time) | 1 | 符合 |
| idx_cash_paystatus_create | (pay_status, create_time) | 1 | 符合 |

既有索引亦在：`idx_cash_ip_time(client_ip, create_time)`、`uk_finance_user_cash_user_request(user_id, client_request_id)`，与文档"既有可用索引（未新增）"一致。

## 4. client_user_ext —— 索引符合；行数口径不符（需注明）

- `idx_client_user_ext_user (USER_ID)`：**存在**（表上仅 PRIMARY(ID) 与该二级索引），符合
- 精确 `SELECT COUNT(*)` = **2,916,282**（约 292 万）
- `information_schema.TABLES.TABLE_ROWS` = **2,784,702**（≈278 万）
- 结论：文档"278 万行"为 information_schema 估算口径；精确值比文档多约 13.2 万行（+4.7%）。该表 CREATE_TIME 最大值 2026-11-07、2026-11-01 以来仅新增 1,922 行，可排除"压测后增长"，属估算 vs 精确口径差异。

## 5. SHOW VARIABLES —— 符合

| 参数 | 实测值 | 文档值 | 结论 |
|---|---|---|---|
| innodb_lock_wait_timeout | 10 | 10 | 符合 |
| lock_wait_timeout | 300 | 300 | 符合 |
| kill_idle_transaction_timeout | 0 | 0 | 符合 |
| wait_timeout | 86400 | 86400 | 符合 |
| max_connections | 8520 | 8520 | 符合 |

附带：`Max_used_connections` 当前 1420（文档写"峰值 1093"）。该计数器自 RDS 启动单调递增，属文档写完后又涨，非错误，但"峰值"表述已过时。

## 6. 账号与余额抽查 —— 账号符合；余额需加"初始"限定

- `data\accounts.csv`：5000 行，格式 `account,password,user_id`，无表头
- 前 3 个账号在 `client_user` 中均存在，`USER_STATUS=ENABLE`、`DELETE_FLAG=NOT_DELETE`，ACCOUNT 与文件一致：

| account | user_id | USER_STATUS |
|---|---|---|
| 13631686289 | 27646415321780373 | ENABLE |
| 15217754972 | 27646509373542627 | ENABLE |
| 17584580667 | 27646141352857610 | ENABLE |

- `member_user_ext.balance`（关联键 = `client_user.ID`）当前实测：

| user_id | balance | balance_frozen |
|---|---|---|
| 27646415321780373 | 49,999,993.58 | 810.00 |
| 27646509373542627 | 49,999,961.27 | 720.00 |
| 27646141352857610 | 49,999,340.85 | 810.00 |

- `data\accounts_meta.csv` 记录初始值为 50000000.00 ⇒ 文档"每个账号 50,000,000"为初始设置，现值因提现扣减/冻结已低于该值。结论：**符合（但需加"初始"限定）**。

## 7. 归档 13,597 行 —— 完全符合

- 文件：`D:\mydoc\workskill\code\snowy-loadtest\tmp\backup\finance_user_cash_archived_ids_20261109.txt`
- 行数：**13,597 行、13,597 个唯一 ID**（`wc -l` 显示 13,596 是因末行无换行符；文件为 CRLF 格式）
- 全量比对：13,597 个 ID 在库中**全部存在且 delete_flag 全为 `DELETED`**，缺失 0、其他 flag 0
- 抽样 3 个：

| ID | apply_status | pay_status | delete_flag | create_time |
|---|---|---|---|---|
| 2119506768500498434 | PENDING | WAIT | DELETED | 2026-11-09 03:06:07 |
| 2119498619693441025 | PENDING | WAIT | DELETED | 2026-11-09 02:33:44 |
| 2119507895791001605 | PENDING | WAIT | DELETED | 2026-11-09 03:10:36 |

- 文档"全部属于 5000 账号池、池外 0 行"亦成立：归档单涉及 2,345 个不同 user_id，**全部在池内**

## 8. 账号池冻结状态 —— 符合

- 池内 5000 个 user_id：**ENABLE 5000、DISABLE 0**，无缺失账号
- 后续压测未新增冻结：全表 DISABLE 共 25,932 个，但其中 `UPDATE_TIME` 最大值为 **2026-11-08 22:40:01**；今日 03:17 之后被置为 DISABLE 的为 **0 个**
- 历史"曾被冻结 1,096 个"无历史快照，**无法核实**；当前状态与"已恢复 ENABLE"一致

---

## 问题清单

| # | 严重度 | 问题 | 建议 |
|---|---|---|---|
| 1 | 中 | `client_user_ext` 写"278 万行"，精确 `COUNT(*)` 为 2,916,282（292 万）；278 万是 information_schema 估算值 | 改为"约 292 万行（`SELECT COUNT(*)` 实测）"，或注明"约 278 万（information_schema 估算）" |
| 2 | 低 | `member_user_ext.balance = 50,000,000` 是初始值，现值已被压测提现扣减（抽样降至 49,999,340~49,999,993） | 表述加"初始"二字，避免误读为当前值 |
| 3 | 低 | §6.2 注"峰值 Max_used_connections 1093"，现为 1420 | 该指标实时增长，建议标注取值时间或不写具体峰值 |
| 4 | 提示 | FINANCE_RISK"原表无此行"不可回溯验证 | 无需改文，属历史事实陈述 |
| 5 | 提示 | 归档后当日又累积 PENDING 单：当前 `delete_flag='NOT_DELETE'` 且当日 PENDING = 6,712 | 若结论依赖"N=0 基线"，需说明该基线会被新压测流量重新推高 |

## 总结

数据库事实核验通过：7 个提现开关值、6 条风控规则（含同 IP 规则关闭）、7 个索引定义、5 个 RDS 参数、3 个抽样账号、13,597 行归档、5,000 账号全部 ENABLE 均与线上库实测一致；仅 3 处表述精度需修正（client_user_ext 行数口径、余额应标"初始值"、Max_used_connections 峰值已过时）。