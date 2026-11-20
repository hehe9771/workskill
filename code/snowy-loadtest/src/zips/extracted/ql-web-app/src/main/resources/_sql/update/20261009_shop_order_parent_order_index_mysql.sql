-- 拓客领取子单按父订单查询
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_parent'
    ),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_parent` (`parent_order_id`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
