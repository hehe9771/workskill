-- 商品维护统计 API 权限（复用 page 权限，无需新增菜单按钮）
INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067110700000000301', '-1', '1570687866138206208', '/shop/product/statistics', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/statistics","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
