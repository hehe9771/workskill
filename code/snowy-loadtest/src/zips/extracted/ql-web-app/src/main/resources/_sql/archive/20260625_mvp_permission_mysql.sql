-- ============================================================
-- MVP API 权限：超管角色授权
-- ============================================================

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067120500000000101' AND '2067120500000000150';
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067090500000000101' AND '2067090500000000120';
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067080500000000101' AND '2067080500000000120';

INSERT INTO `SYS_RELATION` VALUES
('2067120500000000101', '-1', '1570687866138206208', '/shopconfig/store/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/store/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000102', '-1', '1570687866138206208', '/shopconfig/store/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/store/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000103', '-1', '1570687866138206208', '/shopconfig/trade/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/trade/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000104', '-1', '1570687866138206208', '/shopconfig/trade/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/trade/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000105', '-1', '1570687866138206208', '/shopconfig/returnaddress/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/returnaddress/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000106', '-1', '1570687866138206208', '/shopconfig/returnaddress/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/returnaddress/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000107', '-1', '1570687866138206208', '/shopconfig/returnaddress/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/returnaddress/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000108', '-1', '1570687866138206208', '/shopconfig/returnaddress/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/returnaddress/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000109', '-1', '1570687866138206208', '/shopconfig/returnaddress/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/returnaddress/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067090500000000101', '-1', '1570687866138206208', '/member/user/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/user/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090500000000102', '-1', '1570687866138206208', '/member/address/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/address/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090500000000103', '-1', '1570687866138206208', '/member/address/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/address/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090500000000104', '-1', '1570687866138206208', '/member/address/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/address/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090500000000105', '-1', '1570687866138206208', '/member/address/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/address/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090500000000106', '-1', '1570687866138206208', '/member/address/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/address/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),

('2067080500000000101', '-1', '1570687866138206208', '/order/manage/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000102', '-1', '1570687866138206208', '/order/manage/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000103', '-1', '1570687866138206208', '/order/refund/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/refund/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000104', '-1', '1570687866138206208', '/order/refund/audit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/refund/audit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
