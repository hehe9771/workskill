-- ============================================================
-- 财务 P1：提现增强 + 账户/入账/审计菜单
-- ============================================================

-- finance_user_cash 扩展字段
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'cash_no');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `cash_no` varchar(32) DEFAULT NULL COMMENT ''提现申请编号'' AFTER `user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'service_fee');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `service_fee` decimal(12,2) DEFAULT 0.00 COMMENT ''服务费'' AFTER `money`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'actual_money');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `actual_money` decimal(12,2) DEFAULT NULL COMMENT ''实到金额'' AFTER `service_fee`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'pay_status');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `pay_status` varchar(16) DEFAULT ''WAIT'' COMMENT ''打款状态 WAIT/PROCESSING/COMPLETED'' AFTER `apply_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'identity_tag');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `identity_tag` varchar(64) DEFAULT NULL COMMENT ''申请时身份标签'' AFTER `pay_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'region_province');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `region_province` varchar(64) DEFAULT NULL COMMENT ''申请时省份'' AFTER `identity_tag`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'region_city');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `region_city` varchar(64) DEFAULT NULL COMMENT ''申请时城市'' AFTER `region_province`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `finance_user_cash` SET `cash_no` = CONCAT('WD', `id`) WHERE `cash_no` IS NULL OR `cash_no` = '';
UPDATE `finance_user_cash` SET `actual_money` = `money` - IFNULL(`service_fee`, 0) WHERE `actual_money` IS NULL;
UPDATE `finance_user_cash` SET `pay_status` = 'WAIT' WHERE `pay_status` IS NULL OR `pay_status` = '';
UPDATE `finance_user_cash` SET `pay_status` = 'COMPLETED' WHERE `apply_status` = 'APPROVED' AND (`pay_status` IS NULL OR `pay_status` = 'WAIT');

-- 菜单：账户管理 / 入账管理 / 操作审计
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110100000000105','2067110100000000106','2067110100000000107');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110100000000005','2067110100000000006','2067110100000000007');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110100000000005', '-1', '0', '账户管理', 'financeAccount', 'FinAccount', 'MENU', '2067110100000000001', 'MENU', '/finance/account', 'finance/account/index', 'team-outlined', NULL, 'YES', 'YES', 'YES', 35, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110100000000006', '-1', '0', '入账管理', 'financeRevenue', 'FinRevenue', 'MENU', '2067110100000000001', 'MENU', '/finance/revenue', 'finance/revenue/index', 'import-outlined', NULL, 'YES', 'YES', 'YES', 36, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110100000000007', '-1', '0', '操作审计', 'financeAudit', 'FinAudit001', 'MENU', '2067110100000000001', 'MENU', '/finance/audit', 'finance/audit/index', 'audit-outlined', NULL, 'YES', 'YES', 'YES', 37, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110100000000105', '-1', '1570687866138206208', '2067110100000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000005","buttonInfo":[]}'),
('2067110100000000106', '-1', '1570687866138206208', '2067110100000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000006","buttonInfo":[]}'),
('2067110100000000107', '-1', '1570687866138206208', '2067110100000000007', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000007","buttonInfo":[]}');
