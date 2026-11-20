-- 商品营销：余额最大抵扣比例。空表示不额外限制，0 表示不能用余额抵扣。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'max_balance_deduct_ratio'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `max_balance_deduct_ratio` int NULL COMMENT ''余额最大抵扣比例%(0-100)，空表示不额外限制'' AFTER `health_consume`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
