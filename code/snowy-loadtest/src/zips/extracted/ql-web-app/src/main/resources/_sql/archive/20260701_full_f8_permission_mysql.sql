-- F8: finance settled/recharge/cash API permissions + button permissions
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110600000000101' AND '2067110600000000120';
DELETE FROM `SYS_RESOURCE` WHERE `ID` BETWEEN '2067110500000000201' AND '2067110500000000209';

INSERT INTO `SYS_RELATION` VALUES
('2067110600000000101', '-1', '1570687866138206208', '/finance/settled/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/settled/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000102', '-1', '1570687866138206208', '/finance/settled/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/settled/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000103', '-1', '1570687866138206208', '/finance/recharge/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/recharge/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000104', '-1', '1570687866138206208', '/finance/recharge/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/recharge/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000105', '-1', '1570687866138206208', '/finance/recharge/markPaid', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/recharge/markPaid","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000106', '-1', '1570687866138206208', '/finance/cash/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000107', '-1', '1570687866138206208', '/finance/cash/auditPass', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/auditPass","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000108', '-1', '1570687866138206208', '/finance/cash/auditReject', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/auditReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110500000000201', '-1', '2067110100000000003', '标记充值已付', 'financeRechargeMarkPaid', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000202', '-1', '2067110100000000004', '提现审核通过', 'financeCashAuditPass', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000203', '-1', '2067110100000000004', '提现审核拒绝', 'financeCashAuditReject', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
