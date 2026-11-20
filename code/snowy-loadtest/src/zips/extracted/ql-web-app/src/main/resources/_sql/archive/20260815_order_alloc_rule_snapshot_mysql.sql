USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'alloc_rule_id'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `alloc_rule_id` varchar(20) NULL COMMENT ''当时生效分配规则ID'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'alloc_rule_name'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `alloc_rule_name` varchar(128) NULL COMMENT ''当时规则名'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'alloc_order_type'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `alloc_order_type` varchar(16) NULL COMMENT ''FIRST/REPURCHASE/ANY'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'alloc_base_amount'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `alloc_base_amount` decimal(12,2) NULL COMMENT ''当时计算基数'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'rule_alloc_type'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `rule_alloc_type` varchar(20) NULL COMMENT ''PERCENT/PERCENT_OF_A/FIXED/PER_UNIT/PER_BOX'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'rule_alloc_value'),
    'SELECT 1',
    'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `rule_alloc_value` decimal(12,4) NULL COMMENT ''当时比例或单价'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
