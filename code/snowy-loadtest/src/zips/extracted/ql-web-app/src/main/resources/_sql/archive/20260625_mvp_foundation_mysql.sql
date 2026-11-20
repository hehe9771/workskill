-- ============================================================
-- MVP 基础：商城配置 + 会员 + 订单 表结构 + 模块菜单 + 超管授权
-- 字符集 utf8mb4，请在客户端使用 --default-character-set=utf8mb4 执行
-- ============================================================

-- -------------------- 商城配置 --------------------
CREATE TABLE IF NOT EXISTS `shop_config_setting` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `set_key` varchar(64) NOT NULL COMMENT '配置键：STORE/TRADE',
    `set_value` text COMMENT 'JSON配置值',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shop_config_setting_key` (`tenant_id`,`set_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城KV配置';

CREATE TABLE IF NOT EXISTS `shop_config_return_address` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `contact_name` varchar(64) DEFAULT NULL COMMENT '联系人',
    `contact_phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
    `province` varchar(64) DEFAULT NULL COMMENT '省',
    `city` varchar(64) DEFAULT NULL COMMENT '市',
    `district` varchar(64) DEFAULT NULL COMMENT '区',
    `detail_address` varchar(500) DEFAULT NULL COMMENT '详细地址',
    `is_default` varchar(8) DEFAULT 'N' COMMENT '是否默认 Y/N',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退货地址';

-- -------------------- 会员 --------------------
CREATE TABLE IF NOT EXISTS `member_user_ext` (
    `id` varchar(20) NOT NULL COMMENT '主键，同client_user.id',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `balance` decimal(12,2) DEFAULT 0 COMMENT '余额',
    `points` int DEFAULT 0 COMMENT '积分',
    `grade_id` varchar(20) DEFAULT NULL COMMENT '等级ID',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员扩展';

CREATE TABLE IF NOT EXISTS `member_user_address` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `receiver_name` varchar(64) DEFAULT NULL COMMENT '收货人',
    `receiver_phone` varchar(32) DEFAULT NULL COMMENT '手机号',
    `province` varchar(64) DEFAULT NULL COMMENT '省',
    `city` varchar(64) DEFAULT NULL COMMENT '市',
    `district` varchar(64) DEFAULT NULL COMMENT '区',
    `detail_address` varchar(500) DEFAULT NULL COMMENT '详细地址',
    `is_default` varchar(8) DEFAULT 'N' COMMENT '默认 Y/N',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_member_address_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员收货地址';

CREATE TABLE IF NOT EXISTS `member_user_cart` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT 'C端用户ID',
    `product_id` varchar(20) NOT NULL COMMENT '商品ID',
    `sku_id` varchar(20) NOT NULL COMMENT 'SKU ID',
    `quantity` int DEFAULT 1 COMMENT '数量',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_member_cart_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- -------------------- 订单 --------------------
CREATE TABLE IF NOT EXISTS `shop_order` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_no` varchar(64) NOT NULL COMMENT '订单号',
    `user_id` varchar(20) DEFAULT NULL COMMENT '买家ID',
    `user_name` varchar(128) DEFAULT NULL COMMENT '买家昵称',
    `order_status` varchar(16) DEFAULT '10' COMMENT '10待付款20待发货30待收货40已完成50已取消',
    `pay_status` varchar(16) DEFAULT '10' COMMENT '10未付20已付',
    `delivery_status` varchar(16) DEFAULT '10' COMMENT '10未发20已发',
    `refund_status` varchar(16) DEFAULT '0' COMMENT '0无10申请中20已同意30已拒绝',
    `total_amount` decimal(12,2) DEFAULT 0 COMMENT '商品总额',
    `freight_amount` decimal(12,2) DEFAULT 0 COMMENT '运费',
    `discount_amount` decimal(12,2) DEFAULT 0 COMMENT '优惠金额',
    `pay_amount` decimal(12,2) DEFAULT 0 COMMENT '实付金额',
    `coupon_id` varchar(20) DEFAULT NULL COMMENT '优惠券ID',
    `coupon_amount` decimal(12,2) DEFAULT 0 COMMENT '券抵扣',
    `buyer_remark` varchar(500) DEFAULT NULL COMMENT '买家留言',
    `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
    `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
    `receipt_time` datetime DEFAULT NULL COMMENT '收货时间',
    `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shop_order_no` (`order_no`),
    KEY `idx_shop_order_user` (`user_id`),
    KEY `idx_shop_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城订单';

CREATE TABLE IF NOT EXISTS `shop_order_product` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '订单ID',
    `product_id` varchar(20) DEFAULT NULL COMMENT '商品ID',
    `sku_id` varchar(20) DEFAULT NULL COMMENT 'SKU ID',
    `product_name` varchar(255) DEFAULT NULL COMMENT '商品名称快照',
    `spec_desc` varchar(255) DEFAULT NULL COMMENT '规格快照',
    `main_image` varchar(500) DEFAULT NULL COMMENT '主图快照',
    `price` decimal(12,2) DEFAULT 0 COMMENT '单价快照',
    `quantity` int DEFAULT 1 COMMENT '数量',
    `total_amount` decimal(12,2) DEFAULT 0 COMMENT '小计',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order_product_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品明细';

CREATE TABLE IF NOT EXISTS `shop_order_address` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '订单ID',
    `receiver_name` varchar(64) DEFAULT NULL COMMENT '收货人',
    `receiver_phone` varchar(32) DEFAULT NULL COMMENT '手机号',
    `province` varchar(64) DEFAULT NULL COMMENT '省',
    `city` varchar(64) DEFAULT NULL COMMENT '市',
    `district` varchar(64) DEFAULT NULL COMMENT '区',
    `detail_address` varchar(500) DEFAULT NULL COMMENT '详细地址',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order_address_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单收货地址快照';

CREATE TABLE IF NOT EXISTS `shop_order_delivery` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '订单ID',
    `express_name` varchar(128) DEFAULT NULL COMMENT '物流公司',
    `express_no` varchar(128) DEFAULT NULL COMMENT '物流单号',
    `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order_delivery_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单发货记录';

CREATE TABLE IF NOT EXISTS `shop_order_refund` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '订单ID',
    `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `refund_type` varchar(16) DEFAULT 'REFUND_ONLY' COMMENT 'REFUND_ONLY仅退款 RETURN_REFUND退货退款',
    `refund_amount` decimal(12,2) DEFAULT 0 COMMENT '退款金额',
    `refund_reason` varchar(500) DEFAULT NULL COMMENT '退款原因',
    `refund_status` varchar(16) DEFAULT '10' COMMENT '10申请中20已同意30已拒绝',
    `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order_refund_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后单';

-- -------------------- 菜单：商城配置 206712 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067120100000000101','2067120100000000102','2067120100000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067120100000000001','2067120100000000002','2067120100000000003','2067120100000000004');

INSERT INTO `SYS_RESOURCE` VALUES ('2067120100000000001', '-1', NULL, '商城配置', 'shopConfigModule', 'shopConfigModule', 'MODULE', NULL, NULL, NULL, NULL, 'setting-outlined', '#1677FF', NULL, NULL, NULL, 35, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067120100000000002', '-1', '0', '商城设置', 'shopConfigStore', 'CfgStore01', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/store', 'shopconfig/store/index', 'shop-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067120100000000003', '-1', '0', '交易设置', 'shopConfigTrade', 'CfgTrade01', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/trade', 'shopconfig/trade/index', 'transaction-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067120100000000004', '-1', '0', '退货地址', 'shopConfigReturnAddress', 'CfgRetAddr', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/returnaddress', 'shopconfig/returnaddress/index', 'environment-outlined', NULL, 'YES', 'YES', 'YES', 30, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067120100000000101', '-1', '1570687866138206208', '2067120100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067120100000000102', '-1', '1570687866138206208', '2067120100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120100000000003","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067120100000000103', '-1', '1570687866138206208', '2067120100000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120100000000004","buttonInfo":[]}');

-- -------------------- 菜单：会员 206709 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067090100000000101','2067090100000000102');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067090100000000001','2067090100000000002','2067090100000000003');

INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000001', '-1', NULL, '会员', 'memberModule', 'memberModule', 'MODULE', NULL, NULL, NULL, NULL, 'user-outlined', '#1677FF', NULL, NULL, NULL, 36, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000002', '-1', '0', '会员列表', 'memberUser', 'MemUser001', 'MENU', '2067090100000000001', 'MENU', '/member/user', 'member/user/index', 'team-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000003', '-1', '0', '收货地址', 'memberAddress', 'MemAddr001', 'MENU', '2067090100000000001', 'MENU', '/member/address', 'member/address/index', 'home-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067090100000000101', '-1', '1570687866138206208', '2067090100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067090100000000102', '-1', '1570687866138206208', '2067090100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000003","buttonInfo":[]}');

-- -------------------- 菜单：订单 206708 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067080100000000101','2067080100000000102','2067080100000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067080100000000001','2067080100000000002','2067080100000000003','2067080100000000004');

INSERT INTO `SYS_RESOURCE` VALUES ('2067080100000000001', '-1', NULL, '订单', 'orderModule', 'orderModule', 'MODULE', NULL, NULL, NULL, NULL, 'file-text-outlined', '#1677FF', NULL, NULL, NULL, 37, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067080100000000002', '-1', '0', '订单管理', 'orderManage', 'OrdManage1', 'MENU', '2067080100000000001', 'MENU', '/order/manage', 'order/manage/index', 'profile-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067080100000000003', '-1', '0', '售后管理', 'orderRefund', 'OrdRefund1', 'MENU', '2067080100000000001', 'MENU', '/order/refund', 'order/refund/index', 'customer-service-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067080100000000004', '-1', '0', '订单详情', 'orderManageDetail', 'OrdDetail1', 'MENU', '2067080100000000001', 'MENU', '/order/manage/detail', 'order/manage/detail', 'file-search-outlined', NULL, 'NO', 'YES', 'YES', 99, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067080100000000101', '-1', '1570687866138206208', '2067080100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067080100000000002","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067080100000000102', '-1', '1570687866138206208', '2067080100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067080100000000003","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067080100000000103', '-1', '1570687866138206208', '2067080100000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067080100000000004","buttonInfo":[]}');
