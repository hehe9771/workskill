-- SQL 迁移执行台账
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260903_sql_migration_ledger_mysql.sql
--
-- 背景：_sql/update 下已有 360+ 脚本，哪些在生产执行过全靠人记，2026-09-03 的审计因此查出
-- 4 处漏执行（其中 delivery_label_setting 缺列导致面单功能报 ERROR 1054）。
-- 本表由 scripts/remote-apply-sql-envprod.sh 自动读写，记录每个脚本的执行结果与内容校验和。
--
-- status 取值：
--   SUCCESS  —— 经执行器成功执行
--   FAILED   —— 经执行器执行失败，error_text 存报错原文
--   BASELINE —— 建台账之前就已存在的脚本，视为已应用（不代表逐条验证过）

USE `ql-cloud-ent`;

CREATE TABLE IF NOT EXISTS `ql_sql_migration` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `script_name` varchar(255) NOT NULL COMMENT '脚本文件名',
    `checksum` char(64) NOT NULL COMMENT '脚本内容 SHA-256，用于识别执行后又被改动的脚本',
    `status` varchar(20) NOT NULL COMMENT 'SUCCESS / FAILED / BASELINE',
    `applied_at` datetime NOT NULL COMMENT '执行时间',
    `duration_ms` int NULL DEFAULT NULL COMMENT '耗时毫秒',
    `error_text` text NULL COMMENT '失败信息',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sql_migration_script` (`script_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='SQL 迁移执行台账';
