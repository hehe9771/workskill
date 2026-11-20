-- 业务优惠金额 + 是否分佣
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS `ql_biz_role_discount_alloc_20260822`;
DELIMITER $$
CREATE PROCEDURE `ql_biz_role_discount_alloc_20260822`()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'discount_amount'
    ) THEN
        ALTER TABLE `biz_role`
            ADD COLUMN `discount_amount` decimal(12,2) DEFAULT 0.00 COMMENT '优惠金额' AFTER `received_amount`;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'alloc_enabled'
    ) THEN
        ALTER TABLE `biz_role`
            ADD COLUMN `alloc_enabled` varchar(8) DEFAULT 'Y' COMMENT '是否分佣 Y/N' AFTER `alloc_confirmed`;
    END IF;

    ALTER TABLE `biz_role` ALTER COLUMN `alloc_enabled` SET DEFAULT 'N';
END$$
DELIMITER ;

CALL `ql_biz_role_discount_alloc_20260822`();
DROP PROCEDURE IF EXISTS `ql_biz_role_discount_alloc_20260822`;
