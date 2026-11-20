-- 商品允许自己支付。默认允许；关掉后提交订单不显示自己支付。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_self_pay'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_self_pay` varchar(1) NOT NULL DEFAULT ''Y'' COMMENT ''允许自己支付Y/N'' AFTER `allow_proxy_pay`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
