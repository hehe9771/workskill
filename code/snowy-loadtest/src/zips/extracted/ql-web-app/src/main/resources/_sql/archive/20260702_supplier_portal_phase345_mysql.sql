-- 供应商门户 Phase3/4/5：商品审核字段、发货扩展、提现账户与提现单
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

SET @CU = '1543837863788879871';
SET @ROLE = '1570687866138206208';

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER //
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_def TEXT
)
BEGIN
    IF (SELECT COUNT(*) FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column) = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_def);
        PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

-- Phase3: 商品审核扩展
CALL ql_add_column_if_missing('shop_product', 'add_source', "varchar(16) DEFAULT 'PLATFORM' COMMENT 'PLATFORM/SUPPLIER' AFTER `supplier_id`");
CALL ql_add_column_if_missing('shop_product', 'audit_remark', "varchar(512) DEFAULT NULL COMMENT '审核备注' AFTER `add_source`");
CALL ql_add_column_if_missing('shop_product', 'audit_time', "datetime DEFAULT NULL COMMENT '审核时间' AFTER `audit_remark`");
CALL ql_add_column_if_missing('shop_product', 'audit_user', "varchar(20) DEFAULT NULL COMMENT '审核人' AFTER `audit_time`");

-- Phase4: 发货记录扩展
CALL ql_add_column_if_missing('shop_order_delivery', 'express_id', "varchar(20) DEFAULT NULL COMMENT '快递公司ID' AFTER `order_id`");
CALL ql_add_column_if_missing('shop_order_delivery', 'remark', "varchar(256) DEFAULT NULL COMMENT '发货备注' AFTER `express_no`");

-- Phase5: 供应商提现账户
CREATE TABLE IF NOT EXISTS `supplier_account` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `supplier_id` varchar(20) NOT NULL COMMENT '供应商ID',
    `account_type` varchar(16) NOT NULL DEFAULT 'BANK' COMMENT 'BANK/ALIPAY/WECHAT',
    `account_name` varchar(64) DEFAULT NULL COMMENT '户名',
    `bank_name` varchar(128) DEFAULT NULL COMMENT '开户行',
    `bank_card_no` varchar(32) DEFAULT NULL COMMENT '银行卡号',
    `alipay_account` varchar(64) DEFAULT NULL COMMENT '支付宝账号',
    `wechat_account` varchar(64) DEFAULT NULL COMMENT '微信号',
    `qrcode_url` varchar(512) DEFAULT NULL COMMENT '收款码',
    `is_default` varchar(8) DEFAULT 'N' COMMENT 'Y/N',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_supplier_account_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商提现账户';

-- Phase5: 供应商提现申请
CREATE TABLE IF NOT EXISTS `supplier_extract` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `supplier_id` varchar(20) NOT NULL COMMENT '供应商ID',
    `extract_no` varchar(64) NOT NULL COMMENT '提现单号',
    `account_id` varchar(20) DEFAULT NULL COMMENT '提现账户ID',
    `extract_type` varchar(16) DEFAULT 'BANK' COMMENT 'BANK/ALIPAY/WECHAT',
    `extract_price` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '申请金额',
    `service_fee` decimal(12,2) DEFAULT 0.00 COMMENT '手续费',
    `actual_money` decimal(12,2) DEFAULT 0.00 COMMENT '实到金额',
    `balance_before` decimal(12,2) DEFAULT 0.00 COMMENT '申请前余额',
    `balance_after` decimal(12,2) DEFAULT 0.00 COMMENT '申请后余额',
    `apply_status` varchar(16) DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
    `pay_status` varchar(16) DEFAULT 'WAIT' COMMENT 'WAIT/PROCESSING/COMPLETED',
    `supplier_mark` varchar(512) DEFAULT NULL COMMENT '供应商备注',
    `audit_user` varchar(20) DEFAULT NULL COMMENT '审核人',
    `audit_remark` varchar(512) DEFAULT NULL COMMENT '审核备注',
    `fail_msg` varchar(256) DEFAULT NULL COMMENT '驳回原因',
    `voucher_image` varchar(512) DEFAULT NULL COMMENT '打款凭证',
    `voucher_title` varchar(256) DEFAULT NULL COMMENT '打款说明',
    `pay_time` datetime DEFAULT NULL COMMENT '打款时间',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supplier_extract_no` (`extract_no`),
    KEY `idx_supplier_extract_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商提现申请';

CALL ql_add_column_if_missing('supplier_capital_log', 'extract_id', "varchar(20) DEFAULT NULL COMMENT '提现单ID' AFTER `order_no`");

-- 门户 API 权限
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000001', '-1', @ROLE, '/supplier/portal/product/on', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/on","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/on' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000002', '-1', @ROLE, '/supplier/portal/product/off', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/off","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/off' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000003', '-1', @ROLE, '/supplier/portal/product/categoryTree', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/categoryTree","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/categoryTree' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000004', '-1', @ROLE, '/supplier/portal/product/brandList', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/brandList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/brandList' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000005', '-1', @ROLE, '/supplier/portal/order/expressList', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/order/expressList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/order/expressList' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000006', '-1', @ROLE, '/supplier/portal/capital/account/list', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/account/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/account/list' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000007', '-1', @ROLE, '/supplier/portal/capital/account/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/account/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/account/save' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000008', '-1', @ROLE, '/supplier/portal/capital/withdraw/apply', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/withdraw/apply","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/withdraw/apply' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160200000000009', '-1', @ROLE, '/supplier/portal/capital/withdraw/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/withdraw/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/withdraw/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
