-- 会员余额转账异步字段（2026-07-18）
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'client_request_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `client_request_id` varchar(64) DEFAULT NULL COMMENT ''客户端幂等键'' AFTER `transfer_no`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'relation_type');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `relation_type` varchar(16) DEFAULT NULL COMMENT ''关系 DOWNLINE/UPLINE'' AFTER `to_role_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'retry_count');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `retry_count` int DEFAULT 0 COMMENT ''重试次数'' AFTER `status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'next_retry_at');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `next_retry_at` datetime DEFAULT NULL COMMENT ''下次重试时间'' AFTER `retry_count`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'fail_reason');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `fail_reason` varchar(256) DEFAULT NULL COMMENT ''失败原因'' AFTER `next_retry_at`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'process_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `process_time` datetime DEFAULT NULL COMMENT ''认领处理时间'' AFTER `fail_reason`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'finish_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `finish_time` datetime DEFAULT NULL COMMENT ''完成时间'' AFTER `process_time`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND INDEX_NAME = 'uk_client_request_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_transfer` ADD UNIQUE INDEX `uk_client_request_id` (`client_request_id`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND INDEX_NAME = 'idx_status_next_retry');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_transfer` ADD INDEX `idx_status_next_retry` (`status`, `next_retry_at`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
