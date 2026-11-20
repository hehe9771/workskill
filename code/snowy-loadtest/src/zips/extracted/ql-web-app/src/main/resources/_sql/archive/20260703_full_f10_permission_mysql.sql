-- ============================================================
-- 完整版 F10 API 权限：同城配送 + 多币种 + 押金桶
-- ============================================================

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067100600000000301' AND '2067100600000000320';
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110600000000201' AND '2067110600000000220';
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067090600000000301' AND '2067090600000000320';

INSERT INTO `SYS_RELATION` VALUES
('2067100600000000301', '-1', '1570687866138206208', '/delivery/station/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000302', '-1', '1570687866138206208', '/delivery/station/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000303', '-1', '1570687866138206208', '/delivery/station/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000304', '-1', '1570687866138206208', '/delivery/station/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000305', '-1', '1570687866138206208', '/delivery/station/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000306', '-1', '1570687866138206208', '/delivery/station/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/station/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067100600000000311', '-1', '1570687866138206208', '/delivery/local/order/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000312', '-1', '1570687866138206208', '/delivery/local/order/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000313', '-1', '1570687866138206208', '/delivery/local/order/dispatch', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/dispatch","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067100600000000314', '-1', '1570687866138206208', '/delivery/local/order/complete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/complete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067110600000000201', '-1', '1570687866138206208', '/finance/currency/config/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000202', '-1', '1570687866138206208', '/finance/currency/config/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000203', '-1', '1570687866138206208', '/finance/currency/config/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000204', '-1', '1570687866138206208', '/finance/currency/config/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000205', '-1', '1570687866138206208', '/finance/currency/config/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110600000000206', '-1', '1570687866138206208', '/finance/currency/account/adjust', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/account/adjust","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067090600000000301', '-1', '1570687866138206208', '/member/deposit/return/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/deposit/return/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000302', '-1', '1570687866138206208', '/member/deposit/return/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/deposit/return/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000303', '-1', '1570687866138206208', '/member/deposit/return/audit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/deposit/return/audit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000304', '-1', '1570687866138206208', '/member/deposit/bucket/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/deposit/bucket/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
