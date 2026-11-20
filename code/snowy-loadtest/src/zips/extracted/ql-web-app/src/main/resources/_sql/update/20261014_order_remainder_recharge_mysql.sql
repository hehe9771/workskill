-- 阶段代付尾款充值金单独记账，避免和阶段款已扣充值金混成一笔
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order';

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `remainder_recharge_credit_amount` decimal(18,2) NULL COMMENT ''尾款充值金'' AFTER `recharge_credit_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'remainder_recharge_credit_amount'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;
