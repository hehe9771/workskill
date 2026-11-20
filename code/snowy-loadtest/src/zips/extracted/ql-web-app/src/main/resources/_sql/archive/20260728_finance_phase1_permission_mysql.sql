-- 财务 P1 API 权限与按钮
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110600000000201' AND '2067110600000000220';
DELETE FROM `SYS_RESOURCE` WHERE `ID` BETWEEN '2067110500000000301' AND '2067110500000000310';

INSERT INTO `SYS_RELATION` VALUES
('2067110600000000201', '-1', '1570687866138206208', '/finance/cash/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000202', '-1', '1570687866138206208', '/finance/cash/batchAuditPass', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/batchAuditPass","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000203', '-1', '1570687866138206208', '/finance/cash/batchAuditReject', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/batchAuditReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000204', '-1', '1570687866138206208', '/finance/cash/withdrawRules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/withdrawRules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000205', '-1', '1570687866138206208', '/finance/cash/saveWithdrawRules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/saveWithdrawRules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000206', '-1', '1570687866138206208', '/finance/cash/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000207', '-1', '1570687866138206208', '/finance/account/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/account/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000208', '-1', '1570687866138206208', '/finance/account/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/account/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000209', '-1', '1570687866138206208', '/finance/revenue/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000210', '-1', '1570687866138206208', '/finance/revenue/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000211', '-1', '1570687866138206208', '/finance/revenue/confirmSettle', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/confirmSettle","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000212', '-1', '1570687866138206208', '/finance/revenue/batchConfirmSettle', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/batchConfirmSettle","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000213', '-1', '1570687866138206208', '/finance/audit/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/audit/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000214', '-1', '1570687866138206208', '/finance/audit/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/audit/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000215', '-1', '1570687866138206208', '/finance/audit/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/audit/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110500000000301', '-1', '2067110100000000004', '批量审核通过', 'financeCashBatchPass', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000302', '-1', '2067110100000000004', '提现规则配置', 'financeCashWithdrawRule', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000303', '-1', '2067110100000000006', '确认入账', 'financeRevenueConfirmSettle', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000304', '-1', '2067110100000000006', '批量确认入账', 'financeRevenueBatchSettle', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
