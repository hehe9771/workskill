-- 全国分公司：角色层级 + 分佣受益方编码
-- level_id: 2067200200000000013 / beneficiary_code: branchNation

INSERT INTO biz_role_level (
  id, tenant_id, type_id, level_code, level_name, region_granularity, sort_code, delete_flag, create_time
) SELECT
  '2067200200000000013', '-1', '2067200100000000003', 'nation', '全国分公司', 'nation', 2, 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM biz_role_level WHERE id = '2067200200000000013' AND delete_flag = 'NOT_DELETE'
);

INSERT INTO biz_allocation_beneficiary (
  id, tenant_id, beneficiary_code, beneficiary_name, scenario, resolver_type, resolver_config,
  role_code, scene_type, split_mode, allowed_alloc_types, default_alloc_type, default_alloc_value,
  sort_code, is_system, enabled, peer_reward, delete_flag, create_time
) SELECT
  '2078600000000000013', '-1', 'branchNation', '全国分公司', 'both', 'EXTERNAL_ONLY', NULL,
  NULL, NULL, 'EXTERNAL_ONLY', 'fixed,percent,disabled', 'percent', 1.5000,
  8, 'Y', 'Y', 'N', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM biz_allocation_beneficiary WHERE beneficiary_code = 'branchNation' AND delete_flag = 'NOT_DELETE'
);

-- 同步 citycompany 受益方（若历史库缺失）
INSERT INTO biz_allocation_beneficiary (
  id, tenant_id, beneficiary_code, beneficiary_name, scenario, resolver_type, resolver_config,
  role_code, scene_type, split_mode, allowed_alloc_types, default_alloc_type, default_alloc_value,
  sort_code, is_system, enabled, peer_reward, delete_flag, create_time
) SELECT
  '2078600000000000014', '-1', 'citycompany', '市分公司', 'both', 'EXTERNAL_ONLY', NULL,
  'CITY_AGENT', NULL, 'EXTERNAL_ONLY', 'fixed,percent,disabled', 'percent', 1.2000,
  9, 'Y', 'Y', 'N', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM biz_allocation_beneficiary WHERE beneficiary_code = 'citycompany' AND delete_flag = 'NOT_DELETE'
);
