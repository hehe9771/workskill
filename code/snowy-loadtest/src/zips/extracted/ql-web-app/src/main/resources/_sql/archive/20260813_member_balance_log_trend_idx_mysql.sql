-- 驾驶舱近十二个月资金趋势：覆盖索引，避免按月 SUM 正数流水时回表
-- 根因：member_balance_log 约 226 万行（2026-06 占 229 万），
--       idx_mbl_tenant_del_ctime_id 不含 amount，逐月 SUM(CASE amount>0) 回表约 22s，JDBC 断连 500。
-- mysql ... ql-cloud-ent < 20260813_member_balance_log_trend_idx_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_balance_log'
      AND INDEX_NAME = 'idx_mbl_tenant_del_ctime_amt'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_tenant_del_ctime_amt` (`tenant_id`, `delete_flag`, `create_time`, `amount`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
