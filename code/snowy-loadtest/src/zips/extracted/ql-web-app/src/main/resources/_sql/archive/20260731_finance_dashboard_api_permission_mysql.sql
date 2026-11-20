-- 财务驾驶舱与扩展 API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110700000000201' AND '2067110700000000215';

INSERT INTO `SYS_RELATION` VALUES
('2067110700000000201', '-1', '1570687866138206208', '/finance/dashboard/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dashboard/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000202', '-1', '1570687866138206208', '/finance/dashboard/trend', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dashboard/trend","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000203', '-1', '1570687866138206208', '/finance/incomeExpense/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/incomeExpense/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000204', '-1', '1570687866138206208', '/finance/reconciliation/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000205', '-1', '1570687866138206208', '/finance/report/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/report/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000206', '-1', '1570687866138206208', '/finance/redPacket/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/redPacket/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000207', '-1', '1570687866138206208', '/finance/risk/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000208', '-1', '1570687866138206208', '/finance/currency/flow/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/flow/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000209', '-1', '1570687866138206208', '/finance/balanceLog/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/balanceLog/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110700000000210', '-1', '1570687866138206208', '/member/blacklist/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/blacklist/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
