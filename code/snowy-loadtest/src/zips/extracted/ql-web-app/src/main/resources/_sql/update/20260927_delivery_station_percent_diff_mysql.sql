-- 配送站允许按极差（对比参照角色）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `biz_allocation_beneficiary`
SET `allowed_alloc_types` = CONCAT(IFNULL(`allowed_alloc_types`, ''),
    CASE WHEN IFNULL(`allowed_alloc_types`, '') = '' THEN 'percent_diff' ELSE ',percent_diff' END)
WHERE `beneficiary_code` = 'deliveryStation'
  AND FIND_IN_SET('percent_diff', REPLACE(IFNULL(`allowed_alloc_types`, ''), ' ', '')) = 0
  AND (`delete_flag` IS NULL OR `delete_flag` = 'NOT_DELETE');
