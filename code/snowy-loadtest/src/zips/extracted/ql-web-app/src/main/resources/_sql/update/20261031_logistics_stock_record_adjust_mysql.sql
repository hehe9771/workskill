-- 库存流水补齐人工增减信息：变更前后数量、本地仓/云仓、原因。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'logistics_stock_record';

SET @add_before_quantity = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_stock_record` ADD COLUMN `before_quantity` int DEFAULT NULL COMMENT ''变更前库存'' AFTER `quantity`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'before_quantity'
);
PREPARE stmt FROM @add_before_quantity; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_after_quantity = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_stock_record` ADD COLUMN `after_quantity` int DEFAULT NULL COMMENT ''变更后库存'' AFTER `before_quantity`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'after_quantity'
);
PREPARE stmt FROM @add_after_quantity; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_stock_scope = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_stock_record` ADD COLUMN `stock_scope` varchar(20) DEFAULT NULL COMMENT ''库存位置 LOCAL本地仓 CLOUD云仓'' AFTER `after_quantity`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stock_scope'
);
PREPARE stmt FROM @add_stock_scope; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_change_reason = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_stock_record` ADD COLUMN `change_reason` varchar(500) DEFAULT NULL COMMENT ''人工增减原因'' AFTER `stock_scope`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'change_reason'
);
PREPARE stmt FROM @add_change_reason; EXECUTE stmt; DEALLOCATE PREPARE stmt;
