-- ============================================================
-- 采购单建议车型：suggest_truck_model_id（Batch E Task 4）
-- 日期：2026-07-23
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'logistics_purchase_order'
              AND COLUMN_NAME = 'suggest_truck_model_id');
SET @sql = IF(@col = 0,
    'ALTER TABLE `logistics_purchase_order` ADD COLUMN `suggest_truck_model_id` varchar(20) DEFAULT NULL COMMENT ''建议车型ID'' AFTER `driver_name`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
