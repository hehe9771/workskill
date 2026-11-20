-- 退货退款：买家填写退货订单号和寄件人
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_refund';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `return_waybill_no` varchar(64) DEFAULT NULL COMMENT ''退货订单号''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'return_waybill_no'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `return_sender` varchar(64) DEFAULT NULL COMMENT ''寄件人''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'return_sender'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;
