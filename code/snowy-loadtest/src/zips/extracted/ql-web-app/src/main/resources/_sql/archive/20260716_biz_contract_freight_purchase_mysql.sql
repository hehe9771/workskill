-- 业务电子合同、水采购运费、财务水采购菜单
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';

-- biz_role 电子合同签约
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'contract_signed');
SET @sql = IF(@col = 0, 'ALTER TABLE `biz_role` ADD COLUMN `contract_signed` char(1) DEFAULT ''N'' COMMENT ''是否签约电子合同 Y/N'' AFTER `payment_method`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 水采购订单运费（财务填写）
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_amount');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_amount` decimal(12,2) DEFAULT NULL COMMENT ''运费金额'' AFTER `amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_remark');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_remark` varchar(512) DEFAULT NULL COMMENT ''运费备注'' AFTER `freight_amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_purchase_order' AND COLUMN_NAME = 'freight_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_purchase_order` ADD COLUMN `freight_time` datetime DEFAULT NULL COMMENT ''运费登记时间'' AFTER `freight_remark`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 财务菜单：水采购订单（仅财务角色）
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110100000000201','2067110100000000202','2067110100000000203','2067110100000000204');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110100000000020','2067110100000000021','2067110100000000022');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110100000000020', '-1', '0', '水采购订单', 'financeWaterPurchase', 'FinWaterPo', 'MENU', '2067110100000000001', 'MENU', '/finance/waterPurchase', 'finance/waterPurchase/index', 'shopping-outlined', NULL, 'YES', 'YES', 'YES', 38, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU),
('2067110100000000021', '-1', '2067110100000000020', '填写运费', NULL, 'FinWaterPoFreight', 'BUTTON', '2067110100000000001', 'BUTTON', NULL, NULL, NULL, NULL, 'YES', 'YES', 'YES', 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU);

INSERT INTO `SYS_RELATION` VALUES
('2067110100000000201', '-1', '1570687866138206208', '2067110100000000020', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000020","buttonInfo":[]}'),
('2067110100000000202', '-1', '1570687866138206208', '2067110100000000021', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000021","buttonInfo":[]}'),
('2067110100000000203', '-1', '1570687866138206208', '/finance/waterPurchase/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/waterPurchase/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110100000000204', '-1', '1570687866138206208', '/finance/waterPurchase/fillFreight', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/waterPurchase/fillFreight","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
