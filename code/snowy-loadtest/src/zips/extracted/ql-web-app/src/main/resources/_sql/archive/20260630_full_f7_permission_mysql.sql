-- F7: shopconfig region/printer/message API + trade scheduled + BUTTON permissions
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067120500000000201' AND '2067120500000000299';
DELETE FROM `SYS_RESOURCE` WHERE `ID` BETWEEN '2067120500000000201' AND '2067120500000000299';

INSERT INTO `SYS_RELATION` VALUES
('2067120500000000201', '-1', '1570687866138206208', '/shopconfig/region/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000202', '-1', '1570687866138206208', '/shopconfig/region/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000203', '-1', '1570687866138206208', '/shopconfig/region/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000204', '-1', '1570687866138206208', '/shopconfig/region/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000205', '-1', '1570687866138206208', '/shopconfig/region/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000206', '-1', '1570687866138206208', '/shopconfig/region/treeList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/region/treeList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000207', '-1', '1570687866138206208', '/shopconfig/printer/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/printer/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000208', '-1', '1570687866138206208', '/shopconfig/printer/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/printer/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000209', '-1', '1570687866138206208', '/shopconfig/printer/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/printer/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000210', '-1', '1570687866138206208', '/shopconfig/printer/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/printer/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000211', '-1', '1570687866138206208', '/shopconfig/printer/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/printer/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000212', '-1', '1570687866138206208', '/shopconfig/message/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/message/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000213', '-1', '1570687866138206208', '/shopconfig/message/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/message/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000214', '-1', '1570687866138206208', '/shopconfig/message/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/message/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000215', '-1', '1570687866138206208', '/shopconfig/message/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/message/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000216', '-1', '1570687866138206208', '/shopconfig/message/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/message/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120500000000217', '-1', '1570687866138206208', '/shopconfig/trade/runScheduledTasks', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shopconfig/trade/runScheduledTasks","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

INSERT INTO `SYS_RESOURCE` VALUES
('2067120500000000201', '-1', '2067080100000000002', '发货', 'orderManageShip', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000202', '-1', '2067080100000000002', '取消订单', 'orderManageCancel', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000203', '-1', '2067090100000000002', '调整余额', 'memberUserAdjustBalance', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000204', '-1', '2067120100000000004', '新增退货地址', 'shopConfigReturnAddressAdd', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
