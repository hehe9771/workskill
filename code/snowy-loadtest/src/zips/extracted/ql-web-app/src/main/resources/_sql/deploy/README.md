# 新库部署包

文件：`20260907_ql-cloud-ent-new-env.sql`（约 4.7 MB）

从**当前生产库** `ql-cloud-ent` 抽出：

- 全库表结构（业务主键已是 `bigint`）
- 框架种子：菜单、角色、超管、字典、系统配置、支付插件/商户
- datamove 记账表：`migration_id_map` / `migration_batch` / `migration_event`
- 网体闭包增量：`agent_user.root_user_id` 及 `user_team_*` 三张表

**不含**会员、订单、商品等业务数据（生产里有 200 万+ 会员，新库用来重迁）。也不含 `dev_log`、微信绑定 `auth_third_user`。

## 导入

如果中途报错过（例如 `1824 Failed to open the referenced table`），先删掉半成品库再整文件重导，不要接着跑：

```sql
DROP DATABASE IF EXISTS `ql-cloud-ent`;
```

```bash
mysql -h<host> -P<port> -u<root> -p --default-character-set=utf8mb4 < 20260907_ql-cloud-ent-new-env.sql
```

脚本会 `CREATE DATABASE IF NOT EXISTS ql-cloud-ent`（`utf8mb4_0900_ai_ci`），然后建表并写入种子。Camunda 工作流表的 FOREIGN KEY 已去掉，避免按字母序建表时引用尚未创建的表；索引仍在，引擎不依赖这些库级外键。Linux 表名大小写敏感，种子 DML 必须与建表名一致（`sys_resource` 而不是 `SYS_RESOURCE`）。

导入后后台账号与现网一致（`superAdmin` 等）。把应用的 `QL_DB_URL` 指到新库即可承接 `datamove` 正式迁移。

## 注意

文件里有后台账号哈希和支付商户配置，不要发到公开仓库。需要进 git 时先确认权限。
