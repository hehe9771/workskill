-- 水采购指派库存匹配接口权限（超管角色）
INSERT IGNORE INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067160700000000101', '-1', '1570687866138206208', '/logistics/purchaseOrder/plantStockSummary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/plantStockSummary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067160700000000102', '-1', '1570687866138206208', '/logistics/purchaseOrder/plantStockMatch', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/plantStockMatch","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
