-- ============================================================
-- biz_role_payment 增加 pay_scene（区域代理订金等场景标识）
-- 日期：2026-08-07
-- mysql --host=127.0.0.1 --port=3306 --user=root --password=123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260807_biz_role_payment_pay_scene_mysql.sql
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

CALL ql_add_column_if_missing('biz_role_payment', 'pay_scene',
    "varchar(32) NULL COMMENT '支付场景: agent_deposit/...' AFTER `pay_amount`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
