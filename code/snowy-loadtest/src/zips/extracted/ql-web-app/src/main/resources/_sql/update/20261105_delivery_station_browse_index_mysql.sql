-- 选站浏览按城市过滤，转单和库存批量查询按站、商品收窄。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @add_station_city = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station` ADD INDEX `idx_delivery_station_city` (`status`, `apply_status`, `city`, `sort_code`)',
        'SELECT 1')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_station' AND INDEX_NAME = 'idx_delivery_station_city'
);
PREPARE stmt FROM @add_station_city; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_stock_product = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_station_product_stock` ADD INDEX `idx_station_product` (`station_id`, `product_id`)',
        'SELECT 1')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_station_product_stock' AND INDEX_NAME = 'idx_station_product'
);
PREPARE stmt FROM @add_stock_product; EXECUTE stmt; DEALLOCATE PREPARE stmt;
