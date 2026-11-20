-- 物流：车型独立管理 + 承运商车辆表 + 司机绑定车辆

CREATE TABLE IF NOT EXISTS `logistics_truck_model` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `model_name` varchar(64) NOT NULL COMMENT '车型名称',
    `cargo_volume` varchar(32) DEFAULT NULL COMMENT '货箱容积',
    `load_capacity` varchar(32) DEFAULT NULL COMMENT '载重',
    `description` varchar(256) DEFAULT NULL COMMENT '适用说明',
    `sort_code` int DEFAULT 0,
    `status` varchar(16) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流车型';

CREATE TABLE IF NOT EXISTS `logistics_carrier_vehicle` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `carrier_id` varchar(20) NOT NULL COMMENT '承运商ID',
    `truck_model_id` varchar(20) DEFAULT NULL COMMENT '车型ID',
    `truck_plate` varchar(32) DEFAULT NULL COMMENT '车牌号',
    `truck_brand` varchar(64) DEFAULT NULL COMMENT '车辆品牌',
    `truck_condition` varchar(32) DEFAULT NULL COMMENT '车况',
    `truck_year` int DEFAULT NULL COMMENT '车辆年份',
    `remark` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_carrier_vehicle_carrier` (`carrier_id`),
    KEY `idx_carrier_vehicle_model` (`truck_model_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商车辆';

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_carrier_driver' AND COLUMN_NAME = 'vehicle_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_carrier_driver` ADD COLUMN `vehicle_id` varchar(20) DEFAULT NULL COMMENT ''绑定车辆ID'' AFTER `driver_license`', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 种子车型
INSERT IGNORE INTO `logistics_truck_model` VALUES
('2067122600000000001','-1','中型厢式货车','8-12m³','5t','适合桶装水中短途配送',1,'ENABLE','NOT_DELETE',NOW(),'1543837863788879871',NULL,NULL),
('2067122600000000002','-1','冷藏车','12-18m³','8t','适合长途及温控运输',2,'ENABLE','NOT_DELETE',NOW(),'1543837863788879871',NULL,NULL),
('2067122600000000003','-1','小型厢式货车','2-5m³','1.5t','适合城区瓶装水配送',3,'ENABLE','NOT_DELETE',NOW(),'1543837863788879871',NULL,NULL);

-- 将历史种子司机车辆字段迁移为车辆记录
INSERT IGNORE INTO `logistics_carrier_vehicle` VALUES
('2067122610000000001','-1','2067122300000000001','2067122600000000001','浙A·88888','福田欧马可','良好',2023,'常驻司机','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL),
('2067122610000000002','-1','2067122300000000002','2067122600000000002','苏A·55555','东风天锦','良好',2024,'长途运输','NOT_DELETE','2026-06-01 10:00:00','1543837863788879871',NULL,NULL);

UPDATE `logistics_carrier_driver` SET `vehicle_id` = '2067122610000000001' WHERE `id` = '2067122310000000001' AND (`vehicle_id` IS NULL OR `vehicle_id` = '');
UPDATE `logistics_carrier_driver` SET `vehicle_id` = '2067122610000000002' WHERE `id` = '2067122310000000002' AND (`vehicle_id` IS NULL OR `vehicle_id` = '');

-- 菜单：车型管理
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067121600000000008', '-1', '0', '车型管理', 'logisticsTruckModel', 'LogisticsTruckModel', 'MENU', '2067121500000000001', 'MENU', '/logistics/truckModel', 'logistics/truckModel/index', 'truck-outlined', NULL, 'YES', 'YES', 'YES', 8, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067120510000000010', '-1', '2067121600000000008', '车型新增', NULL, 'logisticsTruckModelAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000011', '-1', '2067121600000000008', '车型编辑', NULL, 'logisticsTruckModelEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067120510000000012', '-1', '2067121600000000008', '车型删除', NULL, 'logisticsTruckModelDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067121600000000016', '-1', '1570687866138206208', '2067121600000000008', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067121600000000008","buttonInfo":["2067120510000000010","2067120510000000011","2067120510000000012"]}');
