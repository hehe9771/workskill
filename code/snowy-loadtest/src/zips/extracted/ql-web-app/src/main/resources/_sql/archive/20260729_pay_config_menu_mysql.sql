-- 支付配置菜单：挂载到“商城配置 / 接口配置”
-- 可重复执行；由 mysql --database 指定目标库，兼容本地 ql-cloud-ent 与生产 snowy-cloud-ent
SET NAMES utf8mb4;

DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067120900000000201',
    '2067120900000000202',
    '2067120900000000203',
    '2067120900000000204',
    '2067120900000000205',
    '2067120900000000206',
    '2067120900000000207'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067120900000000001',
    '2067120900000000011',
    '2067120900000000012',
    '2067120900000000013',
    '2067120900000000014',
    '2067120900000000015',
    '2067120900000000016'
);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
    `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
    `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
) VALUES
('2067120900000000001', '-1', '2067120700000000002', '支付配置', 'payChannelConfig', 'CfgPayChannel', 'MENU', '2067120100000000001',
 'MENU', '/shopconfig/pay', 'pay/channel/index', 'pay-circle-outlined', NULL, 'YES', 'YES', 'YES', 30, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000011', '-1', '2067120900000000001', '支付插件列表', 'payPluginList', 'CfgPayPluginList', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/plugin/list', NULL, NULL, NULL, 'YES', 'YES', 'YES', 1, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000012', '-1', '2067120900000000001', '通道配置列表', 'payPluginConfigPage', 'CfgPayPluginCfgPage', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/pluginConfig/page', NULL, NULL, NULL, 'YES', 'YES', 'YES', 2, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000013', '-1', '2067120900000000001', '保存通道配置', 'payPluginConfigSave', 'CfgPayPluginCfgSave', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/pluginConfig/save', NULL, NULL, NULL, 'YES', 'YES', 'YES', 3, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000014', '-1', '2067120900000000001', '商户配置列表', 'payMerchantPage', 'CfgPayMerchantPage', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/merchant/page', NULL, NULL, NULL, 'YES', 'YES', 'YES', 4, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000015', '-1', '2067120900000000001', '保存商户配置', 'payMerchantSave', 'CfgPayMerchantSave', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/merchant/save', NULL, NULL, NULL, 'YES', 'YES', 'YES', 5, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120900000000016', '-1', '2067120900000000001', '支付规则列表', 'payRoutePage', 'CfgPayRoutePage', 'BUTTON', '2067120100000000001',
 NULL, '/pay/channel/route/page', NULL, NULL, NULL, 'YES', 'YES', 'YES', 6, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- 保存支付规则接口作为菜单按钮权限写入 buttonInfo，API 权限由 SYS_RELATION 单独授权
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067120900000000201', '-1', '1570687866138206208', '2067120900000000001', 'SYS_ROLE_HAS_RESOURCE',
 '{"menuId":"2067120900000000001","buttonInfo":["2067120900000000011","2067120900000000012","2067120900000000013","2067120900000000014","2067120900000000015","2067120900000000016"]}'),
('2067120900000000202', '-1', '1570687866138206208', '/pay/channel/plugin/list', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/plugin/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120900000000203', '-1', '1570687866138206208', '/pay/channel/pluginConfig/page', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/pluginConfig/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120900000000204', '-1', '1570687866138206208', '/pay/channel/pluginConfig/save', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/pluginConfig/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120900000000205', '-1', '1570687866138206208', '/pay/channel/merchant/page', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/merchant/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120900000000206', '-1', '1570687866138206208', '/pay/channel/merchant/save', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/merchant/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120900000000207', '-1', '1570687866138206208', '/pay/channel/route/page', 'SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/pay/channel/route/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067120900000000208', '-1', '1570687866138206208', '/pay/channel/route/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/pay/channel/route/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID`='1570687866138206208' AND `TARGET_ID`='/pay/channel/route/save');
