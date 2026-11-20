-- ============================================================
-- P3 功能：区域人口、缺货记录、门店合作
-- 日期：2026-06-26
-- ============================================================

-- 1. 区域人口表（代理入门费计算）
CREATE TABLE IF NOT EXISTS `shop_config_region_population` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `region_code` varchar(64) DEFAULT NULL COMMENT '区域编码',
    `region_name` varchar(128) DEFAULT NULL COMMENT '区域名称',
    `region_level` varchar(32) DEFAULT NULL COMMENT '区域级别 province/city/district',
    `population` decimal(12,4) DEFAULT 0.0000 COMMENT '人口数量（万人）',
    `unit_price` decimal(12,2) DEFAULT 0.00 COMMENT '单价（元/万人）',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_region_pop` (`region_name`, `region_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域人口数据';

-- 2. 缺货记录表
CREATE TABLE IF NOT EXISTS `delivery_stock_shortage` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `shortage_type` varchar(32) DEFAULT NULL COMMENT '缺货主体类型 station/cloud_product',
    `owner_id` varchar(20) DEFAULT NULL COMMENT '配送站ID或云仓角色ID',
    `product_id` varchar(20) NOT NULL COMMENT '产品ID',
    `product_name` varchar(128) DEFAULT NULL COMMENT '产品名称',
    `shortage_quantity` int DEFAULT 0 COMMENT '缺货数量',
    `replenish_source` varchar(32) DEFAULT NULL COMMENT '补货来源 warehouse/factory/other_station',
    `expected_time` datetime DEFAULT NULL COMMENT '预计补货时间',
    `status` varchar(32) DEFAULT 'reported' COMMENT '状态 reported/replenishing/resolved/cancelled',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shortage_owner` (`owner_id`),
    KEY `idx_shortage_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缺货记录';

-- 3. 门店合作主表
CREATE TABLE IF NOT EXISTS `store_partner` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `store_name` varchar(128) DEFAULT NULL COMMENT '门店名称',
    `store_address` varchar(256) DEFAULT NULL COMMENT '门店地址',
    `contact_name` varchar(64) DEFAULT NULL COMMENT '联系人',
    `contact_phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
    `prepaid_amount` decimal(12,2) DEFAULT 100000.00 COMMENT '预付金额',
    `granted_points` decimal(12,2) DEFAULT 0.00 COMMENT '已发放积分',
    `used_points` decimal(12,2) DEFAULT 0.00 COMMENT '已使用积分',
    `status` varchar(32) DEFAULT 'pending' COMMENT '状态 pending/active/frozen/closed',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店合作';

-- 4. 门店积分流水表
CREATE TABLE IF NOT EXISTS `store_partner_points_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `partner_id` varchar(20) NOT NULL COMMENT '合作门店ID',
    `change_type` varchar(32) DEFAULT NULL COMMENT '变动类型 grant/use/return/expire',
    `change_amount` decimal(12,2) DEFAULT 0.00 COMMENT '变动金额',
    `current_balance` decimal(12,2) DEFAULT 0.00 COMMENT '当前余额',
    `order_id` varchar(20) DEFAULT NULL COMMENT '关联订单ID',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_points_log_partner` (`partner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店积分流水';
