-- ============================================================
-- 体验首单：第 1 次现金支付 + 按角色入账
-- 日期：2026-08-25
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260825_first_experience_pay_lottery_mysql.sql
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

-- shop_product
CALL ql_add_column_if_missing('shop_product', 'first_pay_methods',
    "varchar(256) NULL COMMENT '首单现金通道逗号分隔' AFTER `first_alloc_rule_id`");
CALL ql_add_column_if_missing('shop_product', 'lottery_account_provider',
    "varchar(16) NULL COMMENT '服务商入账' AFTER `first_pay_methods`");
CALL ql_add_column_if_missing('shop_product', 'lottery_account_leader',
    "varchar(16) NULL COMMENT '盟主入账' AFTER `lottery_account_provider`");
CALL ql_add_column_if_missing('shop_product', 'lottery_account_member',
    "varchar(16) NULL COMMENT '普通用户入账' AFTER `lottery_account_leader`");

-- member_first_order_sign
CALL ql_add_column_if_missing('member_first_order_sign', 'matched_role',
    "varchar(16) NULL COMMENT 'PROVIDER/LEADER/MEMBER' AFTER `actual_account`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
