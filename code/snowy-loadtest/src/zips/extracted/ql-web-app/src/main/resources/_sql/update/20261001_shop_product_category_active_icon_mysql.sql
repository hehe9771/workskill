-- 商品分类增加选中图标；原 icon 作为未选中图标
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product_category' AND COLUMN_NAME = 'active_icon'),
    'SELECT 1',
    'ALTER TABLE `shop_product_category` ADD COLUMN `active_icon` varchar(255) DEFAULT NULL COMMENT ''选中图标'' AFTER `icon`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
