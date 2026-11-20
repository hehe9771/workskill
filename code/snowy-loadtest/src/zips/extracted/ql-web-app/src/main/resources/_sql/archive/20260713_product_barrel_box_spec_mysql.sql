-- 商品规格：每件含桶数/箱数；分佣按桶/按箱 = 单价 × 数量 × 规格系数
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 幂等加列
SET @db := DATABASE();
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product' AND COLUMN_NAME='barrels_per_item'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `barrels_per_item` int NOT NULL DEFAULT 1 COMMENT ''每件含桶数'' AFTER `product_type`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product' AND COLUMN_NAME='boxes_per_item'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `boxes_per_item` int NOT NULL DEFAULT 1 COMMENT ''每件含箱数'' AFTER `barrels_per_item`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 角色字典：允许按箱
UPDATE `biz_allocation_beneficiary`
SET `allowed_alloc_types` = CASE
  WHEN `allowed_alloc_types` IS NULL OR `allowed_alloc_types` = '' THEN 'fixed,percent,percent_of_A,per_unit,per_box,disabled'
  WHEN FIND_IN_SET('per_box', REPLACE(`allowed_alloc_types`, ' ', '')) > 0 THEN `allowed_alloc_types`
  ELSE CONCAT(`allowed_alloc_types`, ',per_box')
END
WHERE (`delete_flag` IS NULL OR `delete_flag` <> 'DELETED');
