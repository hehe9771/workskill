-- 订单收货地址快照记下坐标，拓客领取按它和领取地址算距离。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_address';
SET @add_lat = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_address` ADD COLUMN `latitude` decimal(10,6) DEFAULT NULL COMMENT ''纬度，GCJ-02'' AFTER `detail_address`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'latitude'
);
PREPARE stmt FROM @add_lat; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_lng = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_address` ADD COLUMN `longitude` decimal(10,6) DEFAULT NULL COMMENT ''经度，GCJ-02'' AFTER `latitude`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'longitude'
);
PREPARE stmt FROM @add_lng; EXECUTE stmt; DEALLOCATE PREPARE stmt;
