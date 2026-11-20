-- ============================================================
-- 生产 P0 热修复：配送站字段 / P3 租户列 / F10 缺表
-- 日期：2026-07-02
-- 可重复执行
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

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

-- -------------------- 1. 配送站列表页缺失字段 --------------------
CALL ql_add_column_if_missing('delivery_station', 'service_center_name', "varchar(256) DEFAULT NULL COMMENT '所属服务中心' AFTER `user_id`");
CALL ql_add_column_if_missing('delivery_station', 'business_status', "varchar(16) DEFAULT 'OPEN' COMMENT '营业状态 OPEN/REST' AFTER `service_center_name`");
CALL ql_add_column_if_missing('delivery_station', 'work_nature', "varchar(16) DEFAULT NULL COMMENT '工作性质 FULL_TIME/PART_TIME' AFTER `business_status`");
CALL ql_add_column_if_missing('delivery_station', 'gender', "varchar(8) DEFAULT NULL COMMENT '性别 M/F' AFTER `work_nature`");
CALL ql_add_column_if_missing('delivery_station', 'age', "int DEFAULT NULL COMMENT '年龄' AFTER `gender`");
CALL ql_add_column_if_missing('delivery_station', 'apply_status', "varchar(16) DEFAULT 'APPROVED' COMMENT '申请状态 PENDING/APPROVED/REJECTED' AFTER `age`");
CALL ql_add_column_if_missing('delivery_station', 'delivery_fee_switch', "varchar(8) DEFAULT 'Y' COMMENT '配送费开关 Y/N' AFTER `apply_status`");
CALL ql_add_column_if_missing('delivery_station', 'stock_show_flag', "varchar(8) DEFAULT 'N' COMMENT '小程序库存显示 Y/N' AFTER `delivery_fee_switch`");
CALL ql_add_column_if_missing('delivery_station', 'contact_phone', "varchar(32) DEFAULT NULL COMMENT '联系电话' AFTER `station_address`");
CALL ql_add_column_if_missing('delivery_station', 'service_radius', "decimal(8,2) DEFAULT NULL COMMENT '服务半径(公里)' AFTER `longitude`");
CALL ql_add_column_if_missing('delivery_station', 'sort_code', "int DEFAULT 0 COMMENT '排序' AFTER `service_radius`");

UPDATE `delivery_station`
SET `service_center_name` = COALESCE(`service_center_name`, '北京市朝阳区测试技术服务中心'),
    `business_status` = COALESCE(`business_status`, 'OPEN'),
    `work_nature` = COALESCE(`work_nature`, 'FULL_TIME'),
    `gender` = COALESCE(`gender`, 'M'),
    `age` = COALESCE(`age`, 35),
    `apply_status` = COALESCE(`apply_status`, 'APPROVED'),
    `delivery_fee_switch` = COALESCE(`delivery_fee_switch`, 'Y'),
    `stock_show_flag` = COALESCE(`stock_show_flag`, 'N')
WHERE `delete_flag` = 'NOT_DELETE';

-- -------------------- 2. P3 表补 tenant_id（多租户插件必需） --------------------
CALL ql_add_column_if_missing('delivery_stock_shortage', 'tenant_id', "varchar(20) DEFAULT '-1' COMMENT '租户ID' AFTER `id`");
CALL ql_add_column_if_missing('shop_config_region_population', 'tenant_id', "varchar(20) DEFAULT '-1' COMMENT '租户ID' AFTER `id`");
CALL ql_add_column_if_missing('store_partner', 'tenant_id', "varchar(20) DEFAULT '-1' COMMENT '租户ID' AFTER `id`");
CALL ql_add_column_if_missing('store_partner_points_log', 'tenant_id', "varchar(20) DEFAULT '-1' COMMENT '租户ID' AFTER `id`");

UPDATE `delivery_stock_shortage` SET `tenant_id` = '-1' WHERE `tenant_id` IS NULL;
UPDATE `shop_config_region_population` SET `tenant_id` = '-1' WHERE `tenant_id` IS NULL;
UPDATE `store_partner` SET `tenant_id` = '-1' WHERE `tenant_id` IS NULL;
UPDATE `store_partner_points_log` SET `tenant_id` = '-1' WHERE `tenant_id` IS NULL;

-- -------------------- 3. F10 缺表：多币种 + 押金退桶（仅结构，不改菜单） --------------------
CREATE TABLE IF NOT EXISTS `finance_currency_config` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `currency_code` varchar(32) NOT NULL COMMENT '货币编码',
    `currency_name` varchar(64) NOT NULL COMMENT '货币名称',
    `currency_symbol` varchar(16) DEFAULT NULL COMMENT '货币符号',
    `conversion_rate` decimal(12,4) DEFAULT 1.0000 COMMENT '换算比例',
    `doc_precision` int DEFAULT 2 COMMENT '小数精度',
    `allow_overdraft` varchar(8) DEFAULT 'N' COMMENT '允许透支 Y/N',
    `category` varchar(32) DEFAULT 'VIRTUAL' COMMENT '分类',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(16) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_currency_code` (`currency_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='货币配置';

CREATE TABLE IF NOT EXISTS `finance_currency_trade_flow` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `currency_code` varchar(32) NOT NULL COMMENT '货币编码',
    `change_amount` decimal(12,2) NOT NULL COMMENT '变动金额',
    `balance_after` decimal(12,2) NOT NULL COMMENT '变动后余额',
    `biz_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
    `biz_id` varchar(64) DEFAULT NULL COMMENT '业务ID',
    `trade_status` varchar(16) DEFAULT 'SUCCESS' COMMENT 'SUCCESS/FAILED',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_finance_currency_flow_user` (`user_id`, `currency_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='货币流水';

CREATE TABLE IF NOT EXISTS `member_deposit_bucket` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `product_id` varchar(20) NOT NULL COMMENT '押金商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `bucket_count` int DEFAULT 0 COMMENT '持有桶数',
    `status` varchar(16) DEFAULT 'NORMAL' COMMENT 'NORMAL/FROZEN',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_deposit_bucket` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员押金桶持有';

CREATE TABLE IF NOT EXISTS `member_deposit_return` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `product_id` varchar(20) NOT NULL COMMENT '押金商品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `return_count` int NOT NULL COMMENT '退桶数量',
    `return_amount` decimal(12,2) DEFAULT 0.00 COMMENT '退桶金额',
    `audit_status` varchar(8) DEFAULT '10' COMMENT '10待审/20通过/30拒绝',
    `audit_remark` varchar(512) DEFAULT NULL COMMENT '审核备注',
    `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_member_deposit_return_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='押金退桶申请';

INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067110200000000001', '-1', 'GOLD', '金币', 'G', 1.0000, 2, 'N', 'VIRTUAL', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `id` = '2067110200000000001');

-- -------------------- 4. API 权限（缺则补） --------------------
INSERT INTO `SYS_RELATION`
SELECT '2067110600000000201', '-1', '1570687866138206208', '/finance/currency/config/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/config/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110600000000201');

INSERT INTO `SYS_RELATION`
SELECT '2067110700000000208', '-1', '1570687866138206208', '/finance/currency/flow/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/currency/flow/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110700000000208');

INSERT INTO `SYS_RELATION`
SELECT '2067090600000000301', '-1', '1570687866138206208', '/member/deposit/return/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/deposit/return/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067090600000000301');

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
