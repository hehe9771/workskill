-- 3.0 订单回切队列。按订单排队，停写仍看 ql_legacy_fund_user_gate。
-- 不执行。消费者保持关闭。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `ql_legacy_order_seq` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `order_id` bigint NOT NULL COMMENT '3.0 订单',
  `next_seq` int NOT NULL DEFAULT 1 COMMENT '下一条订单回切序号',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_legacy_order_seq` (`tenant_id`, `order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单回切序号';

CREATE TABLE IF NOT EXISTS `ql_legacy_order_push` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `order_id` bigint NOT NULL COMMENT '3.0 订单',
  `user_id` bigint NOT NULL COMMENT '3.0 买家',
  `legacy_user_id` int NOT NULL COMMENT '2.0 用户号，即 CLIENT_USER.CID',
  `api_code` varchar(40) NOT NULL,
  `biz_key` varchar(64) NOT NULL,
  `request_no` varchar(64) NOT NULL,
  `seq_no` int NOT NULL,
  `status` varchar(16) NOT NULL COMMENT 'QUEUED/HELD/SENDING/RETRY/SUCCESS/PAUSED',
  `attempt_count` int NOT NULL DEFAULT 0,
  `request_body` mediumtext NOT NULL COMMENT '不含 requestNo。订单字段与 requestNo 平铺，不套 data',
  `business_record_id` varchar(64) DEFAULT NULL COMMENT '2.0 订单号',
  `last_err_code` int DEFAULT NULL,
  `last_error` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_legacy_order_push_request` (`tenant_id`, `request_no`),
  UNIQUE KEY `uk_legacy_order_push_seq` (`tenant_id`, `order_id`, `seq_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单回切推送';
