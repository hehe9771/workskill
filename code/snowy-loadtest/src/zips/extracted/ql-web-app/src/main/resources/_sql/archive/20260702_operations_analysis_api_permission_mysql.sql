-- 运营分析：7 个子模块 API 权限（超管角色）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067160300000000201','2067160300000000202','2067160300000000203','2067160300000000204',
    '2067160300000000205','2067160300000000206','2067160300000000207','2067160300000000208',
    '2067160300000000209','2067160300000000210','2067160300000000211','2067160300000000212',
    '2067160300000000213','2067160300000000214','2067160300000000215','2067160300000000216',
    '2067160300000000217','2067160300000000218','2067160300000000219','2067160300000000220'
);

INSERT INTO `SYS_RELATION` VALUES
('2067160300000000201', '-1', '1570687866138206208', '/operations/investment/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/investment/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000202', '-1', '1570687866138206208', '/operations/investment/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/investment/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000203', '-1', '1570687866138206208', '/operations/serviceProvider/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/serviceProvider/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000204', '-1', '1570687866138206208', '/operations/serviceProvider/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/serviceProvider/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000205', '-1', '1570687866138206208', '/operations/warehouse/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/warehouse/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000206', '-1', '1570687866138206208', '/operations/warehouse/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/warehouse/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000207', '-1', '1570687866138206208', '/operations/promoter/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/promoter/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000208', '-1', '1570687866138206208', '/operations/promoter/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/promoter/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000209', '-1', '1570687866138206208', '/operations/deliveryStation/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/deliveryStation/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000210', '-1', '1570687866138206208', '/operations/deliveryStation/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/deliveryStation/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000211', '-1', '1570687866138206208', '/operations/userAnalysis/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/userAnalysis/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000212', '-1', '1570687866138206208', '/operations/userAnalysis/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/userAnalysis/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000213', '-1', '1570687866138206208', '/operations/repurchase/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000214', '-1', '1570687866138206208', '/operations/repurchase/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000215', '-1', '1570687866138206208', '/operations/repurchase/interval', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/interval","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000216', '-1', '1570687866138206208', '/operations/repurchase/profile', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/profile","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000217', '-1', '1570687866138206208', '/operations/repurchase/trend', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/trend","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160300000000218', '-1', '1570687866138206208', '/operations/repurchase/user', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/operations/repurchase/user","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
