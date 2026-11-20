-- F3 API permissions: member grade + balance/points log + user adjust

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067090600000000401' AND '2067090600000000425';

INSERT INTO `SYS_RELATION` VALUES
('2067090600000000401', '-1', '1570687866138206208', '/member/grade/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000402', '-1', '1570687866138206208', '/member/grade/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000403', '-1', '1570687866138206208', '/member/grade/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000404', '-1', '1570687866138206208', '/member/grade/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000405', '-1', '1570687866138206208', '/member/grade/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000406', '-1', '1570687866138206208', '/member/grade/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/grade/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000407', '-1', '1570687866138206208', '/member/balanceLog/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/balanceLog/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000408', '-1', '1570687866138206208', '/member/pointsLog/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/pointsLog/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000409', '-1', '1570687866138206208', '/member/user/adjustBalance', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/user/adjustBalance","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000410', '-1', '1570687866138206208', '/member/user/adjustPoints', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/user/adjustPoints","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067090600000000411', '-1', '1570687866138206208', '/member/user/changeGrade', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/user/changeGrade","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
