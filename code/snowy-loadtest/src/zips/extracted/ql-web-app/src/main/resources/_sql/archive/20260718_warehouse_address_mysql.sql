-- 仓储收货地址（2026-07-18）
CREATE TABLE IF NOT EXISTS `logistics_warehouse_address` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `warehouse_id` varchar(20) NOT NULL,
  `name` varchar(128) NOT NULL COMMENT '地址名称',
  `address` varchar(256) NOT NULL COMMENT '详细地址',
  `contact` varchar(64) DEFAULT NULL,
  `phone` varchar(32) DEFAULT NULL,
  `is_default` varchar(8) DEFAULT 'N' COMMENT 'Y/N',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_warehouse` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓储收货地址';
