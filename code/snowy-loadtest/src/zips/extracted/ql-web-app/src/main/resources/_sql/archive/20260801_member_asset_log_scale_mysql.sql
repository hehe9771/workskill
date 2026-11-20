-- 会员余额/积分流水扩容：热表索引与月归档元数据

CREATE TABLE IF NOT EXISTS `member_log_archive_meta` (
    `log_type` varchar(16) NOT NULL COMMENT 'BALANCE/POINTS',
    `archive_month` char(6) NOT NULL COMMENT 'yyyyMM',
    `table_name` varchar(64) NOT NULL,
    `last_id` varchar(20) NULL,
    `archived_rows` bigint NOT NULL DEFAULT 0,
    `status` varchar(16) NOT NULL DEFAULT 'PENDING',
    `error_message` varchar(1000) NULL,
    `start_time` datetime NULL,
    `finish_time` datetime NULL,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`log_type`, `archive_month`),
    UNIQUE KEY `uk_member_log_archive_table` (`table_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员资产流水月归档进度';

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_log' AND INDEX_NAME = 'idx_mbl_tenant_user_del_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_tenant_user_del_ctime_id` (`tenant_id`, `user_id`, `delete_flag`, `create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_log' AND INDEX_NAME = 'idx_mbl_tenant_del_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_tenant_del_ctime_id` (`tenant_id`, `delete_flag`, `create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_log' AND INDEX_NAME = 'idx_mbl_archive_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_archive_ctime_id` (`create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_points_log' AND INDEX_NAME = 'idx_mpl_tenant_user_del_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_points_log` ADD INDEX `idx_mpl_tenant_user_del_ctime_id` (`tenant_id`, `user_id`, `delete_flag`, `create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_points_log' AND INDEX_NAME = 'idx_mpl_tenant_del_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_points_log` ADD INDEX `idx_mpl_tenant_del_ctime_id` (`tenant_id`, `delete_flag`, `create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_points_log' AND INDEX_NAME = 'idx_mpl_archive_ctime_id');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_points_log` ADD INDEX `idx_mpl_archive_ctime_id` (`create_time`, `id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
