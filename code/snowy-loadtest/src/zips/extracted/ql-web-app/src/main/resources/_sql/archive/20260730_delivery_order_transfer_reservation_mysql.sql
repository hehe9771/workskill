-- 配送站订单库存预占与转单闭环
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_station_product_stock' AND COLUMN_NAME = 'reserved_qty');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `delivery_station_product_stock` ADD COLUMN `reserved_qty` int NOT NULL DEFAULT 0 COMMENT ''配送订单预占数量'' AFTER `stock_qty`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_local_order' AND COLUMN_NAME = 'transfer_count');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `delivery_local_order` ADD COLUMN `transfer_count` int NOT NULL DEFAULT 0 COMMENT ''转单次数'' AFTER `remark`, ADD COLUMN `last_transfer_time` datetime DEFAULT NULL COMMENT ''最近转单时间'' AFTER `transfer_count`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `delivery_order_stock_reservation` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `local_order_id` varchar(20) NOT NULL,
    `order_id` varchar(20) NOT NULL,
    `station_id` varchar(20) NOT NULL,
    `product_id` varchar(20) NOT NULL,
    `product_name` varchar(255) DEFAULT NULL,
    `reserved_qty` int NOT NULL,
    `status` varchar(16) NOT NULL DEFAULT 'RESERVED' COMMENT 'RESERVED/CONSUMED/RELEASED',
    `consume_time` datetime DEFAULT NULL,
    `release_time` datetime DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_delivery_reservation_order_product` (`order_id`, `product_id`),
    KEY `idx_delivery_reservation_local_order` (`local_order_id`),
    KEY `idx_delivery_reservation_station_status` (`station_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送订单库存预占明细';

CREATE TABLE IF NOT EXISTS `delivery_local_order_transfer` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `request_no` varchar(64) NOT NULL COMMENT '幂等请求号',
    `local_order_id` varchar(20) NOT NULL,
    `order_id` varchar(20) NOT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `from_station_id` varchar(20) NOT NULL,
    `from_station_name` varchar(128) DEFAULT NULL,
    `to_station_id` varchar(20) NOT NULL,
    `to_station_name` varchar(128) DEFAULT NULL,
    `transfer_source` varchar(16) NOT NULL COMMENT 'STATION/ADMIN',
    `operator_id` varchar(20) DEFAULT NULL,
    `operator_name` varchar(128) DEFAULT NULL,
    `transfer_reason` varchar(512) NOT NULL,
    `transfer_time` datetime NOT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_delivery_transfer_request` (`request_no`),
    KEY `idx_delivery_transfer_order` (`order_id`, `transfer_time`),
    KEY `idx_delivery_transfer_local_order` (`local_order_id`, `transfer_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送订单转单记录';

-- 上线前已存在的待派单/配送中订单必须立即进入预占，避免新订单抢占其库存。
INSERT INTO `delivery_order_stock_reservation`
(`id`, `tenant_id`, `local_order_id`, `order_id`, `station_id`, `product_id`, `product_name`,
 `reserved_qty`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT LEFT(SHA2(CONCAT(lo.order_id, ':', op.product_id), 256), 20),
       lo.tenant_id, lo.id, lo.order_id, lo.station_id, op.product_id, MAX(op.product_name),
       SUM(op.quantity), 'RESERVED', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM `delivery_local_order` lo
JOIN `shop_order_product` op ON op.order_id = lo.order_id AND op.delete_flag = 'NOT_DELETE'
WHERE lo.delivery_status IN ('10', '20')
  AND lo.delete_flag = 'NOT_DELETE'
GROUP BY lo.tenant_id, lo.id, lo.order_id, lo.station_id, op.product_id
ON DUPLICATE KEY UPDATE `local_order_id` = VALUES(`local_order_id`);

UPDATE `delivery_station_product_stock` stock
LEFT JOIN (
    SELECT station_id, product_id, SUM(reserved_qty) AS reserved_qty
    FROM `delivery_order_stock_reservation`
    WHERE status = 'RESERVED' AND delete_flag = 'NOT_DELETE'
    GROUP BY station_id, product_id
) occupied ON occupied.station_id = stock.station_id AND occupied.product_id = stock.product_id
SET stock.reserved_qty = COALESCE(occupied.reserved_qty, 0);

INSERT INTO `SYS_RELATION`
(`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300600000000001', '-1', '1570687866138206208', '/delivery/local/order/transfer',
       'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/transfer","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300600000000001');
INSERT INTO `SYS_RELATION`
(`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300600000000002', '-1', '1570687866138206208', '/delivery/local/order/transferCandidates',
       'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/transferCandidates","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300600000000002');
INSERT INTO `SYS_RELATION`
(`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300600000000003', '-1', '1570687866138206208', '/delivery/local/order/transferRecords',
       'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/local/order/transferRecords","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300600000000003');
INSERT INTO `SYS_RELATION`
(`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300600000000004', '-1', '1570687866138206208', '/order/manage/transferStation',
       'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/transferStation","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300600000000004');
