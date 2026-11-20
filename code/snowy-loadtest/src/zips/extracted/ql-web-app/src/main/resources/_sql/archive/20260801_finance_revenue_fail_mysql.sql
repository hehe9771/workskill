-- ============================================================
-- 财务：入账失败重试字段 + 接口权限
-- ============================================================

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'fail_reason');
SET @sql = IF(@col = 0, 'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `fail_reason` varchar(256) DEFAULT NULL COMMENT ''失败原因'' AFTER `remark`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'retry_count');
SET @sql = IF(@col = 0, 'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `retry_count` int DEFAULT 0 COMMENT ''重试次数'' AFTER `fail_reason`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'next_retry_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `next_retry_time` datetime DEFAULT NULL COMMENT ''下次重试时间'' AFTER `retry_count`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110800000000101', '2067110800000000102');
INSERT INTO `SYS_RELATION` VALUES
('2067110800000000101', '-1', '1570687866138206208', '/finance/revenue/retry', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/retry","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000102', '-1', '1570687866138206208', '/finance/revenue/batchRetry', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/batchRetry","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
