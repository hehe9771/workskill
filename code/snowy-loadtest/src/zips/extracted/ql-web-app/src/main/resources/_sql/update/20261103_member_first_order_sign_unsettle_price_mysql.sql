-- 首单签到包补源库未抽金额
-- 日期：2026-11-03
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20261103_member_first_order_sign_unsettle_price_mysql.sql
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

CALL ql_add_column_if_missing('member_first_order_sign', 'unsettle_price',
    "decimal(12,2) NULL COMMENT '源库未抽金额 jjjshop_first_order.unsettle_price' AFTER `granted_balance`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
