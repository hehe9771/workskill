-- 财务资金池下钻：余额聚合与收支汇总热查询索引（可重复执行）
-- 执行前建议使用 EXPLAIN ANALYZE 对比实际扫描行数。

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'member_user_ext'
              AND INDEX_NAME = 'idx_member_ext_fund_drill');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `member_user_ext` ADD INDEX `idx_member_ext_fund_drill` (`tenant_id`, `delete_flag`, `balance`, `identity_tag`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'member_balance_log'
              AND INDEX_NAME = 'idx_balance_log_time_scene');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `member_balance_log` ADD INDEX `idx_balance_log_time_scene` (`tenant_id`, `delete_flag`, `create_time`, `scene`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
