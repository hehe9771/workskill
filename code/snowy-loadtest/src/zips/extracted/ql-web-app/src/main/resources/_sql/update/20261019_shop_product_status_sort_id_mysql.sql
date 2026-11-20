-- C 端默认列表：WHERE STATUS = 'ON' ORDER BY SORT_CODE。
-- 两列索引接得上过滤和排序；ID 放在最后，避免同排序值时再回表找主键。
-- 已有 IDX_STATUS_SORT 但不含 ID 时，先删再加。在线加二级索引，不改列。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @has_id = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product'
      AND INDEX_NAME = 'IDX_STATUS_SORT' AND COLUMN_NAME = 'ID'
);

SET @exists = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product'
      AND INDEX_NAME = 'IDX_STATUS_SORT'
);

SET @sql = IF(@exists > 0 AND @has_id = 0,
    'ALTER TABLE `shop_product` DROP INDEX `IDX_STATUS_SORT`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @exists = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product'
      AND INDEX_NAME = 'IDX_STATUS_SORT'
);

SET @sql = IF(@exists = 0,
    'ALTER TABLE `shop_product` ADD INDEX `IDX_STATUS_SORT` (`STATUS`, `SORT_CODE`, `ID`)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
