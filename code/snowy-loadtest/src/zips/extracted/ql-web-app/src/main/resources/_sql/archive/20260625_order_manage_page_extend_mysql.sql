-- ============================================================
-- 订单管理页：扩展 shop_order 查询/展示字段
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'pay_type');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `pay_type` varchar(16) DEFAULT NULL COMMENT ''支付方式10余额20微信30支付宝'' AFTER `pay_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'order_source');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `order_source` varchar(16) DEFAULT ''10'' COMMENT ''10普通20积分'' AFTER `pay_type`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'parent_order_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `parent_order_id` varchar(20) DEFAULT NULL COMMENT ''转赠父订单ID'' AFTER `order_source`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'third_party_no');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `third_party_no` varchar(64) DEFAULT NULL COMMENT ''第三方单号'' AFTER `parent_order_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'transaction_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `transaction_id` varchar(64) DEFAULT NULL COMMENT ''支付交易号'' AFTER `third_party_no`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'is_experience');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `is_experience` char(1) DEFAULT ''N'' COMMENT ''是否体验单Y/N'' AFTER `transaction_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'is_deposit');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `is_deposit` char(1) DEFAULT ''N'' COMMENT ''是否订金产品Y/N'' AFTER `is_experience`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'is_pickup');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `is_pickup` char(1) DEFAULT ''N'' COMMENT ''是否领取订单Y/N'' AFTER `is_deposit`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'supplier_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `supplier_id` varchar(20) DEFAULT NULL COMMENT ''供应商ID'' AFTER `is_pickup`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'supplier_name');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `supplier_name` varchar(128) DEFAULT NULL COMMENT ''供应商名称快照'' AFTER `supplier_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'station_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `station_id` varchar(20) DEFAULT NULL COMMENT ''配送站ID'' AFTER `supplier_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'station_name');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `station_name` varchar(128) DEFAULT NULL COMMENT ''配送站名称快照'' AFTER `station_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'service_center_name');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `service_center_name` varchar(128) DEFAULT NULL COMMENT ''服务中心名称'' AFTER `station_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'cash_amount');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `cash_amount` decimal(12,2) DEFAULT 0 COMMENT ''现金支付金额'' AFTER `pay_amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
