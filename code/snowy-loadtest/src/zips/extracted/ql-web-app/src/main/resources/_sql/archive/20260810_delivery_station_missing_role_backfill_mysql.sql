-- 回填：delivery_station 已存在但缺少 active deliveryStation 招商角色（如 test06）
-- 幂等：按 user_id + beneficiary_code 判重

INSERT INTO biz_role (
  id, tenant_id, order_no, user_id, user_name, type_id, level_id,
  beneficiary_code, role_category, biz_nature, status, alloc_confirmed,
  remark, delete_flag, create_time, create_user
)
SELECT
  '2086325200000000001',
  '-1',
  CONCAT('BIZ', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), '0001'),
  '2082803100000000006',
  '测试用户06',
  '2067200100000000007',
  '2067200200000000012',
  'deliveryStation',
  'provider',
  'admin_create',
  'active',
  'N',
  '配送站开通：测试用户06配送站',
  'NOT_DELETE',
  NOW(),
  'system-backfill'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM biz_role
  WHERE user_id = '2082803100000000006'
    AND beneficiary_code = 'deliveryStation'
    AND status = 'active'
    AND delete_flag = 'NOT_DELETE'
);
