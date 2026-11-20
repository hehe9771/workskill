-- 业务角色增加「承运商」。开通并启用后，由 BizRoleCarrierSyncService 写入 logistics_carrier。
INSERT INTO `biz_allocation_beneficiary` (
  `id`, `tenant_id`, `beneficiary_code`, `beneficiary_name`, `scenario`, `resolver_type`,
  `split_mode`, `allowed_alloc_types`, `default_alloc_type`, `default_alloc_value`,
  `sort_code`, `is_system`, `enabled`, `peer_reward`, `remark`, `delete_flag`, `create_time`
)
SELECT 2108735000000000101, '-1', 'custom_car', '承运商', 'biz', 'IDENTITY_SINGLE',
  'SINGLE', 'disabled', 'disabled', 0,
  11, 'Y', 'Y', 'N', '业务开通后同步物流承运商', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `biz_allocation_beneficiary` WHERE `beneficiary_code` = 'custom_car' AND `delete_flag` = 'NOT_DELETE'
);
