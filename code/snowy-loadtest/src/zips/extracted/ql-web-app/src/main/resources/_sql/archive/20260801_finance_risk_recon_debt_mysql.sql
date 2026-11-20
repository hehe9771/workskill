-- ============================================================
-- 财务阶段三：风控预警 / 日对账 / 欠款
-- ============================================================
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `finance_risk_alert` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `source_type` varchar(32) NOT NULL COMMENT '来源类型 WITHDRAW/TRANSFER/REVENUE',
    `source_id` varchar(64) NOT NULL COMMENT '来源业务ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '关联用户ID',
    `level` varchar(16) NOT NULL COMMENT '风险等级 low/medium/high',
    `title` varchar(256) NOT NULL COMMENT '预警标题',
    `disposal` varchar(32) NOT NULL DEFAULT 'ALERT' COMMENT '处置方式',
    `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/HANDLED/IGNORED',
    `rule_code` varchar(64) DEFAULT NULL COMMENT '规则编码',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_finance_risk_alert_source` (`source_type`, `source_id`),
    KEY `idx_finance_risk_alert_status` (`status`),
    KEY `idx_finance_risk_alert_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务风控预警';

CREATE TABLE IF NOT EXISTS `finance_risk_handle_log` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `alert_id` varchar(20) NOT NULL COMMENT '预警ID',
    `action` varchar(16) NOT NULL COMMENT '操作 HANDLE/IGNORE',
    `handler` varchar(20) DEFAULT NULL COMMENT '处理人',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_finance_risk_handle_log_alert` (`alert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务风控处理日志';

CREATE TABLE IF NOT EXISTS `finance_reconciliation_day` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `recon_date` date NOT NULL COMMENT '对账日期',
    `sys_balance` decimal(16,2) NOT NULL DEFAULT 0.00 COMMENT '系统余额',
    `account_balance` decimal(16,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `diff_amount` decimal(16,2) NOT NULL DEFAULT 0.00 COMMENT '差异金额',
    `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/BALANCED/DIFF',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_reconciliation_day_date` (`recon_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务日对账单';

CREATE TABLE IF NOT EXISTS `finance_reconciliation_diff` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `day_id` varchar(20) NOT NULL COMMENT '日对账单ID',
    `diff_type` varchar(32) DEFAULT NULL COMMENT '差异类型',
    `amount` decimal(16,2) NOT NULL DEFAULT 0.00 COMMENT '差异金额',
    `reason` varchar(500) DEFAULT NULL COMMENT '差异原因',
    `handler` varchar(20) DEFAULT NULL COMMENT '处理人',
    `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/HANDLED',
    `remark` varchar(500) DEFAULT NULL COMMENT '处理备注',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_finance_reconciliation_diff_day` (`day_id`),
    KEY `idx_finance_reconciliation_diff_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务对账差异明细';

CREATE TABLE IF NOT EXISTS `finance_debt` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `debt_amount` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '欠款金额',
    `source_type` varchar(32) DEFAULT NULL COMMENT '来源类型',
    `source_id` varchar(64) DEFAULT NULL COMMENT '来源业务ID',
    `status` varchar(16) NOT NULL DEFAULT 'UNPAID' COMMENT '状态 UNPAID/PAID',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_finance_debt_user` (`user_id`),
    KEY `idx_finance_debt_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务欠款';

-- API 权限（角色 1570687866138206208）
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110800000000301' AND '2067110800000000308';

INSERT INTO `SYS_RELATION` VALUES
('2067110800000000301', '-1', '1570687866138206208', '/finance/risk/alert/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/alert/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000302', '-1', '1570687866138206208', '/finance/risk/alert/handle', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/alert/handle","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000303', '-1', '1570687866138206208', '/finance/risk/alert/batchHandle', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/risk/alert/batchHandle","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000304', '-1', '1570687866138206208', '/finance/reconciliation/day/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/day/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000305', '-1', '1570687866138206208', '/finance/reconciliation/diff/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/diff/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000306', '-1', '1570687866138206208', '/finance/reconciliation/diff/handle', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/diff/handle","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000307', '-1', '1570687866138206208', '/finance/reconciliation/run', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/run","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110800000000308', '-1', '1570687866138206208', '/finance/debt/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/debt/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
