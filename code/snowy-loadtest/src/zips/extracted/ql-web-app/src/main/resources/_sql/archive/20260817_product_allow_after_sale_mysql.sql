-- ============================================================
-- 商品允许售后 + 订单售后快照
-- 日期：2026-08-17
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260817_product_allow_after_sale_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_after_sale'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_after_sale` varchar(1) NOT NULL DEFAULT ''Y'' COMMENT ''允许售后Y/N'' AFTER `allow_cloud_stock`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `shop_product`
SET `allow_after_sale` = 'N'
WHERE UPPER(IFNULL(`allow_cloud_stock`, 'N')) = 'Y'
  AND UPPER(IFNULL(`allow_after_sale`, 'Y')) = 'Y';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'allow_after_sale'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `allow_after_sale` varchar(1) NULL DEFAULT ''Y'' COMMENT ''本单是否允许C端售后快照Y/N'' AFTER `proxy_pay_lottery`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
