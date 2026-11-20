-- 积分商品：是否允许用余额支付兑换金额。已有商品默认允许。
-- 订单快照：下单当时的开关，空表示允许（历史未支付积分单保持可余额支付）。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'allow_balance_exchange'),
    'SELECT 1',
    'ALTER TABLE `marketing_points_product` ADD COLUMN `allow_balance_exchange` char(1) NOT NULL DEFAULT ''Y'' COMMENT ''是否允许余额兑换 Y/N'' AFTER `exchange_amount`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'allow_balance_exchange'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `allow_balance_exchange` char(1) NULL COMMENT ''积分兑换单余额支付快照 Y/N，空=允许'' AFTER `points_amount`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
