-- 超出库存仍可下单：仓储中心、配送站各一套，按销售单位桶/件区分。全公司共用。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `logistics_unit_order_allowance` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `warehouse_barrel_qty` int NOT NULL DEFAULT 0 COMMENT '仓储中心桶装可超出数量',
  `warehouse_piece_qty` int NOT NULL DEFAULT 0 COMMENT '仓储中心件装可超出数量',
  `station_barrel_qty` int NOT NULL DEFAULT 0 COMMENT '配送站桶装可超出数量',
  `station_piece_qty` int NOT NULL DEFAULT 0 COMMENT '配送站件装可超出数量',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='桶件超出库存可下单阈值';
