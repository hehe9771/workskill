-- 20260806_group_purchase_multi_product_mysql.sql
SET @db := DATABASE();

SET @exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'logistics_group_purchase_member' AND COLUMN_NAME = 'product_id');
SET @sql := IF(@exists = 0,
  'ALTER TABLE `logistics_group_purchase_member` ADD COLUMN `product_id` varchar(32) DEFAULT NULL COMMENT ''商品ID'' AFTER `warehouse_name`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'logistics_group_purchase_member' AND COLUMN_NAME = 'product_name');
SET @sql := IF(@exists = 0,
  'ALTER TABLE `logistics_group_purchase_member` ADD COLUMN `product_name` varchar(128) DEFAULT NULL COMMENT ''商品名称'' AFTER `product_id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `logistics_group_purchase_member` m
INNER JOIN `logistics_group_purchase` g ON g.id = m.group_id AND g.delete_flag = 'NOT_DELETE'
SET m.product_id = g.product_id, m.product_name = g.product_name
WHERE m.delete_flag = 'NOT_DELETE'
  AND (m.product_id IS NULL OR m.product_id = '')
  AND g.product_id IS NOT NULL AND g.product_id <> '';
