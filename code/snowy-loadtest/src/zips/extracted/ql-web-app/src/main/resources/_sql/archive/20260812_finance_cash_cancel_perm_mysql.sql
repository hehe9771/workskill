-- ============================================================
-- 财务：提现取消接口权限 + 按钮
-- ============================================================

DELETE FROM `SYS_RELATION` WHERE `ID` = '2067111200000000101';
INSERT INTO `SYS_RELATION` VALUES
('2067111200000000101', '-1', '1570687866138206208', '/finance/cash/cancel', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/cancel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067111200000000102', '-1', '1570687866138206208', '/finance/cash/batchCancel', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/cash/batchCancel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110500000000305', '2067110500000000306');
INSERT INTO `SYS_RESOURCE` VALUES
('2067110500000000305', '-1', '2067110100000000004', '提现取消', 'financeCashCancel', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110500000000306', '-1', '2067110100000000004', '批量取消提现', 'financeCashBatchCancel', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
