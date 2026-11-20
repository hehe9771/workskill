-- 商品首单弹窗说明（留空时 C 端仍按体验次数和补贴比例自动生成）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'popup_desc'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `popup_desc` varchar(500) DEFAULT NULL COMMENT ''首单弹窗说明'' AFTER `popup_bg_image`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
