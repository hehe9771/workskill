-- 收货地址保存地图坐标，选配送站时按距离筛选。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'member_user_address';
SET @add_lat = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `member_user_address` ADD COLUMN `latitude` decimal(10,6) DEFAULT NULL COMMENT ''纬度，GCJ-02'' AFTER `detail_address`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'latitude'
);
PREPARE stmt FROM @add_lat; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_lng = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `member_user_address` ADD COLUMN `longitude` decimal(10,6) DEFAULT NULL COMMENT ''经度，GCJ-02'' AFTER `latitude`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'longitude'
);
PREPARE stmt FROM @add_lng; EXECUTE stmt; DEALLOCATE PREPARE stmt;
