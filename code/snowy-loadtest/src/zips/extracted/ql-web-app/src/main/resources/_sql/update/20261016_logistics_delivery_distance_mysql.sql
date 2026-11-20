-- 全公司共用的三段配送距离，放在阈值配置同一行。未配置时业务按 50 公里。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'logistics_unit_order_allowance';

SET @add_warehouse = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_unit_order_allowance` ADD COLUMN `warehouse_delivery_km` decimal(10,2) NOT NULL DEFAULT 50.00 COMMENT ''仓储中心配送距离（公里）'' AFTER `delivery_timeout_minutes`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'warehouse_delivery_km'
);
PREPARE stmt FROM @add_warehouse; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_select = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_unit_order_allowance` ADD COLUMN `station_select_warehouse_km` decimal(10,2) NOT NULL DEFAULT 50.00 COMMENT ''配送站选择仓储中心距离（公里）'' AFTER `warehouse_delivery_km`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'station_select_warehouse_km'
);
PREPARE stmt FROM @add_select; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_station = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_unit_order_allowance` ADD COLUMN `station_delivery_km` decimal(10,2) NOT NULL DEFAULT 50.00 COMMENT ''配送站配送距离（公里）'' AFTER `station_select_warehouse_km`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'station_delivery_km'
);
PREPARE stmt FROM @add_station; EXECUTE stmt; DEALLOCATE PREPARE stmt;
