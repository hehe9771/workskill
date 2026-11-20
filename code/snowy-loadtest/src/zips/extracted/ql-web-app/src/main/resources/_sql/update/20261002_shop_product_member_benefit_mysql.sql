-- 商品是否参与会员等级折扣。默认否，避免未勾选的商品被预览价打折。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'member_benefit_enabled'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `member_benefit_enabled` char(1) NOT NULL DEFAULT ''N'' COMMENT ''是否会员权益商品 Y/N'' AFTER `min_benefit_level`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
