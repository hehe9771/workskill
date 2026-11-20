-- 订单 P0：售后申请、Tab 统计 API 权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067070700000000021', '-1', '1570687866138206208', '/order/refund/apply', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/refund/apply","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000022', '-1', '1570687866138206208', '/order/manage/tabSummary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/tabSummary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
