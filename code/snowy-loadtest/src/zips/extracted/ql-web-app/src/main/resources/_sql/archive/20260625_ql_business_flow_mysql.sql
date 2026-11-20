-- 青蓝业务全流程：商品业务字段、分配规则、首单记录、签到、测试种子数据
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

-- -------------------- 商品业务扩展字段 --------------------
ALTER TABLE `shop_product`
    ADD COLUMN `product_type` varchar(32) DEFAULT 'WATER' COMMENT 'WATER/NON_WATER/SPECIAL' AFTER `status`;
ALTER TABLE `shop_product`
    ADD COLUMN `first_order_limit` varchar(8) DEFAULT 'N' COMMENT '首单限购Y/N' AFTER `product_type`;
ALTER TABLE `shop_product`
    ADD COLUMN `first_order_red_packet` varchar(8) DEFAULT 'N' COMMENT '首单红包Y/N' AFTER `first_order_limit`;
ALTER TABLE `shop_product`
    ADD COLUMN `sign_times` int DEFAULT 0 COMMENT '签到次数' AFTER `first_order_red_packet`;
ALTER TABLE `shop_product`
    ADD COLUMN `balance_ratio` int DEFAULT 93 COMMENT '红包余额比例%' AFTER `sign_times`;
ALTER TABLE `shop_product`
    ADD COLUMN `voucher_ratio` int DEFAULT 7 COMMENT '红包代金券比例%' AFTER `balance_ratio`;
ALTER TABLE `shop_product`
    ADD COLUMN `purchase_eligibility` varchar(32) DEFAULT 'ALL' COMMENT 'ALL/SERVICE_ALLIANCE_ONLY' AFTER `voucher_ratio`;
ALTER TABLE `shop_product`
    ADD COLUMN `require_referrer` varchar(8) DEFAULT 'N' COMMENT '需要盟主或服务商推荐Y/N' AFTER `purchase_eligibility`;
ALTER TABLE `shop_product`
    ADD COLUMN `need_logistics` varchar(8) DEFAULT 'Y' COMMENT '需要物流Y/N' AFTER `require_referrer`;
ALTER TABLE `shop_product`
    ADD COLUMN `config_status` varchar(16) DEFAULT 'CONFIGURED' COMMENT '配置状态' AFTER `need_logistics`;
ALTER TABLE `shop_product`
    ADD COLUMN `repurchase_unlimited` varchar(8) DEFAULT 'N' COMMENT '复购不限量Y/N' AFTER `config_status`;

-- -------------------- 会员扩展：区域/代金券/佣金开关 --------------------
ALTER TABLE `member_user_ext`
    ADD COLUMN `region_province` varchar(64) DEFAULT NULL COMMENT '管辖省' AFTER `identity_tag`;
ALTER TABLE `member_user_ext`
    ADD COLUMN `region_city` varchar(64) DEFAULT NULL COMMENT '管辖市' AFTER `region_province`;
ALTER TABLE `member_user_ext`
    ADD COLUMN `region_district` varchar(64) DEFAULT NULL COMMENT '管辖区县' AFTER `region_city`;
ALTER TABLE `member_user_ext`
    ADD COLUMN `commission_calc_enabled` varchar(8) DEFAULT 'Y' COMMENT '佣金计算开关Y/N' AFTER `region_district`;
ALTER TABLE `member_user_ext`
    ADD COLUMN `voucher_balance` decimal(12,2) DEFAULT 0.00 COMMENT '代金券余额' AFTER `commission_calc_enabled`;
ALTER TABLE `member_user_ext`
    ADD COLUMN `bound_service_provider_id` varchar(20) DEFAULT NULL COMMENT '绑定服务商(配送站/盟主)' AFTER `voucher_balance`;

-- -------------------- 商品分配规则 --------------------
CREATE TABLE IF NOT EXISTS `shop_product_alloc_rule` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) NOT NULL,
    `order_type` varchar(16) NOT NULL COMMENT 'FIRST/REPURCHASE/ANY',
    `role_code` varchar(64) NOT NULL COMMENT '分配角色编码',
    `scene_type` varchar(16) DEFAULT NULL COMMENT 'REFERRER场景1/ALLIANCE场景2/NULL系统角色',
    `alloc_type` varchar(16) NOT NULL COMMENT 'PERCENT/FIXED/NONE',
    `alloc_value` decimal(12,4) DEFAULT NULL COMMENT '比例值',
    `fixed_amount` decimal(12,2) DEFAULT NULL COMMENT '固定金额',
    `refer_rate` decimal(12,4) DEFAULT NULL COMMENT '从推荐人佣金抽取比例',
    `condition_type` varchar(32) DEFAULT 'NONE' COMMENT 'NONE/CUMULATIVE_BOXES',
    `condition_value` decimal(12,2) DEFAULT NULL,
    `immediate_amount` decimal(12,2) DEFAULT NULL COMMENT '条件未达成时立即发放部分',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_alloc_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品订单分配规则';

-- -------------------- 用户商品首单记录 --------------------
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

-- -------------------- 订单分配明细 --------------------
CREATE TABLE IF NOT EXISTS `shop_order_alloc_detail` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_id` varchar(20) NOT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `product_id` varchar(20) DEFAULT NULL,
    `beneficiary_user_id` varchar(20) DEFAULT NULL,
    `role_code` varchar(64) NOT NULL,
    `alloc_amount` decimal(12,2) NOT NULL,
    `settle_status` varchar(16) DEFAULT 'SETTLED' COMMENT 'SETTLED/PENDING/INVALID',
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

-- -------------------- 首单签到红包 --------------------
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
    `status` varchar(16) DEFAULT 'ACTIVE' COMMENT 'ACTIVE/COMPLETED',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_first_sign_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首单签到红包';

-- -------------------- 招商中心累计箱数 --------------------
CREATE TABLE IF NOT EXISTS `shop_investment_box_stat` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL COMMENT '招商中心用户ID',
    `total_boxes` decimal(12,2) DEFAULT 0.00,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_investment_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商中心累计箱数';
