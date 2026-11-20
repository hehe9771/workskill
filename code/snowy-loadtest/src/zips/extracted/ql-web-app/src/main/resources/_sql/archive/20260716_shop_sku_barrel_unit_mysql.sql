-- SKU 标准桶换算单位
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db := DATABASE();

SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product_sku' AND COLUMN_NAME='sale_unit'),
    'SELECT 1',
    'ALTER TABLE `shop_product_sku` ADD COLUMN `sale_unit` varchar(16) DEFAULT ''件'' COMMENT ''销售单位：瓶/盒/桶/件'' AFTER `spec_desc`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product_sku' AND COLUMN_NAME='base_barrel_qty'),
    'SELECT 1',
    'ALTER TABLE `shop_product_sku` ADD COLUMN `base_barrel_qty` decimal(12,6) NOT NULL DEFAULT 1.000000 COMMENT ''1销售单位折合标准桶数'' AFTER `sale_unit`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product_sku' AND COLUMN_NAME='pack_desc'),
    'SELECT 1',
    'ALTER TABLE `shop_product_sku` ADD COLUMN `pack_desc` varchar(64) DEFAULT NULL COMMENT ''包装说明，如24瓶/件'' AFTER `base_barrel_qty`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 用商品 barrels_per_item 回填
UPDATE `shop_product_sku` s
LEFT JOIN `shop_product` p ON p.id = s.product_id AND (p.delete_flag IS NULL OR p.delete_flag <> 'DELETED')
SET
  s.sale_unit = IFNULL(NULLIF(s.sale_unit, ''), '件'),
  s.base_barrel_qty = CASE
    WHEN s.base_barrel_qty IS NULL OR s.base_barrel_qty <= 0 THEN GREATEST(IFNULL(p.barrels_per_item, 1), 1)
    ELSE s.base_barrel_qty
  END
WHERE (s.delete_flag IS NULL OR s.delete_flag <> 'DELETED');
