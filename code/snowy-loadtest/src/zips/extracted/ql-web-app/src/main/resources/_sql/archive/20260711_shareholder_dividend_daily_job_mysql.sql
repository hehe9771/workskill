-- 股东/联创分红日结任务 API 权限
SET @SUPER_ROLE = '1570687866138206208';

INSERT INTO `sys_relation` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067110300000000251', '-1', @SUPER_ROLE, '/finance/dividendPool/runDailySettlement', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/dividendPool/runDailySettlement","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_relation` WHERE `ID` = '2067110300000000251');
