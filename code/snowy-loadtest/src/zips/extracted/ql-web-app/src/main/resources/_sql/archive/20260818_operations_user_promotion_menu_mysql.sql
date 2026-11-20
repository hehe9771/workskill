-- 用户推广分析菜单 + 超管授权(存档,已由 ql-admin-web/scripts/apply-user-promotion-menu.mjs 于 2026-08-18 直连远程库执行)
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260818_operations_user_promotion_menu_mysql.sql

USE `ql-cloud-ent`;
SET @CU = '1543837863788879871';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2068181800000000501', '-1', '0', '用户推广分析', 'operationsUserPromotion', 'OperationsUserPromotion', 'MENU', '2067160100000000001', 'MENU',
       '/operations/userPromotion', 'operations/userPromotion/index', 'team-outlined', NULL, 'YES', 'YES', 'YES', 9,
       NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068181800000000501');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000502', '-1', '1570687866138206208', '2068181800000000501', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068181800000000501","buttonInfo":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = '1570687866138206208' AND `TARGET_ID` = '2068181800000000501' AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);
