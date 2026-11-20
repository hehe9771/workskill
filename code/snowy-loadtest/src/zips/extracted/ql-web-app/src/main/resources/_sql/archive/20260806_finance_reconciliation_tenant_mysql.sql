-- ============================================================
-- 对账表补齐 tenant_id，修复租户插件拼接 TENANT_ID 导致的 500
-- ============================================================
SET NAMES utf8mb4;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_reconciliation_day' AND COLUMN_NAME = 'tenant_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `finance_reconciliation_day` ADD COLUMN `tenant_id` varchar(20) DEFAULT ''-1'' COMMENT ''租户ID'' AFTER `id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_reconciliation_diff' AND COLUMN_NAME = 'tenant_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `finance_reconciliation_diff` ADD COLUMN `tenant_id` varchar(20) DEFAULT ''-1'' COMMENT ''租户ID'' AFTER `id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
