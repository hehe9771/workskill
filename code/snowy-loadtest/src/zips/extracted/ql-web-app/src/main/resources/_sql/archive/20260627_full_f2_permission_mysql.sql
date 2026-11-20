-- ============================================================
-- 完整版 F2 API 权限：运费模板 + 电子面单占位
-- ============================================================

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067100600000000201' AND '2067100600000000220';

INSERT INTO `SYS_RELATION` VALUES
('2067100600000000201', '-1', '1570687866138206208', '/delivery/freight/template/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000202', '-1', '1570687866138206208', '/delivery/freight/template/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000203', '-1', '1570687866138206208', '/delivery/freight/template/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000204', '-1', '1570687866138206208', '/delivery/freight/template/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000205', '-1', '1570687866138206208', '/delivery/freight/template/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000206', '-1', '1570687866138206208', '/delivery/freight/template/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/freight/template/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000207', '-1', '1570687866138206208', '/delivery/label/setting/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/label/setting/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000208', '-1', '1570687866138206208', '/delivery/label/setting/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/label/setting/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000209', '-1', '1570687866138206208', '/delivery/label/setting/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/label/setting/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000210', '-1', '1570687866138206208', '/delivery/label/setting/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/label/setting/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
