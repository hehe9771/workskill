-- F9 API permissions: agent + supplier

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067130600000000301' AND '2067130600000000315';

INSERT INTO `SYS_RELATION` VALUES
('2067130600000000301', '-1', '1570687866138206208', '/agent/user/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/agent/user/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000302', '-1', '1570687866138206208', '/agent/user/bindParent', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/agent/user/bindParent","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000303', '-1', '1570687866138206208', '/agent/commission/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/agent/commission/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000304', '-1', '1570687866138206208', '/supplier/supplier/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/supplier/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000305', '-1', '1570687866138206208', '/supplier/supplier/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/supplier/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000306', '-1', '1570687866138206208', '/supplier/supplier/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/supplier/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000307', '-1', '1570687866138206208', '/supplier/supplier/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/supplier/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000308', '-1', '1570687866138206208', '/supplier/supplier/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/supplier/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067130600000000309', '-1', '1570687866138206208', '/supplier/capital/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/supplier/capital/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
