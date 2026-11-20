-- Role portal warehouse concurrency hardening (MySQL 8+).
-- Run this migration against the intended application schema; it intentionally has no USE statement.
SET NAMES utf8mb4;

-- Merge duplicate station/product inventory rows before enforcing the business dimension.
START TRANSACTION;

DROP TEMPORARY TABLE IF EXISTS `tmp_station_inventory_dedup`;
CREATE TEMPORARY TABLE `tmp_station_inventory_dedup` AS
SELECT
    `station_id`,
    `product_id`,
    COALESCE(
        MAX(CASE WHEN `delete_flag` = 'NOT_DELETE' THEN `id` END),
        MAX(`id`)
    ) AS `keep_id`,
    SUM(CASE WHEN `delete_flag` = 'NOT_DELETE' THEN COALESCE(`quantity`, 0) ELSE 0 END) AS `quantity`,
    MAX(CASE WHEN `delete_flag` = 'NOT_DELETE' THEN COALESCE(`alert_threshold`, 0) ELSE 0 END) AS `alert_threshold`,
    SUM(CASE WHEN `delete_flag` = 'NOT_DELETE' THEN 1 ELSE 0 END) AS `active_count`
FROM `logistics_station_inventory`
GROUP BY `station_id`, `product_id`
HAVING COUNT(*) > 1;

UPDATE `logistics_station_inventory` inventory
INNER JOIN `tmp_station_inventory_dedup` dedup ON inventory.`id` = dedup.`keep_id`
SET inventory.`quantity` = dedup.`quantity`,
    inventory.`alert_threshold` = dedup.`alert_threshold`,
    inventory.`delete_flag` = IF(dedup.`active_count` > 0, 'NOT_DELETE', inventory.`delete_flag`);

DELETE inventory
FROM `logistics_station_inventory` inventory
INNER JOIN `tmp_station_inventory_dedup` dedup
    ON inventory.`station_id` = dedup.`station_id`
    AND inventory.`product_id` <=> dedup.`product_id`
    AND inventory.`id` <> dedup.`keep_id`;

DROP TEMPORARY TABLE `tmp_station_inventory_dedup`;
COMMIT;

-- NULL product IDs cannot be protected by a MySQL unique key. This ALTER fails loudly if legacy rows need repair.
ALTER TABLE `logistics_station_inventory`
    MODIFY COLUMN `product_id` varchar(32) NOT NULL COMMENT 'Product ID';

SET @schema_name := DATABASE();
SET @station_index_definition := (
    SELECT GROUP_CONCAT(CONCAT(`NON_UNIQUE`, ':', `COLUMN_NAME`) ORDER BY `SEQ_IN_INDEX` SEPARATOR ',')
    FROM information_schema.STATISTICS
    WHERE `TABLE_SCHEMA` = @schema_name
      AND `TABLE_NAME` = 'logistics_station_inventory'
      AND `INDEX_NAME` = 'uk_station_product'
);
SET @station_index_sql := CASE
    WHEN @station_index_definition = '0:station_id,0:product_id' THEN 'SELECT 1'
    WHEN @station_index_definition IS NULL THEN
        'ALTER TABLE `logistics_station_inventory` ADD UNIQUE KEY `uk_station_product` (`station_id`, `product_id`)'
    ELSE
        'ALTER TABLE `logistics_station_inventory` DROP INDEX `uk_station_product`, ADD UNIQUE KEY `uk_station_product` (`station_id`, `product_id`)'
END;
PREPARE station_index_stmt FROM @station_index_sql;
EXECUTE station_index_stmt;
DEALLOCATE PREPARE station_index_stmt;

-- Existing duplicate group_purchase_id values represent conflicting business orders and must be reconciled manually.
-- The unique-key ALTER below deliberately fails instead of deleting accounting/order history.
SELECT `group_purchase_id`, COUNT(*) AS `duplicate_count`
FROM `logistics_purchase_order`
WHERE `group_purchase_id` IS NOT NULL
  AND `group_purchase_id` <> ''
GROUP BY `group_purchase_id`
HAVING COUNT(*) > 1;

SET @group_order_index_definition := (
    SELECT GROUP_CONCAT(CONCAT(`NON_UNIQUE`, ':', `COLUMN_NAME`) ORDER BY `SEQ_IN_INDEX` SEPARATOR ',')
    FROM information_schema.STATISTICS
    WHERE `TABLE_SCHEMA` = @schema_name
      AND `TABLE_NAME` = 'logistics_purchase_order'
      AND `INDEX_NAME` = 'uk_purchase_order_group'
);
SET @group_order_index_sql := CASE
    WHEN @group_order_index_definition = '0:group_purchase_id' THEN 'SELECT 1'
    WHEN @group_order_index_definition IS NULL THEN
        'ALTER TABLE `logistics_purchase_order` ADD UNIQUE KEY `uk_purchase_order_group` (`group_purchase_id`)'
    ELSE
        'ALTER TABLE `logistics_purchase_order` DROP INDEX `uk_purchase_order_group`, ADD UNIQUE KEY `uk_purchase_order_group` (`group_purchase_id`)'
END;
PREPARE group_order_index_stmt FROM @group_order_index_sql;
EXECUTE group_order_index_stmt;
DEALLOCATE PREPARE group_order_index_stmt;
