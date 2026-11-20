-- 分配按极差：参照角色
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_allocation_rule_item' AND COLUMN_NAME = 'refer_target_key'),
    'SELECT 1',
    'ALTER TABLE `biz_allocation_rule_item` ADD COLUMN `refer_target_key` varchar(64) NULL COMMENT ''按极差参照角色'' AFTER `alloc_value`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_biz_allocation_item' AND COLUMN_NAME = 'refer_target_key'),
    'SELECT 1',
    'ALTER TABLE `biz_biz_allocation_item` ADD COLUMN `refer_target_key` varchar(64) NULL COMMENT ''按极差参照招商对象'' AFTER `alloc_value`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product_alloc_rule' AND COLUMN_NAME = 'refer_role_code'),
    'SELECT 1',
    'ALTER TABLE `shop_product_alloc_rule` ADD COLUMN `refer_role_code` varchar(64) NULL COMMENT ''按极差参照商城角色'' AFTER `refer_rate`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `biz_allocation_beneficiary`
SET `allowed_alloc_types` = CONCAT(IFNULL(`allowed_alloc_types`, ''),
    CASE WHEN IFNULL(`allowed_alloc_types`, '') = '' THEN 'percent_diff' ELSE ',percent_diff' END)
WHERE `beneficiary_code` IN ('agentDistrict', 'agentCity', 'agentProvince')
  AND FIND_IN_SET('percent_diff', REPLACE(IFNULL(`allowed_alloc_types`, ''), ' ', '')) = 0
  AND (`delete_flag` IS NULL OR `delete_flag` = 'NOT_DELETE');
