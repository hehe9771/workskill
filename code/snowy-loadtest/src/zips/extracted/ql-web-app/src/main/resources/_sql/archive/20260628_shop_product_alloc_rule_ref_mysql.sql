-- 商品关联招商中心分配规则（首单体验 / 复购 / 普通订单）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db = DATABASE();

SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'first_experience_enabled';
SET @sql = IF(@c = 0,
  "ALTER TABLE `shop_product` ADD COLUMN `first_experience_enabled` varchar(8) DEFAULT 'N' COMMENT '是否参与首单体验 Y/N' AFTER `grant_role_level_id`",
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'first_alloc_rule_id';
SET @sql = IF(@c = 0,
  "ALTER TABLE `shop_product` ADD COLUMN `first_alloc_rule_id` varchar(20) DEFAULT NULL COMMENT '首单体验分配规则ID(biz_allocation_rule)' AFTER `first_experience_enabled`",
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'repurchase_alloc_rule_id';
SET @sql = IF(@c = 0,
  "ALTER TABLE `shop_product` ADD COLUMN `repurchase_alloc_rule_id` varchar(20) DEFAULT NULL COMMENT '复购分配规则ID(biz_allocation_rule)' AFTER `first_alloc_rule_id`",
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'default_alloc_rule_id';
SET @sql = IF(@c = 0,
  "ALTER TABLE `shop_product` ADD COLUMN `default_alloc_rule_id` varchar(20) DEFAULT NULL COMMENT '普通订单分配规则ID(不参与首单体验时)' AFTER `repurchase_alloc_rule_id`",
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
