-- ============================================================
-- 区域代理订金配置 API 权限（Task 2）
-- 日期：2026-08-07
-- mysql --host=127.0.0.1 --port=3306 --user=root --password=123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260807_agent_deposit_config_perm_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @CU = '1543837863788879871';
SET @MENU_DEPOSIT = '2067110200000000011' COLLATE utf8mb4_general_ci;
SET @BTN_CONFIG = '2067200700000000013' COLLATE utf8mb4_general_ci;
SET @SUPER_ROLE = '1570687866138206208' COLLATE utf8mb4_general_ci;

-- -------------------- 按钮：订金配置 --------------------
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_CONFIG, '-1', @MENU_DEPOSIT, CONVERT(UNHEX('E8AEA2E98791E9858DE7BDAE') USING utf8mb4), NULL, 'financeAgentDepositConfig',
       'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @BTN_CONFIG);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200700000000113', '-1', @SUPER_ROLE, @BTN_CONFIG, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_DEPOSIT, '","buttonInfo":["', @BTN_CONFIG, '"]}')
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200700000000113');

-- -------------------- API 权限：config GET/POST --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067200700000000313' AS id, '-1' AS tenant, @SUPER_ROLE AS role_id,
           '/finance/agentDeposit/config' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/finance/agentDeposit/config","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
    UNION ALL
    SELECT '2067200700000000314', '-1', @SUPER_ROLE,
           '/finance/agentDeposit/config/save', 'SYS_ROLE_HAS_PERMISSION',
           '{"apiUrl":"/finance/agentDeposit/config/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
