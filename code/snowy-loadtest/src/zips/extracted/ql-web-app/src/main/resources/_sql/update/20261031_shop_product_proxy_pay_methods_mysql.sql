-- 商品代付支付方式。空表示微信、支付宝、余额、充值金可代付，不能用券。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'proxy_pay_methods'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `proxy_pay_methods` varchar(255) NULL COMMENT ''代付允许的支付方式，逗号分隔。空表示微信、支付宝、余额、充值金，不能用券'' AFTER `proxy_pay_roles`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
