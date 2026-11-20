-- ============================================================
-- member_subsidy_log.refund_id 非空唯一：退款回补并发幂等
-- 日期：2026-08-20
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260820_member_subsidy_log_refund_uk_mysql.sql
--
-- MySQL UNIQUE 允许多个 NULL，抽奖发放 / 支付扣款的 refund_id 为空不受影响。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

DROP PROCEDURE IF EXISTS `ql_add_unique_index_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_unique_index_if_missing`(
    IN p_table VARCHAR(64),
    IN p_index VARCHAR(64),
    IN p_columns TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND INDEX_NAME = p_index
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD UNIQUE INDEX `', p_index, '` (', p_columns, ')');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_unique_index_if_missing('member_subsidy_log', 'uk_msl_refund_id', '`refund_id`');

DROP PROCEDURE IF EXISTS `ql_add_unique_index_if_missing`;
