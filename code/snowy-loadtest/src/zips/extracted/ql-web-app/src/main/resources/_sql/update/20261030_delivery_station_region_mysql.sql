-- 配送站基本资料拆出省市区。station_address 继续存完整地址，详细地址由接口拆出返回。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'delivery_station';

SET @add_province = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station` ADD COLUMN `province` varchar(32) DEFAULT NULL COMMENT ''省'' AFTER `station_address`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'province'
);
PREPARE stmt FROM @add_province; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_city = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station` ADD COLUMN `city` varchar(32) DEFAULT NULL COMMENT ''市'' AFTER `province`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'city'
);
PREPARE stmt FROM @add_city; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_district = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station` ADD COLUMN `district` varchar(32) DEFAULT NULL COMMENT ''区'' AFTER `city`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'district'
);
PREPARE stmt FROM @add_district; EXECUTE stmt; DEALLOCATE PREPARE stmt;
