-- 地址上楼信息；先执行本脚本，再部署后端。历史数据保持 NULL。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `member_user_address` ADD COLUMN `access_type` varchar(16) DEFAULT NULL COMMENT ''上楼方式 ELEVATOR电梯/STAIRS楼梯''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_address' AND COLUMN_NAME = 'access_type');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `member_user_address` ADD COLUMN `floor_no` int DEFAULT NULL COMMENT ''楼梯所在楼层，从1开始''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_address' AND COLUMN_NAME = 'floor_no');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `shop_order_address` ADD COLUMN `access_type` varchar(16) DEFAULT NULL COMMENT ''上楼方式 ELEVATOR电梯/STAIRS楼梯''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_address' AND COLUMN_NAME = 'access_type');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `shop_order_address` ADD COLUMN `floor_no` int DEFAULT NULL COMMENT ''楼梯所在楼层，从1开始''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_address' AND COLUMN_NAME = 'floor_no');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `delivery_local_order` ADD COLUMN `access_type` varchar(16) DEFAULT NULL COMMENT ''上楼方式 ELEVATOR电梯/STAIRS楼梯''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_local_order' AND COLUMN_NAME = 'access_type');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @access_ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `delivery_local_order` ADD COLUMN `floor_no` int DEFAULT NULL COMMENT ''楼梯所在楼层，从1开始''', 'SELECT 1')
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_local_order' AND COLUMN_NAME = 'floor_no');
PREPARE stmt FROM @access_ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
