-- ============================================================
-- 区域代理订金管理 page/detail API 权限（Task 5）
-- 日期：2026-08-07
-- mysql --host=127.0.0.1 --port=3306 --user=root --password=123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260807_agent_deposit_page_detail_perm_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @SUPER_ROLE = '1570687866138206208' COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067200700000000315' AS id, '-1' AS tenant, @SUPER_ROLE AS role_id,
           '/finance/agentDeposit/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/finance/agentDeposit/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
    UNION ALL
    SELECT '2067200700000000316', '-1', @SUPER_ROLE,
           '/finance/agentDeposit/detail', 'SYS_ROLE_HAS_PERMISSION',
           '{"apiUrl":"/finance/agentDeposit/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
