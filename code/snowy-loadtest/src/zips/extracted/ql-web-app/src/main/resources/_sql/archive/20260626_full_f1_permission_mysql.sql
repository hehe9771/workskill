-- ============================================================
-- 完整版 F1 API 权限：订单扩展 + 配送物流公司
-- ============================================================

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067080600000000101' AND '2067080600000000120';
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067100600000000101' AND '2067100600000000120';

INSERT INTO `SYS_RELATION` VALUES
('2067080600000000101', '-1', '1570687866138206208', '/order/manage/ship', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/ship","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080600000000102', '-1', '1570687866138206208', '/order/manage/cancel', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/cancel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080600000000103', '-1', '1570687866138206208', '/order/manage/markPaid', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/markPaid","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067100600000000101', '-1', '1570687866138206208', '/delivery/express/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000102', '-1', '1570687866138206208', '/delivery/express/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000103', '-1', '1570687866138206208', '/delivery/express/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000104', '-1', '1570687866138206208', '/delivery/express/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000105', '-1', '1570687866138206208', '/delivery/express/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000106', '-1', '1570687866138206208', '/delivery/express/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/express/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
