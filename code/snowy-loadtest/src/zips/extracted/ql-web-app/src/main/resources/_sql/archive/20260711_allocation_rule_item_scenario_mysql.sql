-- 分配规则明细支持按场景（订单分配/招商分配）分别配置
SET NAMES utf8mb4;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_allocation_rule_item' AND COLUMN_NAME = 'item_scenario');
SET @sql = IF(@col = 0,
    'ALTER TABLE `biz_allocation_rule_item` ADD COLUMN `item_scenario` varchar(16) DEFAULT NULL COMMENT ''明细场景 mall/biz'' AFTER `rule_id`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
