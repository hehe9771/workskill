-- ============================================================
-- 青蓝集团分配系统 - 替换 agent/分销模块
-- 包含：招商管理、订单分配、业绩阶梯、订金对赌、权益配置
-- 日期：2026-06-26
-- ============================================================

-- ============================================================
-- 1. 角色类型定义表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_role_type` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `type_code` varchar(32) NOT NULL COMMENT '类型编码: shareholder/cofounder/branch/agent/investment/mall/logistics',
    `type_name` varchar(64) NOT NULL COMMENT '类型名称: 股东/联创/分公司/代理/招商服务中心/商城推广/仓储配送',
    `has_region` varchar(8) DEFAULT 'NO' COMMENT '是否有区域',
    `has_ladder` varchar(8) DEFAULT 'NO' COMMENT '是否有业绩阶梯',
    `in_mall_chain` varchar(8) DEFAULT 'NO' COMMENT '参与商城链',
    `in_biz_chain` varchar(8) DEFAULT 'NO' COMMENT '参与招商链',
    `in_delivery_chain` varchar(8) DEFAULT 'NO' COMMENT '参与配送链',
    `in_cloud_warehouse` varchar(8) DEFAULT 'NO' COMMENT '支持云仓',
    `icon` varchar(64) DEFAULT NULL COMMENT '图标',
    `description` varchar(512) DEFAULT NULL COMMENT '描述',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色类型定义';

-- ============================================================
-- 2. 角色层级定义表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_role_level` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `type_id` varchar(20) NOT NULL COMMENT '角色类型ID',
    `level_code` varchar(32) NOT NULL COMMENT '层级编码',
    `level_name` varchar(64) NOT NULL COMMENT '层级名称',
    `region_granularity` varchar(32) DEFAULT NULL COMMENT '区域粒度: province/city/district',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_role_level_type` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色层级定义';

-- ============================================================
-- 3. 招商角色实例表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_role` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL COMMENT '业务单号',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `user_name` varchar(64) DEFAULT NULL COMMENT '用户姓名',
    `type_id` varchar(20) NOT NULL COMMENT '角色类型ID',
    `level_id` varchar(20) NOT NULL COMMENT '角色层级ID',
    `referrer_role_id` varchar(20) DEFAULT NULL COMMENT '推荐人角色ID',
    `province` varchar(64) DEFAULT NULL COMMENT '省',
    `city` varchar(64) DEFAULT NULL COMMENT '市',
    `district` varchar(64) DEFAULT NULL COMMENT '区',
    `receivable_amount` decimal(12,2) DEFAULT 0.00 COMMENT '应收金额',
    `received_amount` decimal(12,2) DEFAULT 0.00 COMMENT '实收金额',
    `biz_nature` varchar(32) DEFAULT 'user_apply' COMMENT '来源: user_apply/admin_create/user_gift',
    `status` varchar(32) DEFAULT 'pending' COMMENT '状态: active/pending/disabled',
    `ladder_key` varchar(64) DEFAULT NULL COMMENT '业绩阶梯标识',
    `ladder_plan_id` varchar(20) DEFAULT NULL COMMENT '业绩阶梯方案ID',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_biz_role_user` (`user_id`),
    KEY `idx_biz_role_type` (`type_id`),
    KEY `idx_biz_role_referrer` (`referrer_role_id`),
    KEY `idx_biz_role_order` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商角色实例';

-- ============================================================
-- 4. 角色支付记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_role_payment` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `pay_method` varchar(32) NOT NULL COMMENT '支付方式: wechat/alipay/bank/cash/balance/gift',
    `pay_amount` decimal(12,2) NOT NULL COMMENT '支付金额',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_role_payment_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色支付记录';

-- ============================================================
-- 5. 云仓库存表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_role_cloud_product` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `product_id` varchar(20) NOT NULL COMMENT '产品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '产品名称',
    `quantity` int DEFAULT 0 COMMENT '总量',
    `picked_quantity` int DEFAULT 0 COMMENT '已提数量',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_cloud_product_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='云仓库存';

-- ============================================================
-- 6. 分配规则分类表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_allocation_category` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `category_name` varchar(128) NOT NULL COMMENT '分类名称',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分配规则分类';

-- ============================================================
-- 7. 分配规则表（商城订单分配 + 招商分配 共用）
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_allocation_rule` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `category_id` varchar(20) DEFAULT NULL COMMENT '分类ID',
    `rule_name` varchar(128) NOT NULL COMMENT '规则名称',
    `rule_desc` varchar(512) DEFAULT NULL COMMENT '规则描述',
    `scenario` varchar(32) DEFAULT 'mall' COMMENT '场景: mall=商城订单 / biz=招商分配',
    `calc_basis` varchar(32) DEFAULT 'order' COMMENT '计算基础: order=订单金额 / received=实收金额',
    `product_id` varchar(20) DEFAULT NULL COMMENT '关联产品ID',
    `product_price` decimal(12,2) DEFAULT NULL COMMENT '产品单价',
    `product_unit` varchar(32) DEFAULT NULL COMMENT '产品单位',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_allocation_rule_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分配规则';

-- ============================================================
-- 8. 分配规则明细表（每个受益方的分配方式）
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_allocation_rule_item` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `rule_id` varchar(20) NOT NULL COMMENT '规则ID',
    `target_key` varchar(64) NOT NULL COMMENT '受益方标识: providerA/providerB/deliveryStation/deliveryWarehouse/agentDistrict/agentCity/agentProvince/shareholder/cofounder/branch/investment',
    `target_label` varchar(128) NOT NULL COMMENT '受益方名称',
    `alloc_type` varchar(32) NOT NULL COMMENT '分配类型: fixed/percent/percent_of_A/per_unit/disabled',
    `alloc_value` decimal(12,4) DEFAULT 0 COMMENT '分配值',
    `alloc_unit` varchar(32) DEFAULT NULL COMMENT '单位: 元/%',
    `enabled` varchar(8) DEFAULT 'YES' COMMENT '是否启用',
    `condition_desc` varchar(512) DEFAULT NULL COMMENT '条件描述',
    `mode_group` varchar(32) DEFAULT NULL COMMENT '推广模式分组: promoter/provider (仅商城场景)',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_allocation_item_rule` (`rule_id`),
    KEY `idx_allocation_item_target` (`target_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分配规则明细';

-- ============================================================
-- 9. 业绩阶梯表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_ladder` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `ladder_key` varchar(64) NOT NULL COMMENT '阶梯标识',
    `ladder_name` varchar(128) NOT NULL COMMENT '阶梯名称',
    `role_type_id` varchar(20) DEFAULT NULL COMMENT '适用角色类型',
    `role_level_id` varchar(20) DEFAULT NULL COMMENT '适用角色层级',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ladder_key` (`ladder_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业绩阶梯';

-- ============================================================
-- 10. 业绩阶梯方案表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_ladder_plan` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `ladder_id` varchar(20) NOT NULL COMMENT '阶梯ID',
    `plan_name` varchar(128) NOT NULL COMMENT '方案名称',
    `is_default` varchar(8) DEFAULT 'NO' COMMENT '是否默认方案',
    `calc_scope` varchar(32) DEFAULT 'all' COMMENT '业绩范围: all/mall_only/biz_only',
    `calc_method` varchar(32) DEFAULT 'monthly' COMMENT '计算方式: monthly/quarterly/total_amount',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_ladder_plan_ladder` (`ladder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业绩阶梯方案';

-- ============================================================
-- 11. 业绩阶梯档位表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_ladder_step` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `plan_id` varchar(20) NOT NULL COMMENT '方案ID',
    `step_name` varchar(64) NOT NULL COMMENT '档位名称: 入门/增长/优秀/卓越',
    `range_from` decimal(12,2) NOT NULL COMMENT '业绩区间起始',
    `range_to` decimal(12,2) DEFAULT NULL COMMENT '业绩区间结束(null表示无上限)',
    `ratio` decimal(12,4) DEFAULT 0 COMMENT '分配比率(%)',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_ladder_step_plan` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业绩阶梯档位';

-- ============================================================
-- 12. 订金对赌表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_deposit_bet` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL COMMENT '业务单号',
    `role_id` varchar(20) NOT NULL COMMENT '关联角色ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `user_name` varchar(64) DEFAULT NULL COMMENT '用户姓名',
    `role_type_id` varchar(20) DEFAULT NULL COMMENT '角色类型',
    `role_level_id` varchar(20) DEFAULT NULL COMMENT '角色层级',
    `date_from` date DEFAULT NULL COMMENT '开始日期',
    `date_to` date DEFAULT NULL COMMENT '结束日期',
    `mall_target` decimal(12,2) DEFAULT 0 COMMENT '商城业绩目标',
    `biz_target` decimal(12,2) DEFAULT 0 COMMENT '招商业绩目标',
    `mall_progress` decimal(12,2) DEFAULT 0 COMMENT '商城已完成',
    `biz_progress` decimal(12,2) DEFAULT 0 COMMENT '招商已完成',
    `debt_amount` decimal(12,2) DEFAULT 0 COMMENT '欠款金额',
    `deduct_amount` decimal(12,2) DEFAULT 0 COMMENT '业绩抵扣金额',
    `commission_enabled` varchar(8) DEFAULT 'YES' COMMENT '佣金计算开关',
    `failure_action` varchar(32) DEFAULT 'close' COMMENT '失败处理方式: close=关闭身份 / pay=补交欠款',
    `status` varchar(32) DEFAULT 'active' COMMENT '状态: active/success/failed/processed',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_deposit_bet_role` (`role_id`),
    KEY `idx_deposit_bet_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订金对赌';

-- ============================================================
-- 13. 对赌排除配置表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_bet_exclude` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `role_type_id` varchar(20) NOT NULL COMMENT '角色类型ID',
    `role_level_id` varchar(20) NOT NULL COMMENT '角色层级ID',
    `exclude_type` varchar(32) NOT NULL COMMENT '排除类型: product/biz_type',
    `exclude_target_id` varchar(64) NOT NULL COMMENT '排除目标ID(product_id或biz_type_code)',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_bet_exclude_role` (`role_type_id`, `role_level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对赌排除配置';

-- ============================================================
-- 14. 权益模板表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_benefit_template` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `role_type_id` varchar(20) NOT NULL COMMENT '角色类型ID',
    `role_level_id` varchar(20) NOT NULL COMMENT '角色层级ID',
    `enabled` varchar(8) DEFAULT 'YES' COMMENT '是否启用',
    `promoter_quota` int DEFAULT 0 COMMENT '推广商名额',
    `station_quota` int DEFAULT 0 COMMENT '配送站名额',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_benefit_template` (`role_type_id`, `role_level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益模板';

-- ============================================================
-- 15. 权益模板产品表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_benefit_template_product` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `template_id` varchar(20) NOT NULL COMMENT '模板ID',
    `product_id` varchar(20) NOT NULL COMMENT '产品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '产品名称',
    `quantity` int DEFAULT 0 COMMENT '数量',
    `is_optional` varchar(8) DEFAULT 'YES' COMMENT '是否可选',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_benefit_tpl_product` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益模板产品';

-- ============================================================
-- 16. 权益发放记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_benefit_grant` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL COMMENT '权益单号',
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `role_order_no` varchar(64) DEFAULT NULL COMMENT '关联招商角色单号',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `user_name` varchar(64) DEFAULT NULL COMMENT '用户姓名',
    `role_type_id` varchar(20) DEFAULT NULL COMMENT '角色类型',
    `role_level_id` varchar(20) DEFAULT NULL COMMENT '角色层级',
    `promoter_total` int DEFAULT 0 COMMENT '推广商名额总数',
    `promoter_opened` int DEFAULT 0 COMMENT '已开通推广商数',
    `station_total` int DEFAULT 0 COMMENT '配送站名额总数',
    `station_opened` int DEFAULT 0 COMMENT '已开通配送站数',
    `status` varchar(32) DEFAULT 'active' COMMENT '状态',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_benefit_grant_role` (`role_id`),
    KEY `idx_benefit_grant_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益发放记录';

-- ============================================================
-- 17. 权益产品提货记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_benefit_pick_record` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `grant_id` varchar(20) NOT NULL COMMENT '权益发放ID',
    `product_id` varchar(20) NOT NULL COMMENT '产品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '产品名称',
    `pick_quantity` int DEFAULT 0 COMMENT '提货数量',
    `status` varchar(32) DEFAULT 'active' COMMENT '状态',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_benefit_pick_grant` (`grant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益产品提货记录';

-- ============================================================
-- 18. 招商前置条件表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_pre_condition` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `role_type_id` varchar(20) NOT NULL COMMENT '目标角色类型ID',
    `role_level_id` varchar(20) NOT NULL COMMENT '目标角色层级ID',
    `condition_type` varchar(32) NOT NULL COMMENT '条件类型: purchased_product/has_role',
    `product_id` varchar(20) DEFAULT NULL COMMENT '需购买产品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '产品名称',
    `product_quantity` int DEFAULT 1 COMMENT '购买数量要求',
    `require_role_type_id` varchar(20) DEFAULT NULL COMMENT '前置角色类型ID',
    `require_role_level_id` varchar(20) DEFAULT NULL COMMENT '前置角色层级ID',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商前置条件';

-- ============================================================
-- 19. 收益流水表
-- ============================================================
CREATE TABLE IF NOT EXISTS `biz_earning_record` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `source_order_no` varchar(64) DEFAULT NULL COMMENT '来源订单号',
    `role_id` varchar(20) DEFAULT NULL COMMENT '角色ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `user_name` varchar(64) DEFAULT NULL COMMENT '用户姓名',
    `role_type_id` varchar(20) DEFAULT NULL COMMENT '角色类型',
    `role_level_id` varchar(20) DEFAULT NULL COMMENT '角色层级',
    `earn_amount` decimal(12,4) DEFAULT 0 COMMENT '收益金额',
    `earn_type` varchar(32) DEFAULT NULL COMMENT '收益类型: mall_order/biz_order/ladder_bonus',
    `status` varchar(32) DEFAULT 'pending' COMMENT '状态: pending/received',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_earning_role` (`role_id`),
    KEY `idx_earning_user` (`user_id`),
    KEY `idx_earning_order` (`source_order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收益流水';

-- ============================================================
-- 初始数据：角色类型定义
-- ============================================================
INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000001', '-1', 'shareholder', '股东', 'NO', 'NO', 'NO', 'YES', 'NO', 'NO', 'crown', '全局分红-199名股东按营业额分红', 1, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000001');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000002', '-1', 'cofounder', '联创', 'NO', 'NO', 'NO', 'YES', 'NO', 'NO', 'star', '全局分红-27名联创按营业额分红', 2, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000002');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000003', '-1', 'branch', '分公司', 'YES', 'NO', 'NO', 'YES', 'NO', 'NO', 'building-2', '区域管理-省分公司/市分公司', 3, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000003');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000004', '-1', 'agent', '代理', 'YES', 'YES', 'NO', 'YES', 'NO', 'YES', 'user-check', '区域代理-省/市/区县代理', 4, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000004');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000005', '-1', 'investment', '招商服务中心', 'YES', 'NO', 'NO', 'YES', 'NO', 'NO', 'briefcase', '服务区县拓展业务', 5, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000005');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000006', '-1', 'mall', '商城推广', 'NO', 'YES', 'YES', 'NO', 'NO', 'YES', 'shopping-cart', '推荐链-服务商/推广商', 6, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000006');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000007', '-1', 'logistics', '仓储配送', 'YES', 'NO', 'NO', 'NO', 'YES', 'NO', 'truck', '物流服务-仓储中心/配送站', 7, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000007');

-- ============================================================
-- 初始数据：角色层级定义
-- ============================================================
INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000001', '-1', '2067200100000000001', 'default', '股东', NULL, 1, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000001');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000002', '-1', '2067200100000000002', 'default', '联创', NULL, 2, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000002');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000003', '-1', '2067200100000000003', 'province', '省分公司', 'province', 3, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000003');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000004', '-1', '2067200100000000003', 'city', '市分公司', 'city', 4, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000004');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000005', '-1', '2067200100000000004', 'province', '省代理', 'province', 5, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000005');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000006', '-1', '2067200100000000004', 'city', '市代理', 'city', 6, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000006');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000007', '-1', '2067200100000000004', 'district', '区县代理', 'district', 7, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000007');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000008', '-1', '2067200100000000005', 'district', '区县招商中心', 'district', 8, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000008');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000009', '-1', '2067200100000000006', 'provider', '服务商', NULL, 9, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000009');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000010', '-1', '2067200100000000006', 'promoter', '推广商', NULL, 10, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000010');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000011', '-1', '2067200100000000007', 'warehouse', '仓储中心', 'district', 11, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000011');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000012', '-1', '2067200100000000007', 'station', '配送站', 'district', 12, 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000012');
