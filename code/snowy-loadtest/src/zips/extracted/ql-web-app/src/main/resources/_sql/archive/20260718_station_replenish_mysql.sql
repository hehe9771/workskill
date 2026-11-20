-- 配送站补货单（2026-07-18）
CREATE TABLE IF NOT EXISTS `logistics_station_replenish` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `replenish_no` varchar(64) DEFAULT NULL COMMENT '补货单号',
  `warehouse_id` varchar(20) NOT NULL COMMENT '仓储中心ID',
  `station_id` varchar(20) NOT NULL COMMENT '配送站ID',
  `station_name` varchar(128) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SHIPPED/COMPLETED/CANCELLED',
  `address_name` varchar(128) DEFAULT NULL,
  `address_detail` varchar(256) DEFAULT NULL,
  `address_contact` varchar(64) DEFAULT NULL,
  `address_phone` varchar(32) DEFAULT NULL,
  `remark` varchar(512) DEFAULT NULL,
  `ship_time` datetime DEFAULT NULL,
  `finish_time` datetime DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_wh_status` (`warehouse_id`, `status`),
  KEY `idx_station` (`station_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站补货单';

CREATE TABLE IF NOT EXISTS `logistics_station_replenish_item` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `replenish_id` varchar(20) NOT NULL,
  `product_id` varchar(20) DEFAULT NULL,
  `product_name` varchar(128) DEFAULT NULL,
  `quantity` int NOT NULL DEFAULT 0,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_replenish` (`replenish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站补货明细';
