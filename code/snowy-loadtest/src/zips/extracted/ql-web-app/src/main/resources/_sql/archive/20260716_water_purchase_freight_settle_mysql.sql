-- 水采购运费结算字段 + 导出/结算权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_settled');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_settled` char(1) DEFAULT ''N'' COMMENT ''运费是否已结算 Y/N'' AFTER `freight_time`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_settle_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_settle_time` datetime DEFAULT NULL COMMENT ''运费结算时间'' AFTER `freight_settled`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_settle_user');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_settle_user` varchar(64) DEFAULT NULL COMMENT ''运费结算人'' AFTER `freight_settle_time`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `logistics_purchase_order` SET `freight_settled` = 'N' WHERE `freight_settled` IS NULL;

-- 按钮
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067110100000000022', '-1', '2067110100000000020', '结算运费', NULL, 'financeWaterPurchaseSettle', 'BUTTON', '2067110100000000001', 'BUTTON', NULL, NULL, NULL, NULL, 'YES', 'YES', 'YES', 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU),
('2067110100000000023', '-1', '2067110100000000020', '导出', NULL, 'financeWaterPurchaseExport', 'BUTTON', '2067110100000000001', 'BUTTON', NULL, NULL, NULL, NULL, 'YES', 'YES', 'YES', 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU);

-- 修正填写运费按钮 code/name，与前端 hasPerm 一致
UPDATE `SYS_RESOURCE` SET `NAME` = 'financeWaterPurchaseFillFreight', `CODE` = 'financeWaterPurchaseFillFreight' WHERE `ID` = '2067110100000000021';
UPDATE `SYS_RESOURCE` SET `NAME` = 'financeWaterPurchaseSettle' WHERE `ID` = '2067110100000000022';
UPDATE `SYS_RESOURCE` SET `NAME` = 'financeWaterPurchaseExport' WHERE `ID` = '2067110100000000023';

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110100000000205','2067110100000000206','2067110100000000207','2067110100000000208');

INSERT INTO `SYS_RELATION` VALUES
('2067110100000000205', '-1', '1570687866138206208', '2067110100000000022', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000020","buttonInfo":["2067110100000000022"]}'),
('2067110100000000206', '-1', '1570687866138206208', '2067110100000000023', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000020","buttonInfo":["2067110100000000023"]}'),
('2067110100000000207', '-1', '1570687866138206208', '/finance/waterPurchase/settleFreight', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/waterPurchase/settleFreight","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110100000000208', '-1', '1570687866138206208', '/finance/waterPurchase/export', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/waterPurchase/export","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
