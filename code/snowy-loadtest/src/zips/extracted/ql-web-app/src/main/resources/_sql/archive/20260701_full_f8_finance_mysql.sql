-- ============================================================
-- F8 财务基础：充值单 + 提现审核 + 模块菜单
-- 结算快照表 finance_order_settled 见 20260702_full_f9_agent_supplier_mysql.sql
-- 字符集 utf8mb4，请在客户端使用 --default-character-set=utf8mb4 执行
-- ============================================================

CREATE TABLE IF NOT EXISTS `finance_recharge_order` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `amount` decimal(12,2) NOT NULL COMMENT '充值金额',
    `pay_status` varchar(16) DEFAULT '10' COMMENT '10未付20已付',
    `pay_trade_no` varchar(64) DEFAULT NULL COMMENT '支付商户单号',
    `order_no` varchar(64) NOT NULL COMMENT '充值单号',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_recharge_order_no` (`order_no`),
    KEY `idx_finance_recharge_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额充值单';

CREATE TABLE IF NOT EXISTS `finance_user_cash` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `money` decimal(12,2) NOT NULL COMMENT '提现金额',
    `apply_status` varchar(16) DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
    `audit_user` varchar(20) DEFAULT NULL COMMENT '审核人',
    `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_finance_user_cash_user` (`user_id`),
    KEY `idx_finance_user_cash_status` (`apply_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户提现申请';

-- 若曾执行旧版 F8 脚本（freight_amount），对齐 F9 实体字段 express_money
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_order_settled' AND COLUMN_NAME = 'freight_amount');
SET @sql = IF(@col_exists > 0,
    'ALTER TABLE `finance_order_settled` CHANGE COLUMN `freight_amount` `express_money` decimal(12,2) DEFAULT 0.00 COMMENT ''运费''',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 菜单：财务 206711 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110100000000101','2067110100000000102','2067110100000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067110100000000001','2067110100000000002','2067110100000000003','2067110100000000004');

INSERT INTO `SYS_RESOURCE` VALUES ('2067110100000000001', '-1', NULL, '财务', 'financeModule', 'financeModule', 'MODULE', NULL, NULL, NULL, NULL, 'account-book-outlined', '#1677FF', NULL, NULL, NULL, 38, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067110100000000002', '-1', '0', '结算记录', 'financeSettled', 'FinSettled', 'MENU', '2067110100000000001', 'MENU', '/finance/settled', 'finance/settled/index', 'file-done-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067110100000000003', '-1', '0', '充值记录', 'financeRecharge', 'FinRecharge', 'MENU', '2067110100000000001', 'MENU', '/finance/recharge', 'finance/recharge/index', 'wallet-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067110100000000004', '-1', '0', '提现审核', 'financeCash', 'FinCash001', 'MENU', '2067110100000000001', 'MENU', '/finance/cash', 'finance/cash/index', 'money-collect-outlined', NULL, 'YES', 'YES', 'YES', 30, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067110100000000099', '-1', '1570687866138206208', '2067110100000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000001","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067110100000000101', '-1', '1570687866138206208', '2067110100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067110100000000102', '-1', '1570687866138206208', '2067110100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000003","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067110100000000103', '-1', '1570687866138206208', '2067110100000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000004","buttonInfo":[]}');
