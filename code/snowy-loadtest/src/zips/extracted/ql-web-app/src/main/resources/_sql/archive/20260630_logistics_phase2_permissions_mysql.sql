-- ============================================================
-- 物流配送 Phase2：API 权限 + 按钮授权（超管角色）
-- ============================================================

-- 水厂按钮
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120500000000001', '-1', '2067120200000000004', '水厂分页', NULL, 'logisticsWaterPlantPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000002', '-1', '2067120200000000004', '新增水厂', NULL, 'logisticsWaterPlantAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000003', '-1', '2067120200000000004', '编辑水厂', NULL, 'logisticsWaterPlantEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000004', '-1', '2067120200000000004', '删除水厂', NULL, 'logisticsWaterPlantDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120500000000005', '-1', '2067120200000000004', '水厂统计', NULL, 'logisticsWaterPlantStats', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- 仓储/配送站/承运商/计划/商品 按钮（列表+CRUD）
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120510000000001', '-1', '2067120200000000002', '仓储库存查询', NULL, 'logisticsWarehousePage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000002', '-1', '2067120200000000003', '配送站库存查询', NULL, 'logisticsStationPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000003', '-1', '2067121600000000006', '承运商新增', NULL, 'logisticsCarrierAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000004', '-1', '2067121600000000006', '承运商编辑', NULL, 'logisticsCarrierEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000005', '-1', '2067121600000000006', '承运商删除', NULL, 'logisticsCarrierDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000006', '-1', '2067121600000000005', '采购计划新增', NULL, 'logisticsPurchasePlanAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000007', '-1', '2067121600000000005', '采购计划编辑', NULL, 'logisticsPurchasePlanEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000008', '-1', '2067121600000000005', '采购计划删除', NULL, 'logisticsPurchasePlanDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000009', '-1', '2067121600000000007', '采购商品新增', NULL, 'logisticsPurchaseProductAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000010', '-1', '2067121600000000007', '采购商品编辑', NULL, 'logisticsPurchaseProductEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000011', '-1', '2067121600000000007', '采购商品删除', NULL, 'logisticsPurchaseProductDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- 采购订单增强按钮
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120520000000001', '-1', '2067120200000000001', '分配水厂', NULL, 'logisticsPurchaseOrderAssignPlant', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 7, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120520000000002', '-1', '2067120200000000001', '分配承运商', NULL, 'logisticsPurchaseOrderAssignCarrier', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 8, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- API 权限（SYS_ROLE_HAS_PERMISSION）
DELETE FROM `SYS_RELATION` WHERE `ID` LIKE '20671206%' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION';

INSERT IGNORE INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067120600000000001', '-1', '1570687866138206208', '/logistics/waterPlant/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000002', '-1', '1570687866138206208', '/logistics/waterPlant/stats', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/stats","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000003', '-1', '1570687866138206208', '/logistics/waterPlant/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000004', '-1', '1570687866138206208', '/logistics/waterPlant/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000005', '-1', '1570687866138206208', '/logistics/waterPlant/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000006', '-1', '1570687866138206208', '/logistics/waterPlant/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000007', '-1', '1570687866138206208', '/logistics/waterPlant/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/waterPlant/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000010', '-1', '1570687866138206208', '/logistics/warehouse/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/warehouse/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000011', '-1', '1570687866138206208', '/logistics/warehouse/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/warehouse/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000012', '-1', '1570687866138206208', '/logistics/warehouse/inventory', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/warehouse/inventory","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000013', '-1', '1570687866138206208', '/logistics/warehouse/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/warehouse/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000020', '-1', '1570687866138206208', '/logistics/station/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/station/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000021', '-1', '1570687866138206208', '/logistics/station/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/station/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000022', '-1', '1570687866138206208', '/logistics/station/inventory', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/station/inventory","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000030', '-1', '1570687866138206208', '/logistics/carrier/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000031', '-1', '1570687866138206208', '/logistics/carrier/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000032', '-1', '1570687866138206208', '/logistics/carrier/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000033', '-1', '1570687866138206208', '/logistics/carrier/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000034', '-1', '1570687866138206208', '/logistics/carrier/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000035', '-1', '1570687866138206208', '/logistics/carrier/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/carrier/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000040', '-1', '1570687866138206208', '/logistics/purchasePlan/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchasePlan/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000041', '-1', '1570687866138206208', '/logistics/purchasePlan/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchasePlan/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000042', '-1', '1570687866138206208', '/logistics/purchasePlan/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchasePlan/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000043', '-1', '1570687866138206208', '/logistics/purchasePlan/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchasePlan/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000044', '-1', '1570687866138206208', '/logistics/purchasePlan/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchasePlan/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000050', '-1', '1570687866138206208', '/logistics/purchaseProduct/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000051', '-1', '1570687866138206208', '/logistics/purchaseProduct/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000052', '-1', '1570687866138206208', '/logistics/purchaseProduct/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000053', '-1', '1570687866138206208', '/logistics/purchaseProduct/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000054', '-1', '1570687866138206208', '/logistics/purchaseProduct/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000055', '-1', '1570687866138206208', '/logistics/purchaseProduct/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseProduct/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000060', '-1', '1570687866138206208', '/logistics/purchaseOrder/assignPlant', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/assignPlant","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000061', '-1', '1570687866138206208', '/logistics/purchaseOrder/assignCarrier', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/assignCarrier","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000062', '-1', '1570687866138206208', '/logistics/purchaseOrder/plantOptions', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/plantOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120600000000063', '-1', '1570687866138206208', '/logistics/purchaseOrder/carrierOptions', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/carrierOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 更新菜单按钮授权
UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067120200000000001","buttonInfo":["2067120300000000001","2067120300000000002","2067120300000000003","2067120300000000004","2067120300000000005","2067120300000000006","2067120520000000001","2067120520000000002"]}'
WHERE `ID` = '2067120400000000002';

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067120200000000004","buttonInfo":["2067120500000000001","2067120500000000002","2067120500000000003","2067120500000000004","2067120500000000005"]}'
WHERE `ID` = '2067120400000000012';

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067121600000000006","buttonInfo":["2067120510000000003","2067120510000000004","2067120510000000005"]}'
WHERE `ID` = '2067121600000000014';

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067121600000000005","buttonInfo":["2067120510000000006","2067120510000000007","2067120510000000008"]}'
WHERE `ID` = '2067121600000000013';

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067121600000000007","buttonInfo":["2067120510000000010","2067120510000000011","2067120510000000009"]}'
WHERE `ID` = '2067121600000000015';
