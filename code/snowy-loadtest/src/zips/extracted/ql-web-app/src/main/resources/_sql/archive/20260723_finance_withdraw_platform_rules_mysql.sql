-- ============================================================
-- 财务：平台提现规则 API 权限 + 默认配置
-- ============================================================
SET NAMES utf8mb4;

INSERT INTO `SYS_RELATION` VALUES
('2067111000000000201', '-1', '1570687866138206208', '/finance/withdraw/platformRules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/withdraw/platformRules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}')
ON DUPLICATE KEY UPDATE `EXT_JSON` = VALUES(`EXT_JSON`);

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067111000000000501', '-1', 'FINANCE_WITHDRAW_PLATFORM',
'{"dailyTotalCap":1000000,"timeWindows":[{"start":"08:00","end":"23:59"}],"timezone":"Asia/Shanghai"}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_WITHDRAW_PLATFORM' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));
