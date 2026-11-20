-- ============================================================
-- 财务：提现/风控规则种子（对齐业务：满100可提；风控按自动审核限额）
-- ============================================================
SET NAMES utf8mb4;

-- STORE 配置：不存在则创建；已存在但无 withdrawRules 则补入
SET @store_exists = (SELECT COUNT(*) FROM shop_config_setting WHERE set_key = 'STORE' AND (delete_flag = 'NOT_DELETE' OR delete_flag IS NULL));

SET @withdraw_rules = '[
  {"roleCode":"PROVINCE_AGENT","roleName":"省代/省分公司","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"CITY_AGENT","roleName":"市代/市分公司","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"DISTRICT_AGENT","roleName":"区县代","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"SERVICE_PROVIDER","roleName":"服务商","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"ALLIANCE_LEADER","roleName":"盟主","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"PROMOTER","roleName":"盟主","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"WAREHOUSE_CENTER","roleName":"仓储中心","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"DELIVERY_STATION","roleName":"配送站","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"INVESTMENT_CENTER","roleName":"招商中心","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"SHAREHOLDER","roleName":"股东","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0},
  {"roleCode":"CO_FOUNDER","roleName":"联创","minAmount":100,"frequencyDays":7,"autoAuditLimit":5000,"serviceRate":0,"coolDownDays":0}
]';

SET @store_json = CONCAT('{"withdrawEnable":"1","withdrawRules":', @withdraw_rules, '}');

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000401', '-1', 'STORE', @store_json, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL
WHERE @store_exists = 0;

UPDATE shop_config_setting
SET set_value = JSON_SET(
        COALESCE(CAST(set_value AS JSON), JSON_OBJECT()),
        '$.withdrawEnable', IFNULL(JSON_EXTRACT(CAST(set_value AS JSON), '$.withdrawEnable'), CAST('"1"' AS JSON)),
        '$.withdrawRules', CAST(@withdraw_rules AS JSON)
    ),
    update_time = NOW()
WHERE set_key = 'STORE'
  AND (delete_flag = 'NOT_DELETE' OR delete_flag IS NULL)
  AND (set_value IS NULL OR JSON_EXTRACT(CAST(set_value AS JSON), '$.withdrawRules') IS NULL);

-- 风控按钮（挂 financeRisk 菜单）
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110900000000401', '2067110900000000402', '2067110900000000403');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110900000000201', '2067110900000000202', '2067110900000000203');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110900000000201', '-1', '2067110200000000005', '预警分页', 'financeRiskAlertPage', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000202', '-1', '2067110200000000005', '处理预警', 'financeRiskAlertHandle', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000203', '-1', '2067110200000000005', '批量处理', 'financeRiskAlertBatchHandle', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110900000000401', '-1', '1570687866138206208', '2067110900000000201', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000005","buttonInfo":["2067110900000000201","2067110900000000202","2067110900000000203"]}'),
('2067110900000000402', '-1', '1570687866138206208', '2067110900000000202', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000005","buttonInfo":["2067110900000000202"]}'),
('2067110900000000403', '-1', '1570687866138206208', '2067110900000000203', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000005","buttonInfo":["2067110900000000203"]}');
