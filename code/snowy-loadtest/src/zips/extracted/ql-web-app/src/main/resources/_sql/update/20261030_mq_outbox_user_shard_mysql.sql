-- 发件箱记下买家，补偿按用户槽位捞取。空 user_id 是旧数据。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @add_user = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `ql_mq_outbox` ADD COLUMN `user_id` bigint DEFAULT NULL COMMENT ''分片用户，空表示旧数据'' AFTER `routing_key`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ql_mq_outbox' AND COLUMN_NAME = 'user_id'
);
PREPARE stmt FROM @add_user; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_idx = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `ql_mq_outbox` ADD INDEX `idx_outbox_shard` (`status`, `user_id`, `next_retry_at`)',
        'SELECT 1')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ql_mq_outbox' AND INDEX_NAME = 'idx_outbox_shard'
);
PREPARE stmt FROM @add_idx; EXECUTE stmt; DEALLOCATE PREPARE stmt;
