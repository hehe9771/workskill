-- 资金溯源订单维度：member_balance_log 按订单号/订单ID查询补索引
-- 根因：shop_order.order_no 已有 uk_shop_order_no；member_balance_log（约200万+行）
--       WHERE order_id=? OR order_no=? 无索引导致全表扫描超时。
-- mysql ... ql-cloud-ent < 20260813_member_balance_log_order_idx_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_balance_log'
      AND INDEX_NAME = 'idx_mbl_order_id'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_order_id` (`order_id`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_balance_log'
      AND INDEX_NAME = 'idx_mbl_order_no'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_order_no` (`order_no`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
