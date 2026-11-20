-- 已结算分润按更新时间汇总。原先没有 update_time 索引，按结算状态加时间范围会扫大量行并读超时。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND INDEX_NAME = 'idx_alloc_status_update'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD KEY `idx_alloc_status_update` (`settle_status`, `update_time`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
