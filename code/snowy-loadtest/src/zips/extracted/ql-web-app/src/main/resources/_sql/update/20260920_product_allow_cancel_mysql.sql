-- 商品允许取消（下单并进售后快照）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_cancel'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_cancel` varchar(1) NOT NULL DEFAULT ''Y'' COMMENT ''允许取消Y/N'' AFTER `allow_after_sale`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
