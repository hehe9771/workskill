-- 支付路由手续费率 + 订单手续费快照
-- mysql ... < 20260812_pay_route_fee_rate_mysql.sql

USE `ql-cloud-ent`;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PAY_ROUTE_RULE' AND COLUMN_NAME = 'FEE_RATE');
SET @sql = IF(@col = 0,
    'ALTER TABLE `PAY_ROUTE_RULE` ADD COLUMN `FEE_RATE` decimal(10,4) NOT NULL DEFAULT 0.0000 COMMENT ''手续费率(百分数，如0.6表示0.6%)'' AFTER `PRIORITY`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PAY_ORDER' AND COLUMN_NAME = 'FEE_RATE');
SET @sql = IF(@col = 0,
    'ALTER TABLE `PAY_ORDER` ADD COLUMN `FEE_RATE` decimal(10,4) NULL DEFAULT NULL COMMENT ''路由匹配时快照的手续费率(百分数)'' AFTER `CHANNEL_CODE`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'pay_fee_rate');
SET @sql = IF(@col = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `pay_fee_rate` decimal(10,4) NULL DEFAULT NULL COMMENT ''支付手续费率快照(百分数)'' AFTER `pay_amount`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'pay_fee');
SET @sql = IF(@col = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `pay_fee` decimal(12,2) NULL DEFAULT NULL COMMENT ''支付手续费快照(元)'' AFTER `pay_fee_rate`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
