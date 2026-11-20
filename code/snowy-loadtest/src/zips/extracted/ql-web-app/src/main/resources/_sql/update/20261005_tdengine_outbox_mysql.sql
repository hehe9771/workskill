-- 涛思补写队列。写入失败留在这里重试，不在请求线程里直接打涛思。

CREATE TABLE IF NOT EXISTS `tdengine_outbox` (
    `id` bigint NOT NULL,
    `stable_name` varchar(64) NOT NULL,
    `child_table` varchar(64) NOT NULL,
    `source_table` varchar(64) NOT NULL,
    `source_id` bigint NOT NULL,
    `payload_json` json NOT NULL,
    `status` varchar(16) NOT NULL DEFAULT 'PENDING',
    `retry_count` int NOT NULL DEFAULT 0,
    `next_retry_time` datetime NULL,
    `last_error` varchar(1000) NULL,
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tdengine_outbox_source` (`source_table`, `source_id`),
    KEY `idx_tdengine_outbox_pending` (`status`, `next_retry_time`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='涛思写入补送队列';
