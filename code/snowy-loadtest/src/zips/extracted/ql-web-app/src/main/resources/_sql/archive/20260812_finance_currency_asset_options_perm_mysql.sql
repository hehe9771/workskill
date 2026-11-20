-- 货币配置 assetOptions API 权限 + 菜单按钮资源
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260812_finance_currency_asset_options_perm_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @CURRENCY_MENU_ID = '2067110200000000009';

-- ID 规划（避开 Task1 0301 BALANCE 配置、收款汇总 0301/0401-0402）：
--   0501 = 按钮资源；0601 = 超管 API 权限；其他角色用 SHA2(role_id) 生成稳定 ID（MySQL9 无 MD5）

-- 1) 按钮资源（挂货币配置菜单 2067110200000000009）
INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2068121200000000501', '-1', @CURRENCY_MENU_ID, '资产选项', NULL, 'financeCurrencyConfigAssetOptions', 'BUTTON',
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068121200000000501');

-- 2) 超管 API 权限（与 page/add 同角色 1570687866138206208）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068121200000000601', '-1', '1570687866138206208', '/finance/currency/config/assetOptions', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/currency/config/assetOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = '1570687866138206208'
      AND `TARGET_ID` = '/finance/currency/config/assetOptions'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

-- 3) 复制给已具备货币配置 page 或 add 权限的其他角色
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
-- MySQL 9+ 无 MD5()，改用 SHA2；ID = 8 + SHA2 前 15 位十六进制转十进制，保证角色稳定可重跑
SELECT CONCAT('8', CONV(SUBSTRING(SHA2(CONCAT('assetOptions:', src.`OBJECT_ID`), 256), 1, 15), 16, 10)),
       '-1', src.`OBJECT_ID`, '/finance/currency/config/assetOptions', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/currency/config/assetOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM (
    SELECT DISTINCT `OBJECT_ID`
    FROM `SYS_RELATION`
    WHERE `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
      AND `TARGET_ID` IN ('/finance/currency/config/page', '/finance/currency/config/add')
) src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = src.`OBJECT_ID`
      AND dst.`TARGET_ID` = '/finance/currency/config/assetOptions'
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
