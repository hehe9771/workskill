-- F9: agent + supplier + finance_order_settled + shop_product.supplier_id
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

-- -------------------- 分销：分销商 --------------------
CREATE TABLE IF NOT EXISTS `agent_user` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `parent_user_id` varchar(20) DEFAULT NULL COMMENT '上级分销商用户ID',
    `level` int DEFAULT 1 COMMENT '层级',
    `status` varchar(16) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `money` decimal(12,2) DEFAULT 0.00 COMMENT '可提现佣金',
    `unsettle_money` decimal(12,2) DEFAULT 0.00 COMMENT '待结算佣金',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_agent_user_user` (`user_id`),
    KEY `idx_agent_user_parent` (`parent_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销商';

CREATE TABLE IF NOT EXISTS `agent_order_commission` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_id` varchar(20) NOT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `buyer_user_id` varchar(20) NOT NULL,
    `beneficiary_user_id` varchar(20) NOT NULL COMMENT '受益分销商',
    `commission_money` decimal(12,2) NOT NULL,
    `commission_rate` int DEFAULT 5 COMMENT '佣金比例%',
    `settle_status` varchar(16) DEFAULT 'PENDING' COMMENT 'PENDING/SETTLED/INVALID',
    `is_invalid` varchar(8) DEFAULT 'N',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_agent_commission_order` (`order_id`),
    KEY `idx_agent_commission_beneficiary` (`beneficiary_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单分销佣金';

CREATE TABLE IF NOT EXISTS `agent_capital_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `flow_type` varchar(32) NOT NULL COMMENT 'INCOME/WITHDRAW',
    `money` decimal(12,2) NOT NULL,
    `after_money` decimal(12,2) NOT NULL,
    `order_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `description` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_agent_capital_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销资金流水';

-- -------------------- 供应商 --------------------
CREATE TABLE IF NOT EXISTS `supplier` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `supplier_name` varchar(128) NOT NULL,
    `contact_name` varchar(64) DEFAULT NULL,
    `contact_phone` varchar(32) DEFAULT NULL,
    `settle_rate` int DEFAULT 90 COMMENT '结算比例%',
    `status` varchar(16) DEFAULT 'ENABLE',
    `remark` varchar(512) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商';

CREATE TABLE IF NOT EXISTS `supplier_capital_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `supplier_id` varchar(20) NOT NULL,
    `flow_type` varchar(32) NOT NULL COMMENT 'INCOME/WITHDRAW',
    `money` decimal(12,2) NOT NULL,
    `after_money` decimal(12,2) NOT NULL,
    `order_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `description` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_supplier_capital_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商资金流水';

-- -------------------- 订单结算快照（F8/F9） --------------------
CREATE TABLE IF NOT EXISTS `finance_order_settled` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_id` varchar(20) NOT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `order_money` decimal(12,2) DEFAULT 0.00 COMMENT '商品总额',
    `pay_money` decimal(12,2) DEFAULT 0.00 COMMENT '实付',
    `express_money` decimal(12,2) DEFAULT 0.00 COMMENT '运费',
    `sys_money` decimal(12,2) DEFAULT 0.00 COMMENT '平台应结',
    `supplier_money` decimal(12,2) DEFAULT 0.00 COMMENT '供应商应结',
    `agent_money` decimal(12,2) DEFAULT 0.00 COMMENT '分销佣金',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_settled_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单结算快照';

-- 商品关联供应商
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'supplier_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_product` ADD COLUMN `supplier_id` varchar(20) DEFAULT NULL COMMENT ''供应商ID'' AFTER `freight_template_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 测试用上级分销商 C 端账号
INSERT INTO `CLIENT_USER` (
    `ID`, `TENANT_ID`, `ACCOUNT`, `PASSWORD`, `NAME`, `NICKNAME`, `USER_STATUS`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`
) VALUES (
    '2067139900000000001', '-1', 'qlAgentParent',
    '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb',
    'F9上级分销', 'F9上级分销', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'
) ON DUPLICATE KEY UPDATE `ACCOUNT` = VALUES(`ACCOUNT`);

INSERT INTO `CLIENT_USER_EXT` (
    `ID`, `USER_ID`, `SOURCE_FROM_TYPE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`
)
SELECT '2067139900000000002', '2067139900000000001', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `CLIENT_USER_EXT` WHERE `USER_ID` = '2067139900000000001');

INSERT INTO `CLIENT_USER_PASSWORD` (`ID`, `USER_ID`, `PASSWORD`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`)
SELECT '2067139900000000003', '2067139900000000001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/sX15.qC1VGe', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `CLIENT_USER_PASSWORD` WHERE `USER_ID` = '2067139900000000001');

INSERT INTO `supplier` (`id`, `tenant_id`, `supplier_name`, `contact_name`, `contact_phone`, `settle_rate`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067140100000000001', '-1', 'F9默认供应商', '张供应', '13800138088', 90, 'ENABLE', 'F9测试种子', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier` WHERE `id` = '2067140100000000001');

-- -------------------- 菜单：分销 206713 / 供应商 206714 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067130100000000101','2067130100000000102','2067130100000000103','2067140100000000101','2067140100000000102','2067140100000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067130100000000001','2067130100000000002','2067130100000000003',
    '2067140100000000001','2067140100000000002','2067140100000000003'
);

INSERT INTO `SYS_RESOURCE` VALUES ('2067130100000000001', '-1', NULL, '分销', 'agentModule', 'agentModule', 'MODULE', NULL, NULL, NULL, NULL, 'team-outlined', '#722ED1', NULL, NULL, NULL, 39, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067130100000000002', '-1', '0', '分销商', 'agentUser', 'AgentUser001', 'MENU', '2067130100000000001', 'MENU', '/agent/user', 'agent/user/index', 'user-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067130100000000003', '-1', '0', '佣金明细', 'agentCommission', 'AgentComm001', 'MENU', '2067130100000000001', 'MENU', '/agent/commission', 'agent/commission/index', 'money-collect-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RESOURCE` VALUES ('2067140100000000001', '-1', NULL, '供应商', 'supplierModule', 'supplierModule', 'MODULE', NULL, NULL, NULL, NULL, 'shop-outlined', '#13C2C2', NULL, NULL, NULL, 40, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067140100000000002', '-1', '0', '供应商档案', 'supplierSupplier', 'SupArchive001', 'MENU', '2067140100000000001', 'MENU', '/supplier/supplier', 'supplier/supplier/index', 'profile-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067140100000000003', '-1', '0', '供应商流水', 'supplierCapital', 'SupCapital001', 'MENU', '2067140100000000001', 'MENU', '/supplier/capital', 'supplier/capital/index', 'transaction-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067130100000000101', '-1', '1570687866138206208', '2067130100000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067130100000000001","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067130100000000102', '-1', '1570687866138206208', '2067130100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067130100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067130100000000103', '-1', '1570687866138206208', '2067130100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067130100000000003","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067140100000000101', '-1', '1570687866138206208', '2067140100000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140100000000001","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067140100000000102', '-1', '1570687866138206208', '2067140100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067140100000000103', '-1', '1570687866138206208', '2067140100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140100000000003","buttonInfo":[]}');
