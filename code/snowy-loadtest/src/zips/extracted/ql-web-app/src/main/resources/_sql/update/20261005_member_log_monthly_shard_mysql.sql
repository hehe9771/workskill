-- 会员资产流水按月物理分表。本脚本只建当月表和查询索引，不搬历史、不删除总表。
-- 当月以前的行由 MemberLogArchiveService 按 2000 行一批 INSERT IGNORE 再按主键删除。
-- 正式库搬迁需单独确认后再执行。

CREATE TABLE IF NOT EXISTS `member_log_archive_meta` (
    `log_type` varchar(16) NOT NULL COMMENT 'BALANCE/POINTS/SUBSIDY/REFUND_FUND/YUANBAO',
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

DROP PROCEDURE IF EXISTS `ql_prepare_asset_month_log`;
DELIMITER $$
CREATE PROCEDURE `ql_prepare_asset_month_log`(IN base_name VARCHAR(64), IN month_suffix CHAR(6))
BEGIN
    IF base_name NOT REGEXP '^(member_(balance|subsidy|refund_fund|points)_log|advertise_yuanbao_log)$'
        OR month_suffix NOT REGEXP '^[0-9]{6}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'illegal asset log table';
    END IF;

    SET @month_table = CONCAT(base_name, '_', month_suffix);
    SET @ddl = CONCAT('CREATE TABLE IF NOT EXISTS `', @month_table, '` LIKE `', base_name, '`');
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

    SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND INDEX_NAME = 'idx_user_ctime_id');
    IF @idx = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', @month_table, '` ADD INDEX `idx_user_ctime_id` (`user_id`, `create_time`, `id`)');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;

    SET @has_biz = (SELECT COUNT(*) FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND COLUMN_NAME = 'biz_id');
    SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND INDEX_NAME = 'idx_scene_biz_id');
    IF @has_biz > 0 AND @idx = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', @month_table, '` ADD INDEX `idx_scene_biz_id` (`scene`, `biz_id`)');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL `ql_prepare_asset_month_log`('member_balance_log', '202610');
CALL `ql_prepare_asset_month_log`('member_points_log', '202610');
CALL `ql_prepare_asset_month_log`('member_subsidy_log', '202610');
CALL `ql_prepare_asset_month_log`('member_refund_fund_log', '202610');
CALL `ql_prepare_asset_month_log`('advertise_yuanbao_log', '202610');

DROP PROCEDURE IF EXISTS `ql_prepare_asset_month_log`;
