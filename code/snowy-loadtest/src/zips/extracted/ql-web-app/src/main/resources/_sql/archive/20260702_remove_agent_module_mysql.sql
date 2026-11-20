-- 移除分销管理模块（保留 agent_user 表供推荐人关系使用）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file

-- 菜单与角色授权
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067130100000000099',
    '2067130100000000101',
    '2067130100000000102',
    '2067130100000000103'
);
DELETE FROM `SYS_RELATION` WHERE `TARGET_ID` IN (
    '2067130100000000001',
    '2067130100000000002',
    '2067130100000000003',
    '/agent/user/page',
    '/agent/user/bindParent',
    '/agent/commission/page'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067130100000000001',
    '2067130100000000002',
    '2067130100000000003'
);

-- 删除旧分销 API 权限，新增会员绑定推荐人权限
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067130600000000301',
    '2067130600000000302',
    '2067130600000000303'
);

INSERT INTO `SYS_RELATION` VALUES (
    '2068070200000000001', '-1', '1570687866138206208', '/member/user/bindReferrer',
    'SYS_ROLE_HAS_PERMISSION',
    '{"apiUrl":"/member/user/bindReferrer","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) ON DUPLICATE KEY UPDATE `TARGET_ID` = VALUES(`TARGET_ID`);

-- 分销佣金相关表（模块下线）
DROP TABLE IF EXISTS `agent_capital_log`;
DROP TABLE IF EXISTS `agent_order_commission`;
