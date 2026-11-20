-- 提现代码上线前执行。支付宝商户转账单号，重试必须复用。
SET @col = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_user_cash'
      AND COLUMN_NAME = 'alipay_out_biz_no'
);
SET @sql = IF(@col = 0,
    'ALTER TABLE `finance_user_cash` ADD COLUMN `alipay_out_biz_no` varchar(64) NULL COMMENT ''支付宝商户转账单号'' AFTER `pay_channel_no`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_user_cash'
      AND INDEX_NAME = 'uk_finance_user_cash_alipay_out_biz_no'
);
SET @sql = IF(@idx = 0,
    'ALTER TABLE `finance_user_cash` ADD UNIQUE INDEX `uk_finance_user_cash_alipay_out_biz_no` (`alipay_out_biz_no`)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
