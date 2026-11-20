-- ============================================================
-- 财务：红包全局 / 风控规则 API 权限 + 默认配置种子
-- ============================================================
SET NAMES utf8mb4;

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110900000000501' AND '2067110900000000504';
INSERT INTO `SYS_RELATION` VALUES
('2067110900000000501', '-1', '1570687866138206208', '/finance/redPacket/rules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/redPacket/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000502', '-1', '1570687866138206208', '/finance/redPacket/rules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/redPacket/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000503', '-1', '1570687866138206208', '/finance/risk/rules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000504', '-1', '1570687866138206208', '/finance/risk/rules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 按钮
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110900000000301', '2067110900000000302', '2067110900000000303', '2067110900000000304');
INSERT INTO `SYS_RESOURCE` VALUES
('2067110900000000301', '-1', '2067110200000000003', '红包规则', 'financeRedPacketRules', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000302', '-1', '2067110200000000003', '保存红包规则', 'financeRedPacketRulesSave', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 11, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000303', '-1', '2067110200000000005', '风控规则', 'financeRiskRules', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000304', '-1', '2067110200000000005', '保存风控规则', 'financeRiskRulesSave', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 11, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110900000000511' AND '2067110900000000514';
INSERT INTO `SYS_RELATION` VALUES
('2067110900000000511', '-1', '1570687866138206208', '2067110900000000301', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000003","buttonInfo":["2067110900000000301","2067110900000000302"]}'),
('2067110900000000512', '-1', '1570687866138206208', '2067110900000000302', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000003","buttonInfo":["2067110900000000302"]}'),
('2067110900000000513', '-1', '1570687866138206208', '2067110900000000303', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000005","buttonInfo":["2067110900000000303","2067110900000000304"]}'),
('2067110900000000514', '-1', '1570687866138206208', '2067110900000000304', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000005","buttonInfo":["2067110900000000304"]}');

-- 默认配置（不存在则插入）
INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000501', '-1', 'FINANCE_RED_PACKET',
'{"dailySignLimit":1,"defaultBalanceRatio":93,"defaultVoucherRatio":7,"defaultSignTimes":24,"lastDayPayoutRemain":true,"lotteryTiers":[{"multiplier":0.3,"weight":10},{"multiplier":0.5,"weight":25},{"multiplier":1.0,"weight":40},{"multiplier":1.5,"weight":15},{"multiplier":2.0,"weight":8},{"multiplier":3.0,"weight":2}]}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_RED_PACKET' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000502', '-1', 'FINANCE_RISK',
'{"enabled":true,"thresholdMode":"WITHDRAW_AUTO_AUDIT","fixedThreshold":5000,"highMultiple":2,"triggerOnApply":true,"triggerOnAuditPass":true}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_RISK' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));
