-- 按件退单独记下抽奖佣金。空值是旧单：佣金曾经从退款金额里扣过。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_refund';

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `lottery_commission_amount` decimal(18,2) NULL COMMENT ''本单应追回的抽奖佣金，不从退款金额预扣'' AFTER `reward_deduct_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'lottery_commission_amount'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;
