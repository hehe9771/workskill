-- 订金对赌业绩来源，同一对赌同一来源只记一次。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `biz_deposit_bet_perf` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `bet_id` bigint NOT NULL COMMENT '对赌ID',
  `source_type` varchar(32) NOT NULL COMMENT 'MALL_ORDER/BIZ_ROLE',
  `source_id` bigint NOT NULL COMMENT '订单ID或角色ID',
  `amount` decimal(18,2) NOT NULL COMMENT '计入金额',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bet_perf_source` (`bet_id`, `source_type`, `source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订金对赌业绩来源';
