-- ============================================================
-- 收支汇总：明细查询 API 权限
-- 超管角色 1570687866138206208
-- ============================================================
SET NAMES utf8mb4;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068131300000000401', '-1', '1570687866138206208', '/finance/incomeExpense/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/incomeExpense/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2068131300000000401');
