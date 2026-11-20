-- 配送站挂靠仓储变更：原仓审 → 新仓审
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `delivery_station_warehouse_change` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `station_id` bigint NOT NULL COMMENT '配送站ID',
    `station_name` varchar(100) DEFAULT NULL COMMENT '申请时站点名称快照',
    `original_warehouse_id` bigint NOT NULL COMMENT '原仓储ID',
    `original_warehouse_name` varchar(100) DEFAULT NULL COMMENT '原仓储名称快照',
    `target_warehouse_id` bigint NOT NULL COMMENT '目标仓储ID',
    `target_warehouse_name` varchar(100) DEFAULT NULL COMMENT '目标仓储名称快照',
    `apply_reason` varchar(500) NOT NULL COMMENT '申请原因',
    `apply_user_id` bigint DEFAULT NULL COMMENT '申请人',
    `status` varchar(32) NOT NULL COMMENT 'PENDING_ORIGIN/PENDING_TARGET/APPROVED/REJECTED',
    `origin_audit_user_id` bigint DEFAULT NULL COMMENT '原仓储审核人',
    `origin_audit_time` datetime DEFAULT NULL COMMENT '原仓储审核时间',
    `origin_audit_remark` varchar(500) DEFAULT NULL COMMENT '原仓储审核备注',
    `target_audit_user_id` bigint DEFAULT NULL COMMENT '新仓储审核人',
    `target_audit_time` datetime DEFAULT NULL COMMENT '新仓储审核时间',
    `target_audit_remark` varchar(500) DEFAULT NULL COMMENT '新仓储审核备注',
    `pending_station_id` bigint GENERATED ALWAYS AS (
        CASE WHEN `status` IN ('PENDING_ORIGIN','PENDING_TARGET') THEN `station_id` ELSE NULL END
    ) STORED COMMENT '待审站点，终态为NULL',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pending_station` (`pending_station_id`),
    KEY `idx_origin_status` (`original_warehouse_id`, `status`),
    KEY `idx_target_status` (`target_warehouse_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='配送站挂靠仓储变更';
