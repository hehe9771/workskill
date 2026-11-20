-- 分配角色字典：服务费（服务商申请应收总额）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @col = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'biz_allocation_beneficiary'
    AND COLUMN_NAME = 'service_fee'
);
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_allocation_beneficiary` ADD COLUMN `service_fee` decimal(12,2) NULL DEFAULT NULL COMMENT ''服务费（服务商申请应收总额）'' AFTER `default_alloc_value`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `biz_allocation_beneficiary`
SET `service_fee` = 39800.00, `update_time` = NOW()
WHERE `beneficiary_code` = 'providerB'
  AND `delete_flag` = 'NOT_DELETE'
  AND (`service_fee` IS NULL OR `service_fee` = 0);
