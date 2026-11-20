-- Warehouse inventory uniqueness hotfix
-- Keep the greatest existing ID per warehouse/product and merge its inventory quantities.
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

START TRANSACTION;

CREATE TEMPORARY TABLE `tmp_warehouse_inventory_dedup` AS
SELECT
    `warehouse_id`,
    `product_id`,
    MAX(`id`) AS `keep_id`,
    SUM(COALESCE(`quantity`, 0)) AS `quantity`,
    SUM(COALESCE(`cloud_quantity`, 0)) AS `cloud_quantity`
FROM `logistics_warehouse_inventory`
GROUP BY `warehouse_id`, `product_id`
HAVING COUNT(*) > 1;

UPDATE `logistics_warehouse_inventory` inventory
INNER JOIN `tmp_warehouse_inventory_dedup` dedup ON inventory.`id` = dedup.`keep_id`
SET inventory.`quantity` = dedup.`quantity`,
    inventory.`cloud_quantity` = dedup.`cloud_quantity`;

DELETE inventory
FROM `logistics_warehouse_inventory` inventory
INNER JOIN `tmp_warehouse_inventory_dedup` dedup
    ON inventory.`warehouse_id` = dedup.`warehouse_id`
    AND inventory.`product_id` <=> dedup.`product_id`
    AND inventory.`id` <> dedup.`keep_id`;

DROP TEMPORARY TABLE `tmp_warehouse_inventory_dedup`;

COMMIT;

-- MySQL has no ADD UNIQUE KEY IF NOT EXISTS, so use information_schema for idempotency.
SET @db := DATABASE();
SET @sql := (
    SELECT IF(
        EXISTS(
            SELECT 1
            FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db
              AND TABLE_NAME = 'logistics_warehouse_inventory'
              AND INDEX_NAME = 'uk_warehouse_product'
        ),
        'SELECT 1',
        'ALTER TABLE `logistics_warehouse_inventory` ADD UNIQUE KEY `uk_warehouse_product` (`warehouse_id`, `product_id`)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
