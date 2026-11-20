-- ============================================================
-- 财务阶段四：待办中心 + 红包签到包分页权限
-- ============================================================
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `finance_todo` (
    `id` varchar(64) NOT NULL COMMENT '主键',
    `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户ID',
    `source_type` varchar(32) NOT NULL COMMENT 'REVENUE_FAIL/RISK_ALERT/RECON_DIFF/CASH_PAY_FAIL',
    `source_id` varchar(64) NOT NULL COMMENT '来源业务ID',
    `title` varchar(128) NOT NULL COMMENT '标题',
    `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/DONE',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_todo_status` (`status`),
    KEY `idx_todo_source` (`source_type`, `source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务待办';

-- 菜单：待办中心
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110900000000101', '2067110900000000102', '2067110900000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110900000000001', '2067110900000000002', '2067110900000000003');

INSERT INTO `SYS_RESOURCE` VALUES
('2067110900000000001', '-1', '0', '待办中心', 'financeTodo', 'FinTodo001', 'MENU', '2067110100000000001', 'MENU', '/finance/todo', 'finance/todo/index', 'bell-outlined', NULL, 'YES', 'YES', 'YES', 8, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000002', '-1', '2067110900000000001', '标记完成', 'financeTodoDone', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067110900000000003', '-1', '2067110900000000001', '批量标记完成', 'financeTodoBatchDone', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110900000000101', '-1', '1570687866138206208', '2067110900000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110900000000001","buttonInfo":["2067110900000000002","2067110900000000003"]}'),
('2067110900000000102', '-1', '1570687866138206208', '2067110900000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110900000000001","buttonInfo":["2067110900000000002"]}'),
('2067110900000000103', '-1', '1570687866138206208', '2067110900000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110900000000001","buttonInfo":["2067110900000000003"]}');

-- API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110900000000301' AND '2067110900000000305';

INSERT INTO `SYS_RELATION` VALUES
('2067110900000000301', '-1', '1570687866138206208', '/finance/todo/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/todo/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000302', '-1', '1570687866138206208', '/finance/todo/done', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/todo/done","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000303', '-1', '1570687866138206208', '/finance/todo/batchDone', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/todo/batchDone","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000304', '-1', '1570687866138206208', '/finance/redPacket/orderPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/redPacket/orderPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
