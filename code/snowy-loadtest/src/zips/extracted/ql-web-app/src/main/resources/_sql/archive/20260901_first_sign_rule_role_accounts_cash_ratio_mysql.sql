-- ============================================================
-- 体验签到规则按次入账账户 + 体验单现金支付比例
-- 日期：2026-09-01
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260901_first_sign_rule_role_accounts_cash_ratio_mysql.sql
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

CALL ql_add_column_if_missing('shop_product', 'first_cash_pay_ratio',
    "int NULL COMMENT '体验单现金支付比例% 0-100' AFTER `first_pay_methods`");

CALL ql_add_column_if_missing('shop_product_first_sign_rule', 'lottery_account_provider',
    "varchar(16) NULL COMMENT '服务商入账 BALANCE/SUBSIDY/COMMISSION' AFTER `lottery_account`");
CALL ql_add_column_if_missing('shop_product_first_sign_rule', 'lottery_account_leader',
    "varchar(16) NULL COMMENT '盟主入账 BALANCE/SUBSIDY/COMMISSION' AFTER `lottery_account_provider`");
CALL ql_add_column_if_missing('shop_product_first_sign_rule', 'lottery_account_member',
    "varchar(16) NULL COMMENT '普通用户入账 BALANCE/SUBSIDY' AFTER `lottery_account_leader`");

-- 已有商品：按角色入账从商品级回填到每条体验规则
UPDATE `shop_product_first_sign_rule` r
INNER JOIN `shop_product` p ON p.id = r.product_id
SET
    r.lottery_account_provider = IFNULL(NULLIF(r.lottery_account_provider, ''), IFNULL(p.lottery_account_provider, 'COMMISSION')),
    r.lottery_account_leader = IFNULL(NULLIF(r.lottery_account_leader, ''), IFNULL(p.lottery_account_leader, 'COMMISSION')),
    r.lottery_account_member = IFNULL(NULLIF(r.lottery_account_member, ''),
        IF(p.lottery_account_member IN ('BALANCE', 'SUBSIDY'), p.lottery_account_member, 'BALANCE'));

-- 已开首单体验且未配置现金比例：沿用「首单全额现金」
UPDATE `shop_product`
SET first_cash_pay_ratio = 100
WHERE first_experience_enabled = 'Y'
  AND first_cash_pay_ratio IS NULL;

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
