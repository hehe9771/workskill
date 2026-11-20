-- 订单阶段代付：shop_order 阶段款/尾款字段
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order';

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `stage_pay_status` varchar(16) NULL COMMENT ''NONE/STAGE_PAID/COMPLETE'' AFTER `proxy_pay_token`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_pay_status'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `stage_amount` decimal(18,2) NULL COMMENT ''阶段款'' AFTER `stage_pay_status`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_amount'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `remainder_amount` decimal(18,2) NULL COMMENT ''尾款'' AFTER `stage_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'remainder_amount'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `stage_paid_time` datetime NULL COMMENT ''阶段款支付时间'' AFTER `remainder_amount`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_paid_time'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order` ADD COLUMN `stage_pay_token` varchar(64) NULL COMMENT ''尾款分享token'' AFTER `stage_paid_time`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'stage_pay_token'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND INDEX_NAME = 'uk_shop_order_stage_pay_token'
);
SET @sql = IF(@idx = 0,
    'CREATE UNIQUE INDEX `uk_shop_order_stage_pay_token` ON `shop_order` (`stage_pay_token`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
