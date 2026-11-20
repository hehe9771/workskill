-- ============================================================
-- 财务：提现打款闭环字段 + 接口权限
-- ============================================================

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'pay_channel');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `pay_channel` varchar(32) DEFAULT NULL COMMENT ''打款通道'' AFTER `pay_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'pay_channel_no');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `pay_channel_no` varchar(64) DEFAULT NULL COMMENT ''打款通道单号'' AFTER `pay_channel`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'pay_fail_reason');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `pay_fail_reason` varchar(256) DEFAULT NULL COMMENT ''打款失败原因'' AFTER `pay_channel_no`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'pay_finish_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `pay_finish_time` datetime DEFAULT NULL COMMENT ''打款完成时间'' AFTER `pay_fail_reason`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'service_fee_flow_no');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `service_fee_flow_no` varchar(64) DEFAULT NULL COMMENT ''服务费流水号'' AFTER `pay_finish_time`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110800000000201', '2067110800000000202', '2067110800000000203');
INSERT INTO `SYS_RELATION` VALUES
('2067110800000000201', '-1', '1570687866138206208', '/finance/cash/pay', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/pay","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000202', '-1', '1570687866138206208', '/finance/cash/markPaySuccess', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/markPaySuccess","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000203', '-1', '1570687866138206208', '/finance/cash/markPayFail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/markPayFail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
