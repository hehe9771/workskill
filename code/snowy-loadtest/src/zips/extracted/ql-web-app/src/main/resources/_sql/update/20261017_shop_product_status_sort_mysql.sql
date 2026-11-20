-- C 端上架列表：STATUS = ON 后按 SORT_CODE 取前几条。
-- 单独的 IDX_STATUS 只能筛上架，取前 10 条还要再排序。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND INDEX_NAME = 'IDX_STATUS_SORT'
    ),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD INDEX `IDX_STATUS_SORT` (`STATUS`, `SORT_CODE`, `ID`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
