-- ============================================================
-- 完整版 F10：同城配送 + 多币种 + 押金桶
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================

-- -------------------- 订单扩展：配送方式 --------------------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'delivery_type');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order` ADD COLUMN `delivery_type` varchar(8) DEFAULT ''10'' COMMENT ''10快递/20自提/30虚拟/50同城'' AFTER `delivery_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 商品扩展：押金 --------------------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'deposit_flag');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_product` ADD COLUMN `deposit_flag` varchar(8) DEFAULT ''N'' COMMENT ''是否押金商品 Y/N'' AFTER `freight_template_id`, ADD COLUMN `deposit_amount` decimal(12,2) DEFAULT NULL COMMENT ''单件押金金额'' AFTER `deposit_flag`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 同城配送：配送站 --------------------
CREATE TABLE IF NOT EXISTS `delivery_station` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `station_name` varchar(128) NOT NULL COMMENT '站点名称',
    `station_address` varchar(512) DEFAULT NULL COMMENT '站点地址',
    `contact_phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
    `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
    `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
    `service_radius` decimal(8,2) DEFAULT NULL COMMENT '服务半径(公里)',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(16) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='同城配送站';

-- -------------------- 同城配送：配送单 --------------------
CREATE TABLE IF NOT EXISTS `delivery_local_order` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '商城订单ID',
    `order_no` varchar(64) DEFAULT NULL COMMENT '商城订单号',
    `user_id` varchar(20) NOT NULL COMMENT '买家ID',
    `station_id` varchar(20) DEFAULT NULL COMMENT '配送站ID',
    `station_name` varchar(128) DEFAULT NULL COMMENT '配送站名称快照',
    `receiver_name` varchar(64) DEFAULT NULL COMMENT '收货人',
    `receiver_phone` varchar(32) DEFAULT NULL COMMENT '收货电话',
    `delivery_address` varchar(512) DEFAULT NULL COMMENT '收货地址',
    `quantity` int DEFAULT 1 COMMENT '商品总数',
    `delivery_status` varchar(8) DEFAULT '10' COMMENT '10待派单/20配送中/30已完成/50已取消',
    `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_delivery_local_order_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='同城配送单';

INSERT INTO `delivery_station` (`id`, `tenant_id`, `station_name`, `station_address`, `contact_phone`, `latitude`, `longitude`, `service_radius`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100300000000001', '-1', '朝阳水站', '北京市朝阳区建国路88号', '010-88886666', 39.908722, 116.397499, 5.00, 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_station` WHERE `id` = '2067100300000000001');

-- -------------------- 多币种：货币配置 --------------------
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

CREATE TABLE IF NOT EXISTS `finance_user_currency_account` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `currency_code` varchar(32) NOT NULL COMMENT '货币编码',
    `balance` decimal(12,2) DEFAULT 0.00 COMMENT '可用余额',
    `frozen_balance` decimal(12,2) DEFAULT 0.00 COMMENT '冻结余额',
    `status` varchar(16) DEFAULT 'NORMAL' COMMENT 'NORMAL/FROZEN',
    `last_trade_time` datetime DEFAULT NULL COMMENT '最后交易时间',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_user_currency` (`user_id`, `currency_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户货币账户';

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

INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067110200000000001', '-1', 'GOLD', '金币', 'G', 1.0000, 2, 'N', 'VIRTUAL', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `id` = '2067110200000000001');

-- -------------------- 押金桶 --------------------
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

-- -------------------- 菜单：配送站/同城订单 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067100100000000104', '2067100100000000105');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067100100000000005', '2067100100000000006');

INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000005', '-1', '0', '配送站', 'deliveryStation', 'DlvStation', 'MENU', '2067100100000000001', 'MENU', '/delivery/station', 'delivery/station/index', 'shop-outlined', NULL, 'YES', 'YES', 'YES', 40, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000006', '-1', '0', '同城订单', 'deliveryLocalOrder', 'DlvLocalOrd', 'MENU', '2067100100000000001', 'MENU', '/delivery/localOrder', 'delivery/localOrder/index', 'environment-outlined', NULL, 'YES', 'YES', 'YES', 50, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067100100000000104', '-1', '1570687866138206208', '2067100100000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067100100000000005","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067100100000000105', '-1', '1570687866138206208', '2067100100000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067100100000000006","buttonInfo":[]}');

-- -------------------- 菜单：财务模块/货币配置（使用独立 ID，不覆盖 F8 结算/充值/提现菜单） --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110100000000106', '2067110100000000107');
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067110100000000006';

INSERT INTO `SYS_RESOURCE` VALUES ('2067110100000000006', '-1', '0', '货币配置', 'financeCurrencyConfig', 'FinCurrency', 'MENU', '2067110100000000001', 'MENU', '/finance/currencyConfig', 'finance/currencyConfig/index', 'gold-outlined', NULL, 'YES', 'YES', 'YES', 15, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067110100000000106', '-1', '1570687866138206208', '2067110100000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000001","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067110100000000107', '-1', '1570687866138206208', '2067110100000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110100000000006","buttonInfo":[]}');

-- -------------------- 菜单：押金退桶审核 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067090100000000107');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067090100000000007');

INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000007', '-1', '0', '押金退桶审核', 'memberDepositReturn', 'MemDepRet', 'MENU', '2067090100000000001', 'MENU', '/member/depositReturn', 'member/depositReturn/index', 'inbox-outlined', NULL, 'YES', 'YES', 'YES', 60, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067090100000000107', '-1', '1570687866138206208', '2067090100000000007', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000007","buttonInfo":[]}');
