-- 会员列表 / 订单管理页生产热修复（可重复执行）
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

-- member_user_ext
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

-- shop_order
CALL ql_add_column_if_missing('shop_order', 'pay_type', "varchar(16) DEFAULT NULL COMMENT '支付方式10余额20微信30支付宝' AFTER `pay_status`");
CALL ql_add_column_if_missing('shop_order', 'order_source', "varchar(16) DEFAULT '10' COMMENT '10普通20积分' AFTER `pay_type`");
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
CALL ql_add_column_if_missing('shop_order', 'cash_amount', "decimal(12,2) DEFAULT 0.00 COMMENT '现金支付金额' AFTER `pay_amount`");
CALL ql_add_column_if_missing('shop_order', 'delivery_type', "varchar(8) DEFAULT '10' COMMENT '配送方式' AFTER `delivery_status`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
