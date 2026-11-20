-- 供应商改价改库存先记待审快照，审核通过后再写到在售价格和库存。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'pending_price_stock'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `pending_price_stock` mediumtext NULL COMMENT ''供应商待审价格库存快照'' AFTER `stock`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
