-- 服务商允许按固定金额分配（与配送站等角色的 fixed 一致：每笔订单一个固定金额）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `biz_allocation_beneficiary`
SET `allowed_alloc_types` = CONCAT(IFNULL(`allowed_alloc_types`, ''),
    CASE WHEN IFNULL(`allowed_alloc_types`, '') = '' THEN 'fixed' ELSE ',fixed' END)
WHERE `beneficiary_code` = 'providerB'
  AND FIND_IN_SET('fixed', REPLACE(IFNULL(`allowed_alloc_types`, ''), ' ', '')) = 0
  AND (`delete_flag` IS NULL OR `delete_flag` = 'NOT_DELETE');
