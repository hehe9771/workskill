-- 推广商→盟主 文案纠正；配送站误标纠正
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `biz_allocation_beneficiary`
SET `beneficiary_name` = '配送站',
    `update_time` = NOW()
WHERE `beneficiary_code` = 'deliveryStation'
  AND `delete_flag` = 'NOT_DELETE';

UPDATE `biz_allocation_beneficiary`
SET `beneficiary_name` = '盟主',
    `update_time` = NOW()
WHERE `beneficiary_code` = 'providerA'
  AND `delete_flag` = 'NOT_DELETE'
  AND (`beneficiary_name` LIKE '%推广商%' OR `beneficiary_name` = '推广商（直推）');

UPDATE `biz_role_level`
SET `level_name` = '盟主',
    `update_time` = NOW()
WHERE `id` = '2067200200000000010'
  AND `level_name` LIKE '%推广商%';

UPDATE `SYS_RESOURCE`
SET `TITLE` = '盟主分析',
    `UPDATE_TIME` = NOW()
WHERE `ID` = '2067160200000000005'
  AND `TITLE` LIKE '%推广商%';

SELECT beneficiary_code, beneficiary_name FROM biz_allocation_beneficiary
WHERE beneficiary_code IN ('deliveryStation','providerA','providerB') AND delete_flag='NOT_DELETE';

SELECT id, level_code, level_name FROM biz_role_level WHERE id IN ('2067200200000000010','2067200200000000012','2067200200000000009');

SELECT ID, TITLE FROM SYS_RESOURCE WHERE ID='2067160200000000005';
