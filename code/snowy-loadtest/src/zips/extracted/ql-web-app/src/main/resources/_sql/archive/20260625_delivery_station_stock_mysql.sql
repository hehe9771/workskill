-- ============================================================
-- 配送站：库存显示开关 + 站点单品库存表
-- ============================================================

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_station' AND COLUMN_NAME = 'stock_show_flag');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `delivery_station` ADD COLUMN `stock_show_flag` varchar(8) DEFAULT ''N'' COMMENT ''小程序库存显示 Y/N'' AFTER `delivery_fee_switch`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `delivery_station_product_stock` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `station_id` varchar(20) NOT NULL COMMENT '配送站ID',
    `product_id` varchar(20) DEFAULT NULL COMMENT '商品ID',
    `product_name` varchar(256) NOT NULL COMMENT '商品名称',
    `product_code` varchar(64) DEFAULT NULL COMMENT '商品编码',
    `product_unit` varchar(16) DEFAULT '桶' COMMENT '单位',
    `conversion_factor` decimal(10,2) DEFAULT NULL COMMENT '转换系数',
    `product_weight` decimal(10,2) DEFAULT NULL COMMENT '产品重量Kg',
    `total_write_off` int DEFAULT 0 COMMENT '总核销数',
    `replenished_qty` int DEFAULT 0 COMMENT '已补货数量',
    `apply_qty` int DEFAULT 0 COMMENT '申请中数量',
    `pending_replenish_qty` int DEFAULT 0 COMMENT '待补货数量',
    `stock_qty` int DEFAULT 0 COMMENT '当前库存',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_station_product_stock_station` (`station_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站单品库存';

INSERT INTO `delivery_station_product_stock`
(`id`, `tenant_id`, `station_id`, `product_id`, `product_name`, `product_code`, `product_unit`, `conversion_factor`, `product_weight`, `total_write_off`, `replenished_qty`, `apply_qty`, `pending_replenish_qty`, `stock_qty`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100400000000001', '-1', '2067100300000000001', '1001', '【套餐一】溪盟山泉 15L/桶*2', '456465465645', '桶', 0.50, 15.30, 1001, 104025, 169, 103193, 1001, 'NOT_DELETE', '2026-06-23 14:55:24', '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_station_product_stock` WHERE `id` = '2067100400000000001');

INSERT INTO `SYS_RELATION`
SELECT '2067100600000000307', '-1', '1570687866138206208', '/delivery/station/batchSetDeliveryFeeSwitch', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/delivery/station/batchSetDeliveryFeeSwitch","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067100600000000307');

INSERT INTO `SYS_RELATION`
SELECT '2067100600000000308', '-1', '1570687866138206208', '/delivery/station/productStock/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/delivery/station/productStock/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067100600000000308');

INSERT INTO `SYS_RELATION`
SELECT '2067100600000000309', '-1', '1570687866138206208', '/delivery/station/productStock/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/delivery/station/productStock/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067100600000000309');

INSERT INTO `SYS_RELATION`
SELECT '2067100600000000310', '-1', '1570687866138206208', '/delivery/station/productStock/edit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/delivery/station/productStock/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067100600000000310');

INSERT INTO `SYS_RELATION`
SELECT '2067100600000000311', '-1', '1570687866138206208', '/delivery/station/verifyStats', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/delivery/station/verifyStats","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067100600000000311');
