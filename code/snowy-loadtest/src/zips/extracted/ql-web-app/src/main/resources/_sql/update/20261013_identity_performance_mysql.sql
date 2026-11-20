-- 身份累计业绩：支付加、退款减，快照记在明细
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'performance_amount'),
    'SELECT 1',
    'ALTER TABLE `member_user_ext` ADD COLUMN `performance_amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT ''身份累计业绩'' AFTER `refund_credit_frozen`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_product_group' AND COLUMN_NAME = 'identity_stat'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_product_group` ADD COLUMN `identity_stat` char(1) NOT NULL DEFAULT ''N'' COMMENT ''是否计入身份业绩 Y/N'' AFTER `group_name`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `biz_identity_perf_event` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `refund_id` bigint NOT NULL DEFAULT 0 COMMENT '退款单ID，支付为0',
  `event_type` varchar(16) NOT NULL COMMENT 'PAY/REFUND',
  `event_time` datetime NOT NULL COMMENT '支付或退款完成时间',
  `status` varchar(16) NOT NULL COMMENT 'PENDING/WAITING/READY/QUEUED/DONE/DEAD',
  `payload_json` text COMMENT '已解析的快照消息',
  `next_retry_at` datetime DEFAULT NULL COMMENT 'WAITING 下次重试',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT 'QUEUED 释放次数',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_identity_perf_event` (`order_id`, `event_type`, `refund_id`),
  KEY `idx_identity_perf_event_status` (`status`, `next_retry_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份业绩待处理事件';

CREATE TABLE IF NOT EXISTS `biz_identity_perf_entry` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_product_id` bigint NOT NULL COMMENT '订单行ID',
  `event_type` varchar(16) NOT NULL COMMENT 'PAY/REFUND',
  `refund_id` bigint NOT NULL DEFAULT 0 COMMENT '退款单ID，支付为0',
  `performance_product_id` bigint NOT NULL COMMENT '计入时的业绩商品ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `group_id` bigint NOT NULL COMMENT '业绩商品组ID',
  `amount` decimal(18,2) NOT NULL COMMENT '本笔金额，始终为正',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_identity_perf_entry` (`order_product_id`, `event_type`, `refund_id`),
  KEY `idx_identity_perf_entry_order` (`order_id`, `event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份业绩计入明细';
