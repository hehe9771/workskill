-- ============================================================
-- 下单幂等：shop_order.client_request_id，同一用户同一非空键只对应一张单
-- 日期：2026-08-21
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260821_order_client_request_id_mysql.sql
-- MySQL 允许多个 NULL，未传幂等键的历史单不受影响。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order'
      AND COLUMN_NAME = 'client_request_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `client_request_id` varchar(64) NULL COMMENT ''C端下单幂等键'' AFTER `buyer_remark`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order'
      AND INDEX_NAME = 'uk_user_client_request'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `shop_order` ADD UNIQUE INDEX `uk_user_client_request` (`user_id`, `client_request_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
