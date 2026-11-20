-- MQ Outbox（RabbitMQ 最小接入）
-- 库名按环境执行；生产请在 ql-cloud-ent 执行
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `ql_mq_outbox` (
  `id`            varchar(20)  NOT NULL COMMENT '主键',
  `tenant_id`     varchar(20)  DEFAULT '-1' COMMENT '租户',
  `exchange`      varchar(128) NOT NULL COMMENT '交换机',
  `routing_key`   varchar(128) NOT NULL COMMENT '路由键',
  `user_id`       bigint       DEFAULT NULL COMMENT '分片用户，空表示旧数据',
  `payload`       text         NOT NULL COMMENT 'JSON载荷',
  `status`        varchar(20)  NOT NULL DEFAULT 'NEW' COMMENT 'NEW/SENT/FAILED/DEAD',
  `retry_count`   int          NOT NULL DEFAULT 0 COMMENT '投递重试次数',
  `next_retry_at` datetime     DEFAULT NULL COMMENT '下次投递时间',
  `sent_time`     datetime     DEFAULT NULL COMMENT '成功投递时间',
  `last_error`    varchar(512) DEFAULT NULL COMMENT '最后错误',
  `create_time`   datetime     DEFAULT NULL,
  `update_time`   datetime     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_outbox_poll` (`status`, `next_retry_at`),
  KEY `idx_outbox_shard` (`status`, `user_id`, `next_retry_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MQ Outbox';
