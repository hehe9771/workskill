-- 商品购买前置 / 互斥
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'require_purchased_product_id'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `require_purchased_product_id` bigint NULL COMMENT ''购买前必须已完成的商品ID'' AFTER `allow_cancel`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'exclude_if_purchased_product_id'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `exclude_if_purchased_product_id` bigint NULL COMMENT ''已完成则不能购买本商品的商品ID'' AFTER `require_purchased_product_id`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
