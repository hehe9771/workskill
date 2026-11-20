SET NAMES utf8mb4;

-- 管理员代充补充支付方式字段，用于平台对账支付方式构成（现金类）统计
-- MySQL 5.7-safe helper: alter only when the column is missing.
DROP PROCEDURE IF EXISTS `ql_add_recharge_pay_method_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_recharge_pay_method_if_missing`()
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_recharge_order'
          AND COLUMN_NAME = 'pay_method'
    ) THEN
        ALTER TABLE `finance_recharge_order`
            ADD COLUMN `pay_method` varchar(32) NULL DEFAULT NULL
            COMMENT '支付方式: WECHAT/ALIPAY/THIRD_PARTY/BANK/CASH/BALANCE'
            AFTER `pay_trade_no`;
    END IF;
END$$
DELIMITER ;

CALL `ql_add_recharge_pay_method_if_missing`();
DROP PROCEDURE IF EXISTS `ql_add_recharge_pay_method_if_missing`;
