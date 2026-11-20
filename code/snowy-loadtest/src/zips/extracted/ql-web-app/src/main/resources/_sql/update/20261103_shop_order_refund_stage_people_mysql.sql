-- 阶段代付售后退款记下两名付款人各自的退款金额。空值是旧单，仍按整笔退。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_refund';

SET @add_buyer = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `stage_buyer_refund_amount` decimal(18,2) NULL COMMENT ''阶段代付下单人本次退款，空表示不按两人拆'' AFTER `lottery_commission_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_buyer_refund_amount'
);
PREPARE stmt FROM @add_buyer; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_payer = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `stage_payer_refund_amount` decimal(18,2) NULL COMMENT ''阶段代付代付人本次退款，空表示不按两人拆'' AFTER `stage_buyer_refund_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_payer_refund_amount'
);
PREPARE stmt FROM @add_payer; EXECUTE stmt; DEALLOCATE PREPARE stmt;
