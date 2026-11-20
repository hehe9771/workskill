-- P0-P4 角色门户：管理端菜单、API 权限、中文修复
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 财务模块父级
SET @FINANCE_MODULE = '2067110100000000001';
SET @INVEST_MODULE = '2067200000000000001';
SET @SHOP_MODULE = '2063985852143710210';
SET @CONTENT_CATALOG = '2067210100000000006';
SET @SUPER_ROLE = '1570687866138206208';

-- ========== 菜单 ==========
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067110200000000110', '2067110300000000111', '2067110300000000121', '2067200600000000002'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067110200000000010', '2067110300000000011', '2067110300000000021', '2067200600000000001'
);

INSERT INTO `SYS_RESOURCE` VALUES
('2067110200000000010', '-1', '0', '资金池管理', 'financeDividendPool', 'FinDivPool', 'MENU', @FINANCE_MODULE, 'MENU', '/finance/dividendPool', 'finance/dividendPool/index', 'fund-outlined', NULL, 'YES', 'YES', 'YES', 38, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110300000000011', '-1', '0', '角色账户管理', 'financeRoleAccount', 'FinRoleAcct', 'MENU', @FINANCE_MODULE, 'MENU', '/finance/roleAccount', 'finance/roleAccount/index', 'wallet-outlined', NULL, 'YES', 'YES', 'YES', 39, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110300000000021', '-1', @CONTENT_CATALOG, '通知管理', 'rolePortalNotification', 'RolePortalNotify', 'MENU', @SHOP_MODULE, 'MENU', '/biz/rolePortalNotification', 'biz/rolePortalNotification/index', 'notification-outlined', NULL, 'YES', 'YES', 'YES', 25, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067200600000000001', '-1', '0', '角色认证审核', 'investmentRoleAudit', 'InvRoleAudit', 'MENU', @INVEST_MODULE, 'MENU', '/biz/investment/roleAudit', 'biz/investment/roleAudit/index', 'audit-outlined', NULL, 'YES', 'YES', 'YES', 12, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110200000000110', '-1', @SUPER_ROLE, '2067110200000000010', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000010","buttonInfo":[]}'),
('2067110300000000111', '-1', @SUPER_ROLE, '2067110300000000011', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110300000000011","buttonInfo":[]}'),
('2067110300000000121', '-1', @SUPER_ROLE, '2067110300000000021', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110300000000021","buttonInfo":[]}'),
('2067200600000000002', '-1', @SUPER_ROLE, '2067200600000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067200600000000001","buttonInfo":[]}');

-- ========== API 权限 ==========
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067110300000000211', '2067110300000000212',
    '2067110300000000221', '2067110300000000222', '2067110300000000223',
    '2067110300000000231', '2067110300000000232', '2067110300000000233'
);
INSERT INTO `SYS_RELATION` VALUES
('2067110300000000211', '-1', @SUPER_ROLE, '/biz/finance/roleAccount/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/finance/roleAccount/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000212', '-1', @SUPER_ROLE, '/biz/finance/roleAccount/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/finance/roleAccount/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000221', '-1', @SUPER_ROLE, '/biz/rolePortalNotification/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/rolePortalNotification/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000222', '-1', @SUPER_ROLE, '/biz/rolePortalNotification/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/rolePortalNotification/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000223', '-1', @SUPER_ROLE, '/biz/rolePortalNotification/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/rolePortalNotification/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000231', '-1', @SUPER_ROLE, '/finance/dividendPool/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000232', '-1', @SUPER_ROLE, '/finance/dividendPool/poolPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/poolPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000233', '-1', @SUPER_ROLE, '/finance/dividendPool/incomePage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/incomePage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 分红池其余接口
INSERT INTO `SYS_RELATION`
SELECT '2067110300000000234', '-1', @SUPER_ROLE, '/finance/dividendPool/distributionPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/distributionPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000234');

-- ========== 中文修复 ==========
UPDATE `SYS_RESOURCE` SET `TITLE` = '资金池管理' WHERE `ID` = '2067110200000000010';
UPDATE `SYS_RESOURCE` SET `TITLE` = '角色账户管理' WHERE `ID` = '2067110300000000011';
UPDATE `SYS_RESOURCE` SET `TITLE` = '通知管理' WHERE `ID` = '2067110300000000021';
UPDATE `SYS_RESOURCE` SET `TITLE` = '角色认证审核' WHERE `ID` = '2067200600000000001';
UPDATE `SYS_RESOURCE` SET `TITLE` = '招商中心' WHERE `ID` = '2067200000000000001';
UPDATE `SYS_RESOURCE` SET `TITLE` = '招商角色' WHERE `ID` = '2067200000000000002';

UPDATE `finance_dividend_pool` SET `pool_name` = '股东分红资金池', `period_label` = '长期' WHERE `pool_no` = 'DP-SHAREHOLDER';
UPDATE `finance_dividend_pool` SET `pool_name` = '联创分红资金池', `period_label` = '长期' WHERE `pool_no` = 'DP-COFOUNDER';
