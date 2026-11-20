-- 分配角色字典：从默认系统角色中移除「推广商（providerA）」，并清理分配规则引用
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 订单分配规则明细（含平级项 providerA_peer）
UPDATE `biz_allocation_rule_item`
SET `delete_flag` = 'DELETED',
    `update_time` = NOW()
WHERE `target_key` IN ('providerA', 'providerA_peer')
  AND (`delete_flag` IS NULL OR `delete_flag` <> 'DELETED');

-- 招商分配明细
UPDATE `biz_biz_allocation_item`
SET `delete_flag` = 'DELETED',
    `update_time` = NOW()
WHERE (`source_beneficiary_code` = 'providerA' OR `target_beneficiary_code` = 'providerA')
  AND (`delete_flag` IS NULL OR `delete_flag` <> 'DELETED');

-- 角色字典本身
UPDATE `biz_allocation_beneficiary`
SET `delete_flag` = 'DELETED',
    `update_time` = NOW()
WHERE `beneficiary_code` = 'providerA'
  AND (`delete_flag` IS NULL OR `delete_flag` <> 'DELETED');
