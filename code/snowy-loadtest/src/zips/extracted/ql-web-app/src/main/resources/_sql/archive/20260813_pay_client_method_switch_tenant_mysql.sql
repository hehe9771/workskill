SET NAMES utf8mb4;
USE `ql-cloud-ent`;

-- pay_client_method_switch: CommonEntity tenant line-plugin requires tenant_id
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pay_client_method_switch'
      AND COLUMN_NAME = 'tenant_id'
);
SET @sql = IF(
    @col_exists = 0,
    'ALTER TABLE `pay_client_method_switch` ADD COLUMN `tenant_id` varchar(20) NULL DEFAULT ''-1'' COMMENT ''租户id'' AFTER `id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
