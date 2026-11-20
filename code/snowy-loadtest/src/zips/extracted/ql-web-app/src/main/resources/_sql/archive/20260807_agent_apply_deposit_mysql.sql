-- ============================================================
-- 区域代理申请订金：biz_role 字段 + AGENT_DEPOSIT 配置 + 财务订金管理菜单/权限
-- 日期：2026-08-07
-- mysql --host=127.0.0.1 --port=3306 --user=root --password=123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260807_agent_apply_deposit_mysql.sql
-- 注意：2067110200000000010 已被「资金池管理」占用，订金管理菜单使用 2067110200000000011
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @CU = '1543837863788879871';
SET @FINANCE_MODULE = '2067110100000000001' COLLATE utf8mb4_general_ci;
SET @MENU_DEPOSIT = '2067110200000000011' COLLATE utf8mb4_general_ci;
SET @BTN_CONFIRM = '2067200700000000011' COLLATE utf8mb4_general_ci;
SET @BTN_REFUND = '2067200700000000012' COLLATE utf8mb4_general_ci;
SET @SUPER_ROLE = '1570687866138206208' COLLATE utf8mb4_general_ci;

-- -------------------- biz_role 增量字段（幂等） --------------------
DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_column_if_missing('biz_role', 'apply_intro',
    "varchar(500) NULL COMMENT '申请介绍' AFTER `remark`");
CALL ql_add_column_if_missing('biz_role', 'deposit_amount',
    "decimal(18,2) NULL COMMENT '订金快照' AFTER `apply_intro`");
CALL ql_add_column_if_missing('biz_role', 'finance_confirm_status',
    "varchar(20) NULL DEFAULT 'none' COMMENT 'none/confirmed/refunded' AFTER `deposit_amount`");
CALL ql_add_column_if_missing('biz_role', 'finance_confirm_time',
    "datetime NULL COMMENT '财务确认时间' AFTER `finance_confirm_status`");
CALL ql_add_column_if_missing('biz_role', 'finance_confirm_user',
    "varchar(20) NULL COMMENT '财务确认人' AFTER `finance_confirm_time`");
CALL ql_add_column_if_missing('biz_role', 'audit_remark',
    "varchar(500) NULL COMMENT '业务审核备注' AFTER `finance_confirm_user`");
CALL ql_add_column_if_missing('biz_role', 'refund_status',
    "varchar(20) NULL DEFAULT 'none' COMMENT 'none/pending/done' AFTER `audit_remark`");
CALL ql_add_column_if_missing('biz_role', 'refund_time',
    "datetime NULL COMMENT '退款时间' AFTER `refund_status`");
CALL ql_add_column_if_missing('biz_role', 'refund_operator',
    "varchar(20) NULL COMMENT '退款操作人' AFTER `refund_time`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

-- -------------------- 占坑查询辅助索引（幂等） --------------------
SET @idx_exists := (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND INDEX_NAME = 'idx_biz_role_agent_region'
);
SET @idx_ddl := IF(@idx_exists = 0,
    'CREATE INDEX `idx_biz_role_agent_region` ON `biz_role` (`beneficiary_code`, `province`, `city`, `district`, `status`)',
    'SELECT 1');
PREPARE idx_stmt FROM @idx_ddl;
EXECUTE idx_stmt;
DEALLOCATE PREPARE idx_stmt;

-- -------------------- 订金配置种子 --------------------
INSERT INTO `shop_config_setting` (`id`, `tenant_id`, `set_key`, `set_value`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200700000000001', '-1', 'AGENT_DEPOSIT',
       '{"province":50000,"city":20000,"district":5000}',
       'NOT_DELETE', NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `shop_config_setting`
    WHERE `set_key` = 'AGENT_DEPOSIT'
      AND (`delete_flag` = 'NOT_DELETE' OR `delete_flag` IS NULL)
);

-- -------------------- 财务菜单：订金管理 --------------------
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @MENU_DEPOSIT, '-1', '0', CONVERT(UNHEX('E8AEA2E98791E7AEA1E79086') USING utf8mb4), 'financeAgentDeposit', 'FinAgentDeposit',
       'MENU', @FINANCE_MODULE, 'MENU', '/finance/agentDeposit', 'finance/agentDeposit/index',
       'account-book-outlined', NULL, 'YES', 'YES', 'YES', 32, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_DEPOSIT);

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_CONFIRM, '-1', @MENU_DEPOSIT, CONVERT(UNHEX('E7A1AEE8AEA4E588B0E8B4A6') USING utf8mb4), NULL, 'financeAgentDepositConfirm',
       'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @BTN_CONFIRM);

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_REFUND, '-1', @MENU_DEPOSIT, CONVERT(UNHEX('E98080E6ACBE') USING utf8mb4), NULL, 'financeAgentDepositRefund',
       'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @BTN_REFUND);

-- -------------------- 超管菜单/按钮授权 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200700000000110', '-1', @SUPER_ROLE, @MENU_DEPOSIT, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_DEPOSIT, '","buttonInfo":["', @BTN_CONFIRM, '","', @BTN_REFUND, '"]}')
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200700000000110');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200700000000111', '-1', @SUPER_ROLE, @BTN_CONFIRM, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_DEPOSIT, '","buttonInfo":["', @BTN_CONFIRM, '"]}')
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200700000000111');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200700000000112', '-1', @SUPER_ROLE, @BTN_REFUND, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_DEPOSIT, '","buttonInfo":["', @BTN_REFUND, '"]}')
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200700000000112');

-- -------------------- API 权限：superAdmin=1570687866138206208 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067200700000000311' AS id, '-1' AS tenant, @SUPER_ROLE AS role_id,
           '/finance/agentDeposit/confirm' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/finance/agentDeposit/confirm","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
    UNION ALL
    SELECT '2067200700000000312', '-1', @SUPER_ROLE,
           '/finance/agentDeposit/refund', 'SYS_ROLE_HAS_PERMISSION',
           '{"apiUrl":"/finance/agentDeposit/refund","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
