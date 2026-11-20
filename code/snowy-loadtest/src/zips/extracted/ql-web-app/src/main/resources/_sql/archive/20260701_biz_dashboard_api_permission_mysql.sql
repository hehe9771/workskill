-- 经营驾驶舱 API 权限（登录默认页 /index）
DELETE FROM `SYS_RELATION` WHERE `ID` = '2068070100000000001';

INSERT INTO `SYS_RELATION` VALUES
('2068070100000000001', '-1', '1570687866138206208', '/biz/dashboard/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/dashboard/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
