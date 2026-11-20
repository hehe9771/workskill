-- ============================================================
-- 会员黑名单：表结构 + 菜单权限（幂等，可重复执行）
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================

CREATE TABLE IF NOT EXISTS `member_user_blacklist` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `can_pay` char(1) DEFAULT 'N' COMMENT '是否能支付 Y/N',
    `can_points_exchange` char(1) DEFAULT 'N' COMMENT '是否能积分兑换 Y/N',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_blacklist_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员黑名单';

-- -------------------- 菜单：会员 → 用户黑名单（ID 与会员子菜单序列对齐） --------------------
-- 清理错误 ID（旧脚本误用 2067090700000000001）
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067090700000000101',
    '2067090700000000201','2067090700000000202','2067090700000000203','2067090700000000204','2067090700000000205'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067090700000000001');

INSERT INTO `SYS_RESOURCE`
SELECT '2067090100000000008', '-1', '0', '用户黑名单', 'memberBlacklist', 'MemBlk001', 'MENU',
       '2067090100000000001', 'MENU', '/member/blacklist', 'member/blacklist/index',
       'stop-outlined', NULL, 'YES', 'YES', 'YES', 65, NULL, 'NOT_DELETE',
       NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067090100000000008');

INSERT INTO `SYS_RELATION`
SELECT '2067090100000000108', '-1', '1570687866138206208', '2067090100000000008',
       'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000008","buttonInfo":[]}'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090100000000108');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000501', '-1', '1570687866138206208', '/member/blacklist/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/blacklist/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000501');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000502', '-1', '1570687866138206208', '/member/blacklist/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/blacklist/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000502');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000503', '-1', '1570687866138206208', '/member/blacklist/edit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/blacklist/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000503');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000504', '-1', '1570687866138206208', '/member/blacklist/delete', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/blacklist/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000504');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000505', '-1', '1570687866138206208', '/member/blacklist/detail', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/blacklist/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000505');
