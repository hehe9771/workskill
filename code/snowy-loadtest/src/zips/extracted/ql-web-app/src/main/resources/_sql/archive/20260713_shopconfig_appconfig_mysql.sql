-- ============================================================
-- 商城配置 · 应用配置菜单（P1：H5 / App / 公众号 / 小程序）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @MODULE = '2067120100000000001';
SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';
SET @CATALOG = '2067120400000000001';
SET @MENU_H5 = '2067120400000000002';
SET @MENU_APP = '2067120400000000003';
SET @MENU_WECHAT = '2067120400000000004';
SET @MENU_ROUTINE = '2067120400000000005';

-- 清理（可重复执行）
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067120400000000201', '2067120400000000202', '2067120400000000203',
    '2067120400000000204', '2067120400000000205'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067120400000000001', '2067120400000000002', '2067120400000000003',
    '2067120400000000004', '2067120400000000005'
);

-- 应用配置目录
INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
    `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
    `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
) VALUES
(@CATALOG, '-1', '0', '应用配置', 'shopConfigAppconfigCatalog', 'CfgAppCat', 'MENU', @MODULE,
 'CATALOG', '/shopconfig/appconfig', NULL, 'appstore-outlined', NULL, 'YES', 'YES',
 'YES', 70, 'NOT_DELETE', NOW(), @CU, NOW(), @CU);

-- 四个子菜单
INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
    `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
    `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
) VALUES
(@MENU_H5, '-1', @CATALOG, 'H5配置', 'shopConfigAppH5', 'CfgAppH5', 'MENU', @MODULE,
 'MENU', '/shopconfig/appconfig/h5', 'shopconfig/appconfig/h5/index', 'mobile-outlined', NULL, 'YES', 'YES',
 'YES', 10, 'NOT_DELETE', NOW(), @CU, NOW(), @CU),
(@MENU_APP, '-1', @CATALOG, 'App配置', 'shopConfigAppApp', 'CfgAppApp', 'MENU', @MODULE,
 'MENU', '/shopconfig/appconfig/app', 'shopconfig/appconfig/app/index', 'android-outlined', NULL, 'YES', 'YES',
 'YES', 20, 'NOT_DELETE', NOW(), @CU, NOW(), @CU),
(@MENU_WECHAT, '-1', @CATALOG, '公众号配置', 'shopConfigAppWechat', 'CfgAppWechat', 'MENU', @MODULE,
 'MENU', '/shopconfig/appconfig/wechat', 'shopconfig/appconfig/wechat/index', 'wechat-outlined', NULL, 'YES', 'YES',
 'YES', 30, 'NOT_DELETE', NOW(), @CU, NOW(), @CU),
(@MENU_ROUTINE, '-1', @CATALOG, '小程序配置', 'shopConfigAppRoutine', 'CfgAppRoutine', 'MENU', @MODULE,
 'MENU', '/shopconfig/appconfig/routine', 'shopconfig/appconfig/routine/index', 'mini-program-outlined', NULL, 'YES', 'YES',
 'YES', 40, 'NOT_DELETE', NOW(), @CU, NOW(), @CU);

-- 超管授权
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067120400000000201', '-1', @SUPER_ROLE, @CATALOG, 'SYS_ROLE_HAS_RESOURCE', CONCAT('{"menuId":"', @CATALOG, '","buttonInfo":[]}')),
('2067120400000000202', '-1', @SUPER_ROLE, @MENU_H5, 'SYS_ROLE_HAS_RESOURCE', CONCAT('{"menuId":"', @MENU_H5, '","buttonInfo":[]}')),
('2067120400000000203', '-1', @SUPER_ROLE, @MENU_APP, 'SYS_ROLE_HAS_RESOURCE', CONCAT('{"menuId":"', @MENU_APP, '","buttonInfo":[]}')),
('2067120400000000204', '-1', @SUPER_ROLE, @MENU_WECHAT, 'SYS_ROLE_HAS_RESOURCE', CONCAT('{"menuId":"', @MENU_WECHAT, '","buttonInfo":[]}')),
('2067120400000000205', '-1', @SUPER_ROLE, @MENU_ROUTINE, 'SYS_ROLE_HAS_RESOURCE', CONCAT('{"menuId":"', @MENU_ROUTINE, '","buttonInfo":[]}'));
