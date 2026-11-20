-- 商品 P0：Tab 统计、回收站恢复 API 权限
INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067070700000000001', '-1', '1570687866138206208', '/shop/product/tabSummary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/tabSummary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000002', '-1', '1570687866138206208', '/shop/product/restore', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/restore","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
