-- 拓客购后：仓储中心库存增加可补字段
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @col_exists := (
  SELECT COUNT(1) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'logistics_warehouse_inventory'
    AND COLUMN_NAME = 'pending_replenish_qty'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `logistics_warehouse_inventory` ADD COLUMN `pending_replenish_qty` int NOT NULL DEFAULT 0 COMMENT ''待补货数量（可补）'' AFTER `cloud_quantity`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
