-- ============================================================
-- 物流配送 Phase3：拼车采购、阈值配置、库存流水 + 权限
-- ============================================================

-- 拼车采购主表
CREATE TABLE IF NOT EXISTS `logistics_group_purchase` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1',
    `group_no` varchar(32) NOT NULL COMMENT '拼车编号',
    `initiator_warehouse_id` varchar(20) DEFAULT NULL COMMENT '发起人仓储中心ID',
    `initiator_warehouse_name` varchar(128) DEFAULT NULL COMMENT '发起人仓储中心名称',
    `product_id` varchar(32) DEFAULT NULL COMMENT '商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `total_quantity` int DEFAULT 0 COMMENT '总数量',
    `status` varchar(16) DEFAULT 'forming' COMMENT 'forming/confirmed/ordered/cancelled',
    `created_order_id` varchar(20) DEFAULT NULL COMMENT '生成的采购订单ID',
    `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
    `remark` varchar(500) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_no` (`group_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼车采购';

-- 拼车采购成员
CREATE TABLE IF NOT EXISTS `logistics_group_purchase_member` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1',
    `group_id` varchar(20) NOT NULL COMMENT '拼车ID',
    `warehouse_id` varchar(20) DEFAULT NULL COMMENT '仓储中心ID',
    `warehouse_name` varchar(128) DEFAULT NULL COMMENT '仓储中心名称',
    `quantity` int DEFAULT 0 COMMENT '采购数量',
    `role` varchar(16) DEFAULT 'invitee' COMMENT 'initiator/invitee',
    `response` varchar(16) DEFAULT 'pending' COMMENT 'pending/accepted/rejected',
    `response_time` datetime DEFAULT NULL COMMENT '响应时间',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼车采购成员';

-- 全局商品预警阈值
CREATE TABLE IF NOT EXISTS `logistics_product_threshold` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1',
    `product_id` varchar(32) NOT NULL COMMENT '商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `alert_threshold` int DEFAULT 0 COMMENT '预警阈值',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全局商品预警阈值';

-- 库存流水
CREATE TABLE IF NOT EXISTS `logistics_stock_record` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1',
    `record_no` varchar(32) NOT NULL COMMENT '流水编号',
    `record_type` varchar(16) NOT NULL COMMENT 'inbound/outbound',
    `target_type` varchar(16) NOT NULL COMMENT 'warehouse/station',
    `target_id` varchar(20) DEFAULT NULL COMMENT '目标ID',
    `target_name` varchar(128) DEFAULT NULL COMMENT '目标名称',
    `order_id` varchar(20) DEFAULT NULL COMMENT '关联订单ID',
    `order_no` varchar(32) DEFAULT NULL COMMENT '关联订单号',
    `product_id` varchar(32) DEFAULT NULL COMMENT '商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `quantity` int DEFAULT 0 COMMENT '数量',
    `remark` varchar(500) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存流水';

-- 种子：全局商品阈值
INSERT IGNORE INTO `logistics_product_threshold` VALUES
('2067123000000000001','-1','bp_500ml','瓶装水500ml',5000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067123000000000002','-1','bp_1l','瓶装水1L',3000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067123000000000003','-1','bp_5l','桶装水5L',500,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：拼车采购（forming）
INSERT IGNORE INTO `logistics_group_purchase` VALUES
('2067123100000000001','-1','GP20260625001','2067122100000000001','杭州仓储中心','bp_5l','桶装水5L',2500,'forming',NULL,NULL,'联合采购桶装水5L','NOT_DELETE','2026-06-25 09:00:00','1543837863788879871',NULL,NULL);

INSERT IGNORE INTO `logistics_group_purchase_member` VALUES
('2067123110000000001','-1','2067123100000000001','2067122100000000001','杭州仓储中心',1000,'initiator','accepted','2026-06-25 09:00:00','NOT_DELETE','2026-06-25 09:00:00','1543837863788879871',NULL,NULL),
('2067123110000000002','-1','2067123100000000001','2067122100000000002','宁波仓储中心',1500,'invitee','pending',NULL,'NOT_DELETE','2026-06-25 09:00:00','1543837863788879871',NULL,NULL);

-- 种子：拼车采购（confirmed）
INSERT IGNORE INTO `logistics_group_purchase` VALUES
('2067123100000000002','-1','GP20260624001','2067122100000000003','南京仓储中心','bp_18l','桶装水18.9L',1200,'confirmed',NULL,'2026-06-24 16:00:00','','NOT_DELETE','2026-06-24 14:00:00','1543837863788879871',NULL,NULL);

INSERT IGNORE INTO `logistics_group_purchase_member` VALUES
('2067123110000000003','-1','2067123100000000002','2067122100000000003','南京仓储中心',500,'initiator','accepted','2026-06-24 14:00:00','NOT_DELETE','2026-06-24 14:00:00','1543837863788879871',NULL,NULL),
('2067123110000000004','-1','2067123100000000002','2067122100000000001','杭州仓储中心',700,'invitee','accepted','2026-06-24 16:00:00','NOT_DELETE','2026-06-24 14:00:00','1543837863788879871',NULL,NULL);

-- 种子：库存流水
INSERT IGNORE INTO `logistics_stock_record` VALUES
('2067123200000000001','-1','IN20260616001','inbound','warehouse','2067122100000000001','杭州仓储中心','2067121000000000005','PO20260616001','bp_500ml','瓶装水500ml',15000,'采购收货入库','NOT_DELETE','2026-06-16 09:00:00','1543837863788879871',NULL,NULL),
('2067123200000000002','-1','IN20260615001','inbound','warehouse','2067122100000000003','南京仓储中心','2067121000000000004','PO20260615001','bp_5l','桶装水5L',2000,'采购收货入库','NOT_DELETE','2026-06-15 11:00:00','1543837863788879871',NULL,NULL),
('2067123200000000003','-1','OUT20260620001','outbound','station','2067122200000000001','滨江配送站',NULL,NULL,'bp_500ml','瓶装水500ml',200,'配送出库','NOT_DELETE','2026-06-20 14:00:00','1543837863788879871',NULL,NULL);

-- API 权限（超管角色 1570687866138206208）
INSERT IGNORE INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067120700000000001', '-1', '1570687866138206208', '/logistics/groupPurchase/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000002', '-1', '1570687866138206208', '/logistics/groupPurchase/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000003', '-1', '1570687866138206208', '/logistics/groupPurchase/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000004', '-1', '1570687866138206208', '/logistics/groupPurchase/respond', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/respond","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000005', '-1', '1570687866138206208', '/logistics/groupPurchase/confirmOrder', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/confirmOrder","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000006', '-1', '1570687866138206208', '/logistics/groupPurchase/generateOrder', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/generateOrder","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000007', '-1', '1570687866138206208', '/logistics/groupPurchase/cancel', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/groupPurchase/cancel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000010', '-1', '1570687866138206208', '/logistics/threshold/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/threshold/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000011', '-1', '1570687866138206208', '/logistics/threshold/saveBatch', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/threshold/saveBatch","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000012', '-1', '1570687866138206208', '/logistics/threshold/plantList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/threshold/plantList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000013', '-1', '1570687866138206208', '/logistics/threshold/plantSave', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/threshold/plantSave","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000020', '-1', '1570687866138206208', '/logistics/purchaseOrder/plantConfirm', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/plantConfirm","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000021', '-1', '1570687866138206208', '/logistics/purchaseOrder/ship', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/ship","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000022', '-1', '1570687866138206208', '/logistics/purchaseOrder/receive', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/receive","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000030', '-1', '1570687866138206208', '/logistics/warehouse/stockRecords', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/warehouse/stockRecords","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067120700000000031', '-1', '1570687866138206208', '/logistics/station/stockRecords', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/station/stockRecords","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 阈值配置菜单
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120200000000008', '-1', '0', '阈值配置', 'logisticsThresholdConfig', 'LogisticsThreshold', 'MENU', '2067121500000000001', 'MENU', '/logistics/thresholdConfig', 'logistics/thresholdConfig/index', 'setting-outlined', NULL, 'YES', 'YES', 'YES', 8, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067120400000000016', '-1', '1570687866138206208', '2067120200000000008', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000008","buttonInfo":[]}');

INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120530000000001', '-1', '2067120200000000008', '阈值查询', NULL, 'logisticsThresholdList', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120530000000002', '-1', '2067120200000000008', '阈值保存', NULL, 'logisticsThresholdSaveBatch', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- 拼车采购按钮
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120540000000001', '-1', '2067120200000000001', '发起拼车', NULL, 'logisticsGroupPurchaseAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 9, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000002', '-1', '2067120200000000001', '拼车响应', NULL, 'logisticsGroupPurchaseRespond', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000003', '-1', '2067120200000000001', '确认拼车', NULL, 'logisticsGroupPurchaseConfirmOrder', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 11, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000004', '-1', '2067120200000000001', '生成拼车订单', NULL, 'logisticsGroupPurchaseGenerateOrder', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 12, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000005', '-1', '2067120200000000001', '取消拼车', NULL, 'logisticsGroupPurchaseCancel', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 13, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000006', '-1', '2067120200000000001', '水厂确认', NULL, 'logisticsPurchaseOrderPlantConfirm', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 14, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000007', '-1', '2067120200000000001', '发货', NULL, 'logisticsPurchaseOrderShip', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 15, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120540000000008', '-1', '2067120200000000001', '收货', NULL, 'logisticsPurchaseOrderReceive', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 16, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067120200000000001","buttonInfo":["2067120300000000001","2067120300000000002","2067120300000000003","2067120300000000004","2067120300000000005","2067120300000000006","2067120520000000001","2067120520000000002","2067120540000000001","2067120540000000002","2067120540000000003","2067120540000000004","2067120540000000005","2067120540000000006","2067120540000000007","2067120540000000008"]}'
WHERE `ID` = '2067120400000000002';
