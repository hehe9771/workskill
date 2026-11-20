-- 受益方 providerA 补全商城分佣 roleCode 映射（DIRECT_REFERRER + DIRECT_ALLIANCE）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `biz_allocation_beneficiary`
SET `resolver_config` = '{"splits":[{"roleCode":"DIRECT_REFERRER","sceneType":"REFERRER"},{"roleCode":"DIRECT_ALLIANCE","sceneType":"ALLIANCE"}]}',
    `role_code` = 'DIRECT_REFERRER,DIRECT_ALLIANCE',
    `split_mode` = 'DUAL_SCENE_PROMOTER',
    `resolver_type` = 'DUAL_SCENE_PROMOTER',
    `remark` = '双场景推广：REFERRER→DIRECT_REFERRER，ALLIANCE→DIRECT_ALLIANCE。规则行用 beneficiaryCode=providerA，商品同步时自动拆分。',
    `update_time` = NOW()
WHERE `beneficiary_code` = 'providerA' AND `delete_flag` = 'NOT_DELETE';

UPDATE `biz_allocation_beneficiary`
SET `remark` = COALESCE(NULLIF(`remark`, ''), '按量平台分红，不参与单笔订单商城分佣同步'),
    `update_time` = NOW()
WHERE `beneficiary_code` IN ('shareholder', 'cofounder') AND `delete_flag` = 'NOT_DELETE';

UPDATE `biz_allocation_beneficiary`
SET `remark` = COALESCE(NULLIF(`remark`, ''), '外部结算角色，不参与商城分佣同步'),
    `update_time` = NOW()
WHERE `beneficiary_code` = 'branch' AND `delete_flag` = 'NOT_DELETE';

-- 若存在市分公司自定义项，标注为 branch 变体
UPDATE `biz_allocation_beneficiary`
SET `remark` = COALESCE(NULLIF(`remark`, ''), '市分公司/外部结算，不参与商城分佣同步'),
    `update_time` = NOW()
WHERE `beneficiary_code` = 'citycompany' AND `delete_flag` = 'NOT_DELETE';
