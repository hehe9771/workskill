-- 3.0 回切 2.0 的 ID 对照。不要写入 migration_id_map，迁移脚本会按批次或实体删除那张表。
-- 本表先建空表。某个实体迁移提交之后，再把该实体从 migration_id_map 抄一份过来，之后只维护本表。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `ql_legacy_id_map` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL COMMENT '3.0 租户',
  `legacy_app_id` int NOT NULL COMMENT '2.0 app_id',
  `entity` varchar(32) NOT NULL COMMENT 'user/region/product/sku/user_address/delivery_station/water_factory/order',
  `ql_id` varchar(64) NOT NULL COMMENT '3.0 主键',
  `legacy_id` varchar(64) NOT NULL COMMENT '2.0 主键或业务号',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ql_legacy_id_ql` (`tenant_id`, `legacy_app_id`, `entity`, `ql_id`),
  UNIQUE KEY `uk_ql_legacy_id_legacy` (`tenant_id`, `legacy_app_id`, `entity`, `legacy_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='3.0 与 2.0 回切 ID 对照';
