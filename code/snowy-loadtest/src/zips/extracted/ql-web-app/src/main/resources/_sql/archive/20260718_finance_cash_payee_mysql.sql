-- 提现单收款账户快照（2026-07-18）
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'payee_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `payee_id` varchar(64) DEFAULT NULL COMMENT ''收款账户ID'' AFTER `role_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'payee_type');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `payee_type` varchar(16) DEFAULT NULL COMMENT ''收款类型 bank/alipay/wechat'' AFTER `payee_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'payee_bank_name');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `payee_bank_name` varchar(64) DEFAULT NULL COMMENT ''收款银行/渠道名'' AFTER `payee_type`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'payee_account_no');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `payee_account_no` varchar(64) DEFAULT NULL COMMENT ''收款账号'' AFTER `payee_bank_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'payee_account_name');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `payee_account_name` varchar(64) DEFAULT NULL COMMENT ''收款户名'' AFTER `payee_account_no`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
