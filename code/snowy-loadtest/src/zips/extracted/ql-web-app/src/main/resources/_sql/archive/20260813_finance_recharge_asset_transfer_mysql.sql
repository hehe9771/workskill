-- 财务用户充值 · 多资产增减：充值单 pay_method/direction，流水 pay_method
-- mysql ... ql-cloud-ent < 20260813_finance_recharge_asset_transfer_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- finance_recharge_order.pay_method
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_recharge_order' AND COLUMN_NAME = 'pay_method');
SET @sql = IF(@col = 0,
  'ALTER TABLE `finance_recharge_order` ADD COLUMN `pay_method` varchar(32) NULL COMMENT ''PAY_METHOD'' AFTER `order_no`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_recharge_order' AND COLUMN_NAME = 'direction');
SET @sql = IF(@col = 0,
  'ALTER TABLE `finance_recharge_order` ADD COLUMN `direction` varchar(16) NULL COMMENT ''INCREASE/DECREASE'' AFTER `pay_method`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- member_points_log.pay_method
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_points_log' AND COLUMN_NAME = 'pay_method');
SET @sql = IF(@col = 0,
  'ALTER TABLE `member_points_log` ADD COLUMN `pay_method` varchar(32) NULL COMMENT ''PAY_METHOD'' AFTER `remark`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- member_voucher_log.pay_method
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_voucher_log' AND COLUMN_NAME = 'pay_method');
SET @sql = IF(@col = 0,
  'ALTER TABLE `member_voucher_log` ADD COLUMN `pay_method` varchar(32) NULL COMMENT ''PAY_METHOD'' AFTER `remark`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- member_refund_fund_log.pay_method
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_refund_fund_log' AND COLUMN_NAME = 'pay_method');
SET @sql = IF(@col = 0,
  'ALTER TABLE `member_refund_fund_log` ADD COLUMN `pay_method` varchar(32) NULL COMMENT ''PAY_METHOD'' AFTER `remark`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
