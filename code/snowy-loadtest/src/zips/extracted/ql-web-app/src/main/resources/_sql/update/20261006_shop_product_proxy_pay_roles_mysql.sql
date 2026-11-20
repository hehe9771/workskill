-- 商品允许代付时，可限制代付人身份。空表示不限制；USER=普通用户，其余为分配角色编码。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'proxy_pay_roles'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `proxy_pay_roles` varchar(512) NULL COMMENT ''允许代付的角色编码，逗号分隔；空不限制。USER=普通用户'' AFTER `proxy_pay_lottery`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
