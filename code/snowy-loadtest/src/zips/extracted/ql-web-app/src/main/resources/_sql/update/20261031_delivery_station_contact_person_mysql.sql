-- 配送站同步联系人。电话和省市区已有列。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'delivery_station';

SET @add_contact_person = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station` ADD COLUMN `contact_person` varchar(64) DEFAULT NULL COMMENT ''联系人'' AFTER `station_address`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'contact_person'
);
PREPARE stmt FROM @add_contact_person; EXECUTE stmt; DEALLOCATE PREPARE stmt;
