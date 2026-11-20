-- ============================================================
-- 业务分佣表结构（生产/本地安全迁移，可重复执行）
-- 日期：2026-07-10
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- helper: 列不存在则 ALTER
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

CALL ql_add_column_if_missing('shop_product', 'product_type', "varchar(32) DEFAULT 'WATER' COMMENT 'WATER/NON_WATER/SPECIAL' AFTER `status`");
CALL ql_add_column_if_missing('shop_product', 'first_order_limit', "varchar(8) DEFAULT 'N' COMMENT '首单限购Y/N' AFTER `product_type`");
CALL ql_add_column_if_missing('shop_product', 'first_order_red_packet', "varchar(8) DEFAULT 'N' COMMENT '首单红包Y/N' AFTER `first_order_limit`");
CALL ql_add_column_if_missing('shop_product', 'sign_times', "int DEFAULT 0 COMMENT '签到次数' AFTER `first_order_red_packet`");
CALL ql_add_column_if_missing('shop_product', 'balance_ratio', "int DEFAULT 93 COMMENT '红包余额比例%' AFTER `sign_times`");
CALL ql_add_column_if_missing('shop_product', 'voucher_ratio', "int DEFAULT 7 COMMENT '红包代金券比例%' AFTER `balance_ratio`");
CALL ql_add_column_if_missing('shop_product', 'purchase_eligibility', "varchar(32) DEFAULT 'ALL' COMMENT 'ALL/SERVICE_ALLIANCE_ONLY' AFTER `voucher_ratio`");
CALL ql_add_column_if_missing('shop_product', 'require_referrer', "varchar(8) DEFAULT 'N' COMMENT '需要盟主或服务商推荐Y/N' AFTER `purchase_eligibility`");
CALL ql_add_column_if_missing('shop_product', 'need_logistics', "varchar(8) DEFAULT 'Y' COMMENT '需要物流Y/N' AFTER `require_referrer`");
CALL ql_add_column_if_missing('shop_product', 'config_status', "varchar(16) DEFAULT 'CONFIGURED' COMMENT '配置状态' AFTER `need_logistics`");
CALL ql_add_column_if_missing('shop_product', 'repurchase_unlimited', "varchar(8) DEFAULT 'N' COMMENT '复购不限量Y/N' AFTER `config_status`");

CALL ql_add_column_if_missing('member_user_ext', 'merge_user_id', "varchar(20) DEFAULT NULL COMMENT '合并用户ID' AFTER `grade_id`");
CALL ql_add_column_if_missing('member_user_ext', 'remark', "varchar(500) DEFAULT NULL COMMENT '备注' AFTER `merge_user_id`");
CALL ql_add_column_if_missing('member_user_ext', 'special_identity', "varchar(32) DEFAULT NULL COMMENT '会员特殊身份' AFTER `remark`");
CALL ql_add_column_if_missing('member_user_ext', 'identity_tag', "varchar(32) DEFAULT NULL COMMENT '身份标签' AFTER `special_identity`");
CALL ql_add_column_if_missing('member_user_ext', 'region_province', "varchar(64) DEFAULT NULL COMMENT '管辖省' AFTER `identity_tag`");
CALL ql_add_column_if_missing('member_user_ext', 'region_city', "varchar(64) DEFAULT NULL COMMENT '管辖市' AFTER `region_province`");
CALL ql_add_column_if_missing('member_user_ext', 'region_district', "varchar(64) DEFAULT NULL COMMENT '管辖区县' AFTER `region_city`");
CALL ql_add_column_if_missing('member_user_ext', 'commission_calc_enabled', "varchar(8) DEFAULT 'Y' COMMENT '佣金计算开关Y/N' AFTER `region_district`");
CALL ql_add_column_if_missing('member_user_ext', 'voucher_balance', "decimal(12,2) DEFAULT 0.00 COMMENT '代金券余额' AFTER `commission_calc_enabled`");
CALL ql_add_column_if_missing('member_user_ext', 'bound_service_provider_id', "varchar(20) DEFAULT NULL COMMENT '绑定服务商' AFTER `voucher_balance`");

CALL ql_add_column_if_missing('shop_order', 'pay_type', "varchar(16) DEFAULT NULL COMMENT '支付方式10余额20微信30支付宝' AFTER `pay_status`");
CALL ql_add_column_if_missing('shop_order', 'order_source', "varchar(16) DEFAULT '10' COMMENT '订单来源' AFTER `pay_type`");
CALL ql_add_column_if_missing('shop_order', 'parent_order_id', "varchar(20) DEFAULT NULL COMMENT '转赠父订单ID' AFTER `order_source`");
CALL ql_add_column_if_missing('shop_order', 'third_party_no', "varchar(64) DEFAULT NULL COMMENT '第三方单号' AFTER `parent_order_id`");
CALL ql_add_column_if_missing('shop_order', 'transaction_id', "varchar(64) DEFAULT NULL COMMENT '支付交易号' AFTER `third_party_no`");
CALL ql_add_column_if_missing('shop_order', 'is_experience', "char(1) DEFAULT 'N' COMMENT '是否体验单Y/N' AFTER `transaction_id`");
CALL ql_add_column_if_missing('shop_order', 'is_deposit', "char(1) DEFAULT 'N' COMMENT '是否订金产品Y/N' AFTER `is_experience`");
CALL ql_add_column_if_missing('shop_order', 'is_pickup', "char(1) DEFAULT 'N' COMMENT '是否领取订单Y/N' AFTER `is_deposit`");
CALL ql_add_column_if_missing('shop_order', 'supplier_id', "varchar(20) DEFAULT NULL COMMENT '供应商ID' AFTER `is_pickup`");
CALL ql_add_column_if_missing('shop_order', 'supplier_name', "varchar(128) DEFAULT NULL COMMENT '供应商名称快照' AFTER `supplier_id`");
CALL ql_add_column_if_missing('shop_order', 'station_id', "varchar(20) DEFAULT NULL COMMENT '配送站ID' AFTER `supplier_name`");
CALL ql_add_column_if_missing('shop_order', 'station_name', "varchar(128) DEFAULT NULL COMMENT '配送站名称快照' AFTER `station_id`");
CALL ql_add_column_if_missing('shop_order', 'service_center_name', "varchar(128) DEFAULT NULL COMMENT '服务中心名称' AFTER `station_name`");
CALL ql_add_column_if_missing('shop_order', 'delivery_type', "varchar(8) DEFAULT '10' COMMENT '配送方式' AFTER `delivery_status`");
CALL ql_add_column_if_missing('shop_order', 'cash_amount', "decimal(12,2) DEFAULT 0.00 COMMENT '现金支付' AFTER `pay_amount`");

CREATE TABLE IF NOT EXISTS `shop_product_alloc_rule` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) NOT NULL,
    `order_type` varchar(16) NOT NULL COMMENT 'FIRST/REPURCHASE/ANY',
    `role_code` varchar(64) NOT NULL,
    `scene_type` varchar(16) DEFAULT NULL,
    `alloc_type` varchar(16) NOT NULL COMMENT 'PERCENT/FIXED/NONE',
    `alloc_value` decimal(12,4) DEFAULT NULL,
    `fixed_amount` decimal(12,2) DEFAULT NULL,
    `refer_rate` decimal(12,4) DEFAULT NULL,
    `condition_type` varchar(32) DEFAULT 'NONE',
    `condition_value` decimal(12,2) DEFAULT NULL,
    `immediate_amount` decimal(12,2) DEFAULT NULL,
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_alloc_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品订单分配规则';

CREATE TABLE IF NOT EXISTS `shop_user_product_first` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `product_id` varchar(20) NOT NULL,
    `order_id` varchar(20) NOT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product_first` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户商品首单记录';

CREATE TABLE IF NOT EXISTS `shop_order_alloc_detail` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_id` varchar(20) NOT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `product_id` varchar(20) DEFAULT NULL,
    `beneficiary_user_id` varchar(20) DEFAULT NULL,
    `role_code` varchar(64) NOT NULL,
    `alloc_amount` decimal(12,2) NOT NULL,
    `settle_status` varchar(16) DEFAULT 'SETTLED',
    `remark` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order_alloc_order` (`order_id`),
    KEY `idx_order_alloc_beneficiary` (`beneficiary_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单分配明细';

CREATE TABLE IF NOT EXISTS `member_first_order_sign` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `order_id` varchar(20) NOT NULL,
    `product_id` varchar(20) NOT NULL,
    `total_sign_times` int NOT NULL,
    `signed_times` int DEFAULT 0,
    `total_balance_amount` decimal(12,2) NOT NULL,
    `granted_balance` decimal(12,2) DEFAULT 0.00,
    `total_voucher_amount` decimal(12,2) NOT NULL,
    `granted_voucher` decimal(12,2) DEFAULT 0.00,
    `status` varchar(16) DEFAULT 'ACTIVE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_first_sign_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首单签到红包';

CREATE TABLE IF NOT EXISTS `shop_investment_box_stat` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `total_boxes` decimal(12,2) DEFAULT 0.00,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_investment_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商中心累计箱数';

CREATE TABLE IF NOT EXISTS `delivery_station` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) DEFAULT NULL,
    `station_name` varchar(128) NOT NULL,
    `station_address` varchar(512) DEFAULT NULL,
    `latitude` decimal(10,6) DEFAULT NULL,
    `longitude` decimal(10,6) DEFAULT NULL,
    `status` varchar(16) DEFAULT 'ENABLE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站';

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
