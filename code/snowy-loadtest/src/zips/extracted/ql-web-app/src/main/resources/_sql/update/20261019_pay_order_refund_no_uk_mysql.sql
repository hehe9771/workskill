-- 支付退款单号唯一。执行前先查重复：
-- SELECT refund_no, COUNT(*) c FROM PAY_ORDER_REFUND GROUP BY refund_no HAVING c > 1;
-- 有重复就停，不要带病加索引。
SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'PAY_ORDER_REFUND'
      AND INDEX_NAME = 'uk_pay_order_refund_no'
);
SET @sql = IF(@idx = 0,
    'ALTER TABLE `PAY_ORDER_REFUND` ADD UNIQUE INDEX `uk_pay_order_refund_no` (`refund_no`)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
