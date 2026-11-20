-- 积分商品充值金改为金额。余额沿用 exchange_amount，填 0 表示不扣。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'recharge_credit_amount'),
    'SELECT 1',
    'ALTER TABLE `marketing_points_product` ADD COLUMN `recharge_credit_amount` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''兑换所需充值金，0=不扣充值金'' AFTER `exchange_amount`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
