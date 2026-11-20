-- ============================================================
-- 物流配送 MVP：水采购订单表 + 菜单 + 种子数据
-- ============================================================

CREATE TABLE IF NOT EXISTS `logistics_purchase_order` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `order_no` varchar(32) NOT NULL COMMENT '采购单号',
    `source` varchar(16) DEFAULT 'admin' COMMENT '来源: admin/warehouse/group',
    `group_purchase_id` varchar(32) DEFAULT NULL COMMENT '拼车单号',
    `warehouse_id` varchar(32) DEFAULT NULL COMMENT '仓储中心ID',
    `warehouse_name` varchar(128) DEFAULT NULL COMMENT '仓储中心名称',
    `plant_id` varchar(32) DEFAULT NULL COMMENT '水厂ID',
    `plant_name` varchar(128) DEFAULT NULL COMMENT '水厂名称',
    `carrier_id` varchar(32) DEFAULT NULL COMMENT '承运商ID',
    `carrier_name` varchar(128) DEFAULT NULL COMMENT '承运商名称',
    `driver_id` varchar(32) DEFAULT NULL COMMENT '司机ID',
    `driver_name` varchar(64) DEFAULT NULL COMMENT '司机姓名',
    `total_quantity` int DEFAULT 0 COMMENT '总数量',
    `amount` decimal(12,2) DEFAULT 0.00 COMMENT '总金额',
    `status` varchar(32) DEFAULT 'pending' COMMENT '状态',
    `approve_time` datetime DEFAULT NULL COMMENT '审核时间',
    `shipping_time` datetime DEFAULT NULL COMMENT '发货时间',
    `receive_time` datetime DEFAULT NULL COMMENT '收货时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_status` (`status`),
    KEY `idx_warehouse` (`warehouse_id`),
    KEY `idx_plant` (`plant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水采购订单';

CREATE TABLE IF NOT EXISTS `logistics_purchase_order_item` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '订单ID',
    `product_id` varchar(32) DEFAULT NULL COMMENT '商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `quantity` int DEFAULT 0 COMMENT '数量',
    `unit_price` decimal(10,2) DEFAULT 0.00 COMMENT '单价',
    `amount` decimal(12,2) DEFAULT 0.00 COMMENT '行金额',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水采购订单明细';

-- 菜单：物流配送模块（独立 MODULE，不占用商城配置 2067120100000000001）
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067121500000000001','2067120200000000001',
    '2067120300000000001','2067120300000000002','2067120300000000003',
    '2067120300000000004','2067120300000000005','2067120300000000006'
);

INSERT INTO `SYS_RESOURCE` VALUES
('2067121500000000001', '-1', NULL, '物流配送', 'logisticsModule', 'logisticsModule', 'MODULE', NULL, NULL, NULL, NULL, 'truck-outlined', '#2F54EB', NULL, NULL, NULL, 43, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120200000000001', '-1', '0', '水采购订单', 'logisticsPurchaseOrder', 'LogisticsPO', 'MENU', '2067121500000000001', 'MENU', '/logistics/purchaseOrder', 'logistics/purchaseOrder/index', 'file-text-outlined', NULL, 'YES', 'YES', 'YES', 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RESOURCE` VALUES
('2067120300000000001', '-1', '0', '新增采购订单', NULL, 'logisticsPurchaseOrderAdd', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120300000000002', '-1', '0', '审核通过', NULL, 'logisticsPurchaseOrderApprove', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120300000000003', '-1', '0', '审核驳回', NULL, 'logisticsPurchaseOrderReject', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120300000000004', '-1', '0', '取消订单', NULL, 'logisticsPurchaseOrderCancel', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120300000000005', '-1', '0', '订单详情', NULL, 'logisticsPurchaseOrderDetail', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120300000000006', '-1', '0', '统计查询', NULL, 'logisticsPurchaseOrderStats', 'BUTTON', '2067120200000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

-- 超管角色授权
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067120400000000001','2067121500000000099','2067120400000000002','2067120400000000003',
    '2067120400000000004','2067120400000000005','2067120400000000006',
    '2067120400000000007','2067120400000000008'
);

INSERT INTO `SYS_RELATION` VALUES
('2067121500000000099', '-1', '1570687866138206208', '2067121500000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067121500000000001","buttonInfo":[]}'),
('2067120400000000002', '-1', '1570687866138206208', '2067120200000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000001","buttonInfo":["2067120300000000001","2067120300000000002","2067120300000000003","2067120300000000004","2067120300000000005","2067120300000000006"]}'),
('2067120400000000003', '-1', '1570687866138206208', '2067120300000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000001","buttonInfo":[]}'),
('2067120400000000004', '-1', '1570687866138206208', '2067120300000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000002","buttonInfo":[]}'),
('2067120400000000005', '-1', '1570687866138206208', '2067120300000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000003","buttonInfo":[]}'),
('2067120400000000006', '-1', '1570687866138206208', '2067120300000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000004","buttonInfo":[]}'),
('2067120400000000007', '-1', '1570687866138206208', '2067120300000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000005","buttonInfo":[]}'),
('2067120400000000008', '-1', '1570687866138206208', '2067120300000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120300000000006","buttonInfo":[]}');

-- 种子数据（对齐原型 mock）
INSERT IGNORE INTO `logistics_purchase_order` (`id`, `tenant_id`, `order_no`, `source`, `warehouse_id`, `warehouse_name`, `plant_id`, `plant_name`, `carrier_id`, `carrier_name`, `driver_id`, `driver_name`, `total_quantity`, `amount`, `status`, `approve_time`, `shipping_time`, `receive_time`, `remark`, `delete_flag`, `create_time`, `create_user`) VALUES
('2067121000000000001', '-1', 'PO20260620001', 'warehouse', 'wh_hangzhou', '杭州仓储中心', NULL, NULL, NULL, NULL, NULL, NULL, 10000, 25000.00, 'pending', NULL, NULL, NULL, '', 'NOT_DELETE', '2026-06-24 09:30:00', '1543837863788879871'),
('2067121000000000002', '-1', 'PO20260620002', 'admin', 'wh_ningbo', '宁波仓储中心', NULL, NULL, NULL, NULL, NULL, NULL, 8000, 28000.00, 'pending', NULL, NULL, NULL, '紧急补货', 'NOT_DELETE', '2026-06-24 10:15:00', '1543837863788879871'),
('2067121000000000003', '-1', 'PO20260619001', 'warehouse', 'wh_hangzhou', '杭州仓储中心', 'WP2026001', '千岛湖水厂', 'CA2026001', '杭运承运商', 'DR2026001', '张师傅', 5000, 75000.00, 'shipping', '2026-06-19 10:00:00', '2026-06-19 14:00:00', NULL, '', 'NOT_DELETE', '2026-06-19 08:00:00', '1543837863788879871'),
('2067121000000000004', '-1', 'PO20260618001', 'warehouse', 'wh_nanjing', '南京仓储中心', 'WP2026003', '大别山水厂', NULL, NULL, NULL, NULL, 3000, 24000.00, 'plant_pending', '2026-06-18 14:00:00', NULL, NULL, '', 'NOT_DELETE', '2026-06-18 11:00:00', '1543837863788879871'),
('2067121000000000005', '-1', 'PO20260616001', 'warehouse', 'wh_hangzhou', '杭州仓储中心', 'WP2026001', '千岛湖水厂', 'CA2026001', '杭运承运商', 'DR2026001', '张师傅', 15000, 37500.00, 'completed', '2026-06-15 10:00:00', '2026-06-15 14:00:00', '2026-06-16 09:00:00', '', 'NOT_DELETE', '2026-06-15 08:00:00', '1543837863788879871');

INSERT IGNORE INTO `logistics_purchase_order_item` (`id`, `tenant_id`, `order_id`, `product_id`, `product_name`, `quantity`, `unit_price`, `amount`, `delete_flag`, `create_time`, `create_user`) VALUES
('2067121100000000001', '-1', '2067121000000000001', 'bp_500ml', '瓶装水500ml', 10000, 2.50, 25000.00, 'NOT_DELETE', '2026-06-24 09:30:00', '1543837863788879871'),
('2067121100000000002', '-1', '2067121000000000002', 'bp_1l', '瓶装水1L', 8000, 3.50, 28000.00, 'NOT_DELETE', '2026-06-24 10:15:00', '1543837863788879871'),
('2067121100000000003', '-1', '2067121000000000003', 'bp_trial', '水套餐体验装', 5000, 15.00, 75000.00, 'NOT_DELETE', '2026-06-19 08:00:00', '1543837863788879871'),
('2067121100000000004', '-1', '2067121000000000004', 'bp_5l', '桶装水5L', 3000, 8.00, 24000.00, 'NOT_DELETE', '2026-06-18 11:00:00', '1543837863788879871'),
('2067121100000000005', '-1', '2067121000000000005', 'bp_500ml', '瓶装水500ml', 15000, 2.50, 37500.00, 'NOT_DELETE', '2026-06-15 08:00:00', '1543837863788879871');
