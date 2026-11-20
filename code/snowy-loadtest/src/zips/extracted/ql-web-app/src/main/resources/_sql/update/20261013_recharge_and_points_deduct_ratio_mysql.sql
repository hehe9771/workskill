-- 商品充值金最大抵扣比例；积分商品现金部分的余额、充值金最大抵扣比例。
-- 0 或空表示不额外限制。已有数据保持空，不改变当前可全额抵扣的行为。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'max_recharge_credit_deduct_ratio'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `max_recharge_credit_deduct_ratio` int NULL COMMENT ''充值金最大抵扣比例%(0-100)，0或空表示不限制'' AFTER `max_balance_deduct_ratio`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'max_balance_deduct_ratio'),
    'SELECT 1',
    'ALTER TABLE `marketing_points_product` ADD COLUMN `max_balance_deduct_ratio` int NULL COMMENT ''余额最大抵扣比例%(0-100)，0或空表示不限制'' AFTER `allow_balance_exchange`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'max_recharge_credit_deduct_ratio'),
    'SELECT 1',
    'ALTER TABLE `marketing_points_product` ADD COLUMN `max_recharge_credit_deduct_ratio` int NULL COMMENT ''充值金最大抵扣比例%(0-100)，0或空表示不限制'' AFTER `max_balance_deduct_ratio`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
