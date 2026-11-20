-- 分配规则修改记录
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `biz_allocation_change_log` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `biz_type` varchar(32) NOT NULL COMMENT 'ORDER_RULE/BIZ_RULE',
  `biz_id` bigint NOT NULL COMMENT '业务ID',
  `action_type` varchar(32) NOT NULL COMMENT '动作',
  `action_desc` varchar(500) DEFAULT NULL COMMENT '标题',
  `remark` varchar(1000) DEFAULT NULL COMMENT '人话改动',
  `operator_id` varchar(20) DEFAULT NULL,
  `operator_name` varchar(128) DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_biz_type_id_time` (`biz_type`, `biz_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分配规则修改记录';
