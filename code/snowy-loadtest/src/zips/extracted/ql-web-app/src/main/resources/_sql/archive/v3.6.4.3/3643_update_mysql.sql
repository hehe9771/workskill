-- ============================================================
-- 工作台菜单 & 角色授权
-- 1) 在「在线办公」目录下新增「工作台」菜单
-- 2) 授权给超级管理员和业务管理员
-- ============================================================

-- 一、清理可能存在的旧数据，保证幂等
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('1933052600000000101', '1933052600000000102');
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '1933052600000000001';

-- 二、菜单注册
INSERT INTO `SYS_RESOURCE` VALUES (
    '1933052600000000001', '-1', '1548901111999773983', '工作台', 'flwIndex', 'flwIdxPage',
    'MENU', '1548901111999773976', 'MENU', '/flw/task/index', 'flw/task/index/index',
    'appstore-outlined', NULL, 'YES', 'YES', 'YES', 5, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL
);

-- 三、角色授权
INSERT INTO `SYS_RELATION` VALUES (
    '1933052600000000101', '-1', '1570687866138206208', '1933052600000000001',
    'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1933052600000000001\",\"buttonInfo\":[]}'
);
INSERT INTO `SYS_RELATION` VALUES (
    '1933052600000000102', '-1', '1570687866138206209', '1933052600000000001',
    'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1933052600000000001\",\"buttonInfo\":[]}'
);
