-- ============================================================
-- 商品签到规则每日签到次数 + 签到包快照
-- 日期：2026-08-27
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260827_daily_sign_times_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_column_if_missing('shop_product_first_sign_rule', 'daily_sign_times',
    "int NOT NULL DEFAULT 1 COMMENT '每日签到次数' AFTER `sign_times`");
CALL ql_add_column_if_missing('member_first_order_sign', 'daily_sign_times_snapshot',
    "int NULL COMMENT '每日签到次数快照，空则用全局日限' AFTER `sign_times_snapshot`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
