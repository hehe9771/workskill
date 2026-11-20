-- 补贴券、复购券下单冻结。支付成功前占用冻结额，不写消费流水。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @add_voucher_frozen = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `member_user_ext` ADD COLUMN `voucher_frozen` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''复购券在途冻结'' AFTER `voucher_balance`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'voucher_frozen'
);
PREPARE stmt FROM @add_voucher_frozen; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_subsidy_frozen = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `member_user_ext` ADD COLUMN `subsidy_frozen` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''补贴券在途冻结'' AFTER `subsidy_balance`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'subsidy_frozen'
);
PREPARE stmt FROM @add_subsidy_frozen; EXECUTE stmt; DEALLOCATE PREPARE stmt;
