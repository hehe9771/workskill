-- 退款金账户列、流水表、转账/提现资产类型及菜单权限
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260813_member_refund_fund_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871' COLLATE utf8mb4_general_ci;
SET @FINANCE_MODULE = '2067110100000000001' COLLATE utf8mb4_general_ci;
SET @SUPER_ROLE = '1570687866138206208' COLLATE utf8mb4_general_ci;
SET @FINANCE_CONFIG_CATALOG = '2068121200000000701' COLLATE utf8mb4_general_ci;
SET @REFUND_FUND_MENU = '2068131300000000801' COLLATE utf8mb4_general_ci;
SET @REFUND_FUND_RULES_BUTTON = '2068131300000000802' COLLATE utf8mb4_general_ci;
SET @REFUND_FUND_RULES_SAVE_BUTTON = '2068131300000000803' COLLATE utf8mb4_general_ci;
SET @REFUND_FUND_LOG_BUTTON = '2068131300000000811' COLLATE utf8mb4_general_ci;
SET @MEMBER_MODULE = '2067090100000000001' COLLATE utf8mb4_general_ci;
SET @MEMBER_USER_MENU = (
    SELECT `ID` FROM `SYS_RESOURCE`
    WHERE `PATH` = '/member/user' AND `CATEGORY` = 'MENU' AND `DELETE_FLAG` = 'NOT_DELETE'
    ORDER BY `ID` LIMIT 1
);
SET @MEMBER_USER_PARENT = IFNULL(@MEMBER_USER_MENU, @MEMBER_MODULE);

-- member_user_ext.refund_credit：优先挂在 health_voucher_balance 后，否则 voucher_balance 后。
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_ext'
      AND COLUMN_NAME = 'refund_credit'
);
SET @after_col = (
    SELECT CASE
        WHEN EXISTS (
            SELECT 1 FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'member_user_ext'
              AND COLUMN_NAME = 'health_voucher_balance'
        ) THEN 'health_voucher_balance'
        ELSE 'voucher_balance'
    END
);
SET @sql = IF(
    @col_exists = 0,
    CONCAT('ALTER TABLE `member_user_ext` ADD COLUMN `refund_credit` decimal(12,2) NOT NULL DEFAULT 0 COMMENT ''退款金'' AFTER `', @after_col, '`'),
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `member_refund_fund_log` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL DEFAULT '-1' COMMENT '租户ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `cid` int NOT NULL DEFAULT 0 COMMENT '用户编号',
  `scene` varchar(32) NOT NULL COMMENT '场景 AFTER_SALE/DEPOSIT_REFUND/CONVERT_OUT/WITHDRAW/WITHDRAW_REJECT',
  `amount` decimal(12,2) NOT NULL COMMENT '变动金额，入账正、支出负',
  `after_refund_credit` decimal(12,2) NOT NULL COMMENT '变动后退款金',
  `description` varchar(256) DEFAULT NULL COMMENT '描述',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `order_id` varchar(20) DEFAULT NULL COMMENT '订单ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `biz_id` varchar(64) DEFAULT NULL COMMENT '幂等业务ID',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mrfl_scene_biz` (`scene`, `biz_id`),
  KEY `idx_mrfl_user_ctime` (`user_id`,`create_time`,`id`),
  KEY `idx_mrfl_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员退款金流水';

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_balance_transfer'
      AND COLUMN_NAME = 'transfer_type'
);
SET @sql = IF(
    @col_exists = 0,
    'ALTER TABLE `member_balance_transfer` ADD COLUMN `transfer_type` varchar(32) NOT NULL DEFAULT ''BALANCE'' COMMENT ''转账类型 BALANCE/COMMISSION/REFUND_FUND''',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order_refund'
      AND COLUMN_NAME = 'refund_credit_amount'
);
SET @sql = IF(
    @col_exists = 0,
    'ALTER TABLE `shop_order_refund` ADD COLUMN `refund_credit_amount` decimal(12,2) DEFAULT 0 COMMENT ''写入退款金金额''',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_user_cash'
      AND COLUMN_NAME = 'asset_type'
);
SET @sql = IF(
    @col_exists = 0,
    'ALTER TABLE `finance_user_cash` ADD COLUMN `asset_type` varchar(32) NOT NULL DEFAULT ''BALANCE'' COMMENT ''资产类型 BALANCE/REFUND_CREDIT''',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 退款金配置菜单及按钮资源。
INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @REFUND_FUND_MENU, '-1', @FINANCE_CONFIG_CATALOG, '退款金配置', 'financeRefundFundConfig', 'FinRefundFund',
       'MENU', @FINANCE_MODULE, 'MENU', '/finance/refundFundConfig', 'finance/refundFundConfig/index',
       'wallet-outlined', NULL, 'YES', 'YES', 'YES', 40, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @REFUND_FUND_MENU
);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @REFUND_FUND_RULES_BUTTON, '-1', @REFUND_FUND_MENU, '规则查询', 'financeRefundFundRules', 'FinRefundFundRules',
       'BUTTON', @FINANCE_MODULE, NULL, '/finance/refundFund/rules', NULL, NULL, NULL, 'YES', 'YES', 'YES',
       1, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @REFUND_FUND_RULES_BUTTON
);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @REFUND_FUND_RULES_SAVE_BUTTON, '-1', @REFUND_FUND_MENU, '规则保存', 'financeRefundFundRulesSave', 'FinRefundFundRulesSave',
       'BUTTON', @FINANCE_MODULE, NULL, '/finance/refundFund/rules/save', NULL, NULL, NULL, 'YES', 'YES', 'YES',
       2, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @REFUND_FUND_RULES_SAVE_BUTTON
);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @REFUND_FUND_LOG_BUTTON, '-1', @MEMBER_USER_PARENT, '退款金明细', 'memberRefundFundLogPage', 'MemRefundFundLog',
       'BUTTON', @MEMBER_MODULE, NULL, '/member/refundFund/log/page', NULL, NULL, NULL, 'YES', 'YES', 'YES',
       30, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @REFUND_FUND_LOG_BUTTON
);

-- 超管菜单/按钮授权。
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068131300000000821', '-1', @SUPER_ROLE, @REFUND_FUND_MENU, 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068131300000000801","buttonInfo":["2068131300000000802","2068131300000000803"]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @REFUND_FUND_MENU
      AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068131300000000822', '-1', @SUPER_ROLE, '/finance/refundFund/rules', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/refundFund/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/refundFund/rules'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068131300000000823', '-1', @SUPER_ROLE, '/finance/refundFund/rules/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/refundFund/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/refundFund/rules/save'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068131300000000824', '-1', @SUPER_ROLE, '/member/refundFund/log/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/refundFund/log/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/refundFund/log/page'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', @REFUND_FUND_LOG_BUTTON)
WHERE `OBJECT_ID` = @SUPER_ROLE
  AND `TARGET_ID` = @MEMBER_USER_MENU
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND @MEMBER_USER_MENU IS NOT NULL
  AND JSON_SEARCH(`EXT_JSON`, 'one', @REFUND_FUND_LOG_BUTTON, NULL, '$.buttonInfo') IS NULL;
