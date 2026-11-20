-- 统一分公司：停用省/市/旧全国历史角色，仅保留单一「分公司」编码 branch
-- level: 2067200200000000013（原 nation）→ 分公司
-- 新建演示账号 branch_demo / 密码同 test_user_0001

-- 1) 层级与受益方命名
UPDATE biz_role_level
SET level_name = '分公司', level_code = 'branch', region_granularity = 'nation', update_time = NOW()
WHERE id = '2067200200000000013' AND delete_flag = 'NOT_DELETE';

UPDATE biz_role_level
SET delete_flag = 'DELETED', update_time = NOW()
WHERE id IN ('2067200200000000003', '2067200200000000004') AND delete_flag = 'NOT_DELETE';

UPDATE biz_allocation_beneficiary
SET beneficiary_name = '分公司', update_time = NOW()
WHERE beneficiary_code = 'branch' AND delete_flag = 'NOT_DELETE';

UPDATE biz_allocation_beneficiary
SET enabled = 'N', beneficiary_name = '分公司(停用-全国旧码)', update_time = NOW()
WHERE beneficiary_code = 'branchNation' AND delete_flag = 'NOT_DELETE';

UPDATE biz_allocation_beneficiary
SET enabled = 'N', beneficiary_name = '市分公司(停用)', update_time = NOW()
WHERE beneficiary_code = 'citycompany' AND delete_flag = 'NOT_DELETE';

-- 2) 停用历史分公司类角色
UPDATE biz_role
SET status = 'disabled', update_time = NOW(),
    remark = CONCAT(IFNULL(remark, ''), ' [停用:统一分公司]')
WHERE delete_flag = 'NOT_DELETE'
  AND (
    beneficiary_code IN ('branch', 'branchNation', 'citycompany')
    OR level_id IN ('2067200200000000003', '2067200200000000004', '2067200200000000013')
  )
  AND id <> '3188000000000000802';

-- 3) 演示用户 + 新分公司角色
INSERT INTO client_user (
  ID, TENANT_ID, ACCOUNT, PASSWORD, NAME, NICKNAME, PHONE, USER_STATUS, SORT_CODE,
  DELETE_FLAG, CREATE_TIME
) SELECT
  '3188000000000000801', '-1', 'branch_demo',
  (SELECT PASSWORD FROM client_user WHERE ID = '3101000000000000001' LIMIT 1),
  '青蓝分公司', '青蓝分公司', '13800000801', 'ENABLE', 100,
  'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM client_user WHERE ID = '3188000000000000801');

INSERT INTO member_user_ext (
  id, tenant_id, balance, points, identity_tag, region_province, region_city,
  commission_calc_enabled, voucher_balance, role_codes_json, delete_flag, create_time
) SELECT
  '3188000000000000801', '-1', 0, 0, 'PROVINCE_AGENT', '全国', NULL,
  'Y', 0, '["branch"]', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_user_ext WHERE id = '3188000000000000801');

INSERT INTO biz_role (
  id, tenant_id, user_id, user_name, type_id, level_id, beneficiary_code, role_category,
  province, city, district, status, contract_signed, biz_nature, alloc_confirmed,
  delete_flag, create_time, remark
) SELECT
  '3188000000000000802', '-1', '3188000000000000801', '青蓝分公司',
  '2067200100000000003', '2067200200000000013', 'branch', 'agent',
  '全国', NULL, NULL, 'active', 'Y', 'admin_create', 'Y',
  'NOT_DELETE', NOW(), '统一分公司演示角色'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM biz_role WHERE id = '3188000000000000802');

-- 若已存在则强制激活为新分公司
UPDATE biz_role
SET status = 'active', beneficiary_code = 'branch', level_id = '2067200200000000013',
    type_id = '2067200100000000003', role_category = 'agent', user_name = '青蓝分公司',
    province = '全国', remark = '统一分公司演示角色', update_time = NOW(), delete_flag = 'NOT_DELETE'
WHERE id = '3188000000000000802';

INSERT INTO finance_role_account (
  id, tenant_id, user_id, role_id, beneficiary_code, role_category,
  balance, frozen_balance, total_earned, status, delete_flag, create_time
) SELECT
  '3188000000000000803', '-1', '3188000000000000801', '3188000000000000802',
  'branch', 'agent', 0, 0, 0, 'NORMAL', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM finance_role_account WHERE role_id = '3188000000000000802' AND delete_flag = 'NOT_DELETE'
);

-- 4) 挂接若干招商中心到新分公司（演示）
UPDATE biz_role
SET referrer_role_id = '3188000000000000802', update_time = NOW()
WHERE id IN (
  '3104000000000000006',
  '3104000000000000016',
  '3104000000000000026'
) AND beneficiary_code = 'investment' AND delete_flag = 'NOT_DELETE';

-- 5) 挂接若干区域代理到第一个招商中心（演示：招商中心看下属区域）
UPDATE biz_role
SET referrer_role_id = '3104000000000000006', update_time = NOW()
WHERE id IN (
  '3204000000000000001',
  '2077926434073063426'
) AND beneficiary_code IN ('agentCity', 'agentDistrict') AND delete_flag = 'NOT_DELETE';
