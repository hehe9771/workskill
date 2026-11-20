-- ============================================================
-- 物流配送 Phase2：全模块表结构 + 菜单 + 种子数据
-- ============================================================

-- 水厂
CREATE TABLE IF NOT EXISTS `logistics_water_plant` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1',
    `plant_code` varchar(32) DEFAULT NULL COMMENT '水厂编码',
    `plant_name` varchar(128) NOT NULL COMMENT '水厂名称',
    `account` varchar(64) DEFAULT NULL COMMENT '登录账号',
    `password` varchar(128) DEFAULT NULL COMMENT '登录密码',
    `status` varchar(16) DEFAULT 'active' COMMENT 'active/inactive',
    `contract_no` varchar(64) DEFAULT NULL COMMENT '合同编号',
    `contact_person` varchar(64) DEFAULT NULL,
    `contact_phone` varchar(32) DEFAULT NULL,
    `province` varchar(32) DEFAULT NULL,
    `city` varchar(32) DEFAULT NULL,
    `district` varchar(32) DEFAULT NULL,
    `address` varchar(256) DEFAULT NULL,
    `longitude` decimal(10,6) DEFAULT NULL,
    `latitude` decimal(10,6) DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水厂';

-- 仓储中心
CREATE TABLE IF NOT EXISTS `logistics_warehouse` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `warehouse_code` varchar(32) DEFAULT NULL,
    `warehouse_name` varchar(128) NOT NULL,
    `contact_person` varchar(64) DEFAULT NULL,
    `contact_phone` varchar(32) DEFAULT NULL,
    `province` varchar(32) DEFAULT NULL,
    `city` varchar(32) DEFAULT NULL,
    `district` varchar(32) DEFAULT NULL,
    `address` varchar(256) DEFAULT NULL,
    `longitude` decimal(10,6) DEFAULT NULL,
    `latitude` decimal(10,6) DEFAULT NULL,
    `user_id` varchar(32) DEFAULT NULL,
    `user_name` varchar(64) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓储中心';

-- 配送站
CREATE TABLE IF NOT EXISTS `logistics_station` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `station_code` varchar(32) DEFAULT NULL,
    `station_name` varchar(128) NOT NULL,
    `warehouse_id` varchar(20) DEFAULT NULL COMMENT '所属仓储中心',
    `warehouse_name` varchar(128) DEFAULT NULL,
    `contact_person` varchar(64) DEFAULT NULL,
    `contact_phone` varchar(32) DEFAULT NULL,
    `province` varchar(32) DEFAULT NULL,
    `city` varchar(32) DEFAULT NULL,
    `district` varchar(32) DEFAULT NULL,
    `address` varchar(256) DEFAULT NULL,
    `user_id` varchar(32) DEFAULT NULL,
    `user_name` varchar(64) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站';

-- 承运商
CREATE TABLE IF NOT EXISTS `logistics_carrier` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `carrier_code` varchar(32) DEFAULT NULL,
    `carrier_name` varchar(128) NOT NULL,
    `account` varchar(64) DEFAULT NULL,
    `status` varchar(16) DEFAULT 'active',
    `contact_person` varchar(64) DEFAULT NULL,
    `contact_phone` varchar(32) DEFAULT NULL,
    `license_no` varchar(64) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商';

-- 承运商司机
CREATE TABLE IF NOT EXISTS `logistics_carrier_driver` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `carrier_id` varchar(20) NOT NULL,
    `driver_name` varchar(64) NOT NULL,
    `phone` varchar(32) DEFAULT NULL,
    `driver_license` varchar(64) DEFAULT NULL,
    `truck_model` varchar(64) DEFAULT NULL,
    `truck_brand` varchar(64) DEFAULT NULL,
    `truck_plate` varchar(32) DEFAULT NULL,
    `truck_condition` varchar(32) DEFAULT NULL,
    `truck_year` int DEFAULT NULL,
    `remark` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商司机';

-- 配置采购商品
CREATE TABLE IF NOT EXISTS `logistics_purchase_product` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `product_id` varchar(32) DEFAULT NULL COMMENT '商城商品ID',
    `product_name` varchar(128) NOT NULL,
    `unit` varchar(16) DEFAULT NULL,
    `purchase_price` decimal(10,2) DEFAULT 0.00,
    `status` varchar(16) DEFAULT 'ENABLE',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置采购商品';

-- 采购计划
CREATE TABLE IF NOT EXISTS `logistics_purchase_plan` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `plan_no` varchar(32) NOT NULL,
    `plant_id` varchar(20) DEFAULT NULL,
    `plant_name` varchar(128) DEFAULT NULL,
    `product_id` varchar(32) DEFAULT NULL,
    `product_name` varchar(128) DEFAULT NULL,
    `quantity` int DEFAULT 0,
    `produced_qty` int DEFAULT 0,
    `status` varchar(16) DEFAULT 'producing' COMMENT 'producing/completed',
    `remark` varchar(500) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plan_no` (`plan_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购计划';

-- 仓储库存
CREATE TABLE IF NOT EXISTS `logistics_warehouse_inventory` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `warehouse_id` varchar(20) NOT NULL,
    `product_id` varchar(32) DEFAULT NULL,
    `product_name` varchar(128) DEFAULT NULL,
    `quantity` int DEFAULT 0,
    `cloud_quantity` int DEFAULT 0,
    `alert_threshold` int DEFAULT 0,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_wh_product` (`warehouse_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓储中心库存';

-- 配送站库存
CREATE TABLE IF NOT EXISTS `logistics_station_inventory` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `station_id` varchar(20) NOT NULL,
    `product_id` varchar(32) DEFAULT NULL,
    `product_name` varchar(128) DEFAULT NULL,
    `quantity` int DEFAULT 0,
    `alert_threshold` int DEFAULT 0,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_st_product` (`station_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站库存';

-- 水厂库存
CREATE TABLE IF NOT EXISTS `logistics_plant_inventory` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `plant_id` varchar(20) NOT NULL,
    `product_id` varchar(32) DEFAULT NULL,
    `product_name` varchar(128) DEFAULT NULL,
    `quantity` int DEFAULT 0,
    `alert_threshold` int DEFAULT 0,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_plant_product` (`plant_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水厂库存';

-- 菜单
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067120200000000002','2067120200000000003','2067120200000000004',
    '2067121600000000005','2067121600000000006','2067121600000000007',
    '2067120300000000010','2067120300000000011','2067120300000000012',
    '2067120300000000013','2067120300000000014','2067120300000000015',
    '2067120400000000010','2067120400000000011','2067120400000000012',
    '2067121600000000013','2067121600000000014','2067121600000000015'
);

INSERT INTO `SYS_RESOURCE` VALUES
('2067120200000000002', '-1', '0', '仓储中心库存', 'logisticsWarehouseInventory', 'LogisticsWhInv', 'MENU', '2067121500000000001', 'MENU', '/logistics/warehouseInventory', 'logistics/warehouseInventory/index', 'warehouse-outlined', NULL, 'YES', 'YES', 'YES', 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120200000000003', '-1', '0', '配送站库存', 'logisticsStationInventory', 'LogisticsStInv', 'MENU', '2067121500000000001', 'MENU', '/logistics/stationInventory', 'logistics/stationInventory/index', 'inbox-outlined', NULL, 'YES', 'YES', 'YES', 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120200000000004', '-1', '0', '水厂管理', 'logisticsWaterPlant', 'LogisticsPlant', 'MENU', '2067121500000000001', 'MENU', '/logistics/waterPlant', 'logistics/waterPlant/index', 'bank-outlined', NULL, 'YES', 'YES', 'YES', 4, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067121600000000005', '-1', '0', '采购计划', 'logisticsPurchasePlan', 'LogisticsPlan', 'MENU', '2067121500000000001', 'MENU', '/logistics/purchasePlan', 'logistics/purchasePlan/index', 'profile-outlined', NULL, 'YES', 'YES', 'YES', 5, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067121600000000006', '-1', '0', '承运商明细', 'logisticsCarrier', 'LogisticsCarrier', 'MENU', '2067121500000000001', 'MENU', '/logistics/carrier', 'logistics/carrier/index', 'car-outlined', NULL, 'YES', 'YES', 'YES', 6, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067121600000000007', '-1', '0', '配置采购商品', 'logisticsPurchaseProduct', 'LogisticsPurProd', 'MENU', '2067121500000000001', 'MENU', '/logistics/purchaseProduct', 'logistics/purchaseProduct/index', 'shopping-cart-outlined', NULL, 'YES', 'YES', 'YES', 7, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067120400000000010', '-1', '1570687866138206208', '2067120200000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000002","buttonInfo":[]}'),
('2067120400000000011', '-1', '1570687866138206208', '2067120200000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000003","buttonInfo":[]}'),
('2067120400000000012', '-1', '1570687866138206208', '2067120200000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000004","buttonInfo":[]}'),
('2067121600000000013', '-1', '1570687866138206208', '2067121600000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067121600000000005","buttonInfo":[]}'),
('2067121600000000014', '-1', '1570687866138206208', '2067121600000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067121600000000006","buttonInfo":[]}'),
('2067121600000000015', '-1', '1570687866138206208', '2067121600000000007', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067121600000000007","buttonInfo":[]}');

-- 种子：水厂
INSERT IGNORE INTO `logistics_water_plant` VALUES
('2067122000000000001','-1','WP2026001','千岛湖水厂','qiandao',NULL,'active','HT-2026-001','李厂长','13800138000','浙江省','杭州市','淳安县','千岛湖镇开发路88号',119.044000,29.608000,'优质水源基地','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122000000000002','-1','WP2026002','四明山水厂','siming',NULL,'active','HT-2026-002','王厂长','13900139001','浙江省','宁波市','余姚市','四明山镇清泉路22号',121.128000,29.736000,'','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122000000000003','-1','WP2026003','大别山水厂','dabie',NULL,'active','HT-2026-003','陈厂长','13700137002','安徽省','六安市','金寨县','金寨县梅山镇泉水村',115.934000,31.727000,'优质山泉水源','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：仓储中心
INSERT IGNORE INTO `logistics_warehouse` VALUES
('2067122100000000001','-1','wh_hangzhou','杭州仓储中心','周经理','0571-88001111','浙江省','杭州市','余杭区','杭州市余杭区仓前街道物流大道88号',120.022000,30.283000,'U10001','周经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122100000000002','-1','wh_ningbo','宁波仓储中心','吴经理','0574-88002222','浙江省','宁波市','北仑区','宁波市北仑区保税港区港东大道66号',121.840000,29.903000,'U10003','吴经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122100000000003','-1','wh_nanjing','南京仓储中心','郑经理','025-88003333','江苏省','南京市','江宁区','南京市江宁区空港物流园华商路12号',118.836000,31.928000,'U10002','郑经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：配送站
INSERT IGNORE INTO `logistics_station` VALUES
('2067122200000000001','-1','st_binjiang','滨江配送站','2067122100000000001','杭州仓储中心','小刘','0571-88001122','浙江省','杭州市','滨江区','杭州市滨江区江南大道168号','U10001','周经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122200000000002','-1','st_xihu','西湖配送站','2067122100000000001','杭州仓储中心','小陈','0571-88001133','浙江省','杭州市','西湖区','杭州市西湖区文三路500号','U10001','周经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122200000000003','-1','st_haishu','海曙配送站','2067122100000000002','宁波仓储中心','小王','0574-88002211','浙江省','宁波市','海曙区','宁波市海曙区中山东路88号','U10003','吴经理','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：承运商
INSERT IGNORE INTO `logistics_carrier` VALUES
('2067122300000000001','-1','CA2026001','杭运承运商','carrier001','active','陈经理','13900139000','330101199001011234','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122300000000002','-1','CA2026002','宁波速达承运商','carrier002','active','王经理','13800138001','330101199102022345','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

INSERT IGNORE INTO `logistics_carrier_driver` VALUES
('2067122310000000001','-1','2067122300000000001','张师傅','13900139000','C1-330101234567','中型厢式货车','福田欧马可','浙A·88888','良好',2023,'常驻司机','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122310000000002','-1','2067122300000000002','赵师傅','13700137002','B2-320101456789','冷藏车','东风天锦','苏A·55555','良好',2024,'长途运输','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：采购商品
INSERT IGNORE INTO `logistics_purchase_product` VALUES
('2067122400000000001','-1','bp_500ml','瓶装水500ml','瓶',1.50,'ENABLE','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122400000000002','-1','bp_1l','瓶装水1L','瓶',2.50,'ENABLE','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122400000000003','-1','bp_5l','桶装水5L','桶',8.00,'ENABLE','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122400000000004','-1','bp_18l','桶装水18.9L','桶',12.00,'ENABLE','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122400000000005','-1','bp_trial','水套餐体验装','箱',25.00,'ENABLE','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：采购计划
INSERT IGNORE INTO `logistics_purchase_plan` VALUES
('2067122500000000001','-1','PP20260620001','2067122000000000001','千岛湖水厂','bp_500ml','瓶装水500ml',40000,32000,'producing','公司下达备货计划','NOT_DELETE','2026-06-20 09:00:00','1543837863788879871',NULL,NULL),
('2067122500000000002','-1','PP20260617001','2067122000000000002','四明山水厂','bp_gift','多品类礼盒',5000,5000,'completed','已完成生产备货','NOT_DELETE','2026-06-17 09:00:00','1543837863788879871',NULL,NULL);

-- 种子：仓储库存
INSERT IGNORE INTO `logistics_warehouse_inventory` VALUES
('2067122600000000001','-1','2067122100000000001','bp_500ml','瓶装水500ml',50000,100000,5000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122600000000002','-1','2067122100000000001','bp_1l','瓶装水1L',30000,60000,3000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122600000000003','-1','2067122100000000002','bp_500ml','瓶装水500ml',25000,50000,3000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122600000000004','-1','2067122100000000003','bp_5l','桶装水5L',3000,10000,500,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：配送站库存
INSERT IGNORE INTO `logistics_station_inventory` VALUES
('2067122700000000001','-1','2067122200000000001','bp_500ml','瓶装水500ml',2000,300,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122700000000002','-1','2067122200000000002','bp_500ml','瓶装水500ml',150,300,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122700000000003','-1','2067122200000000003','bp_500ml','瓶装水500ml',1500,300,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 种子：水厂库存
INSERT IGNORE INTO `logistics_plant_inventory` VALUES
('2067122800000000001','-1','2067122000000000001','bp_500ml','瓶装水500ml',32000,5000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122800000000002','-1','2067122000000000001','bp_trial','水套餐体验装',8600,2000,'NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

-- 更新采购订单 seed 关联真实 ID
UPDATE `logistics_purchase_order` SET `warehouse_id`='2067122100000000001', `plant_id`='2067122000000000001', `carrier_id`='2067122300000000001', `driver_id`='2067122310000000001', `driver_name`='张师傅' WHERE `id`='2067121000000000003';
UPDATE `logistics_purchase_order` SET `warehouse_id`='2067122100000000003', `plant_id`='2067122000000000003' WHERE `id`='2067121000000000004';
UPDATE `logistics_purchase_order` SET `warehouse_id`='2067122100000000001', `plant_id`='2067122000000000001', `carrier_id`='2067122300000000001', `driver_id`='2067122310000000001', `driver_name`='张师傅' WHERE `id`='2067121000000000005';
UPDATE `logistics_purchase_order` SET `warehouse_id`='2067122100000000001' WHERE `id`='2067121000000000001';
UPDATE `logistics_purchase_order` SET `warehouse_id`='2067122100000000002' WHERE `id`='2067121000000000002';
