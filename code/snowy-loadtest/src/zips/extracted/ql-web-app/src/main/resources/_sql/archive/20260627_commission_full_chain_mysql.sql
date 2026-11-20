-- ============================================================
-- 完整佣金测试链（修正列名版本）
-- 1. 增强服务商/代理商角色
-- 2. 完整商品分佣规则（推荐人+收货地址双维度）
-- 3. 随机订单（含推荐人、收货地址多样化）
-- 4. 每条订单佣金计算
-- 日期：2026-06-27
-- ============================================================

-- ============================
-- 第一步：增强角色体系
-- ============================

-- 1.1 深圳市代理
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000501', 'agent_sz', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '深圳代理', '深圳代理', '男', '13800000020', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000501', '2067200100000000501', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000501', '-1', 0, 0, 'CITY_AGENT', '广东省', '深圳市', NULL, 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `province`, `city`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000501', '-1', 'BIZ20260627051', '2067200100000000501', '深圳代理', '2067200100000000004', '2067200200000000006', '广东省', '深圳市', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.2 南山区代理
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000502', 'agent_ns', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '南山代理', '南山代理', '女', '13800000021', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000502', '2067200100000000502', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000502', '-1', 0, 0, 'DISTRICT_AGENT', '广东省', '深圳市', '南山区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `province`, `city`, `district`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000502', '-1', 'BIZ20260627052', '2067200100000000502', '南山代理', '2067200100000000004', '2067200200000000007', '广东省', '深圳市', '南山区', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.3 白云区代理
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000503', 'agent_by', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '白云代理', '白云代理', '男', '13800000022', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000503', '2067200100000000503', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000503', '-1', 0, 0, 'DISTRICT_AGENT', '广东省', '广州市', '白云区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `province`, `city`, `district`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000503', '-1', 'BIZ20260627053', '2067200100000000503', '白云代理', '2067200100000000004', '2067200200000000007', '广东省', '广州市', '白云区', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.4 深圳服务商
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000504', 'service_sz', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '服务商深圳', '服务商深圳', '男', '13800000023', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000504', '2067200100000000504', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000504', '-1', 0, 0, 'SERVICE_PROVIDER', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000504', '-1', 'BIZ20260627054', '2067200100000000504', '服务商深圳', '2067200100000000006', '2067200200000000009', 39800, 39800, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.5 深圳盟主（深圳服务商下级）
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000505', 'alliance_sz', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '盟主深圳', '盟主深圳', '女', '13800000024', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000505', '2067200100000000505', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `bound_service_provider_id`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000505', '-1', 0, 0, 'ALLIANCE_LEADER', '2067200100000000504', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000505', '-1', 'BIZ20260627055', '2067200100000000505', '盟主深圳', '2067200100000000006', '2067200200000000010', '2067200300000000504', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200200000000505', '-1', '2067200100000000505', '2067200100000000504', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.6 推广员乙（服务商D的下级）
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000506', 'promoter_02', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推广员乙', '推广员乙', '女', '13900200002', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000506', '2067200100000000506', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `bound_service_provider_id`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000506', '-1', 0, 0, 'PROMOTER', '2067200100000000004', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200200000000506', '-1', '2067200100000000506', '2067200100000000004', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 1.7 配送站（修正列名：无province/city/district，用station_address）
INSERT IGNORE INTO `delivery_station` (`id`, `tenant_id`, `user_id`, `station_name`, `station_address`, `latitude`, `longitude`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067100200000000002', '-1', '2067200100000000008', '南山配送站', '深圳市南山区科技园路100号', 22.543100, 113.949000, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067100200000000003', '-1', '2067200100000000008', '白云配送站', '广州市白云区白云大道200号', 23.159000, 113.264000, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第二步：补全商品分佣规则
-- ============================
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `alloc_type`, `alloc_value`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000051', '-1', '2065840100000000001', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 11, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000052', '-1', '2065840100000000001', 'ANY', 'DISTRICT_AGENT', 'PERCENT', 1.0000, 12, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `fixed_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000053', '-1', '2065840100000000001', 'ANY', 'DIRECT_REFERRER', 'ALLIANCE', 'FIXED', 3.00, 24, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000054', '-1', '2065840100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'ALLIANCE', 'FIXED', 1.00, 25, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `alloc_type`, `alloc_value`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000055', '-1', '2065840100000000002', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 5, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000056', '-1', '2065840100000000002', 'ANY', 'DISTRICT_AGENT', 'PERCENT', 1.0000, 6, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000057', '-1', '2065840100000000003', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 5, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000058', '-1', '2065840100000000003', 'ANY', 'DISTRICT_AGENT', 'PERCENT', 1.0000, 6, 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第三步：补充消费者
-- ============================
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000601', 'buyer_ns1', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '南山买家01', '南山居民A', '男', '13900400001', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000602', 'buyer_ns2', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '南山买家02', '南山居民B', '女', '13900400002', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000603', 'buyer_by1', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '白云买家01', '白云居民A', '男', '13900400003', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000604', 'buyer_dg1', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '东莞买家02', '东莞居民B', '女', '13900400004', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000605', 'buyer_gz4', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '广州用户04', '广州居民D', '男', '13900400005', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000606', 'buyer_sz3', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '深圳用户03', '深圳居民C', '女', '13900400006', 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
SELECT CONCAT('206720030', LPAD(SUBSTRING(id, 10), 12, '0')), id, 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM `client_user` WHERE id IN ('2067200100000000601','2067200100000000602','2067200100000000603','2067200100000000604','2067200100000000605','2067200100000000606');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000601', '-1', 200, 500, '广东省', '深圳市', '南山区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000602', '-1', 150, 300, '广东省', '深圳市', '南山区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000603', '-1', 80, 100, '广东省', '广州市', '白云区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000604', '-1', 120, 200, '广东省', '东莞市', NULL, 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000605', '-1', 90, 150, '广东省', '广州市', '天河区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000606', '-1', 180, 400, '广东省', '深圳市', '福田区', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第四步：推荐人关系
-- ============================
INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
-- 白云买家01 → 推广员甲 → 服务商D
('2067200200000000601', '-1', '2067200100000000603', '2067200100000000301', 2, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 南山买家02 → 服务商深圳
('2067200200000000602', '-1', '2067200100000000602', '2067200100000000504', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 深圳用户03 → 盟主深圳 → 服务商深圳
('2067200200000000603', '-1', '2067200100000000606', '2067200100000000505', 2, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第五步：生成13条随机订单
-- ============================

-- ORD101: 广州04首购 → 无推荐人 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000101', '-1', 'ORD202606270101', '2067200100000000605', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000101', '-1', '2067080200000000101', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000101', '-1', '2067080200000000101', '广州用户04', '13900400005', '广东省', '广州市', '天河区', '龙口西路88号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD102: 推荐01首购 → 服务商D推荐 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000102', '-1', 'ORD202606270102', '2067200100000000201', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000102', '-1', '2067080200000000102', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000102', '-1', '2067080200000000102', '推荐用户01', '13900100001', '广东省', '广州市', '天河区', '天河路200号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD103: 买家F复购×2 → 服务商D推荐 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000103', '-1', 'ORD202606270103', '2067200100000000006', '20', '20', '10', 59.60, 59.60, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000103', '-1', '2067080200000000103', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 29.80, 2, 59.60, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000103', '-1', '2067080200000000103', '买家F', '13800000006', '广东省', '广州市', '天河区', '天河路100号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD104: 推荐02首购 → 盟主E推荐 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000104', '-1', 'ORD202606270104', '2067200100000000202', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000104', '-1', '2067080200000000104', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000104', '-1', '2067080200000000104', '推荐用户02', '13900100002', '广东省', '广州市', '天河区', '黄埔大道150号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD105: 白云01首购 → 推广员甲推荐 → 广州白云
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000105', '-1', 'ORD202606270105', '2067200100000000603', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000105', '-1', '2067080200000000105', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000105', '-1', '2067080200000000105', '白云买家01', '13900400003', '广东省', '广州市', '白云区', '白云大道北88号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD106: 南山01首购 → 无推荐人 → 深圳南山
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000106', '-1', 'ORD202606270106', '2067200100000000601', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000106', '-1', '2067080200000000106', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000106', '-1', '2067080200000000106', '南山买家01', '13900400001', '广东省', '深圳市', '南山区', '科技园南路200号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD107: 南山02首购 → 服务商深圳推荐 → 深圳南山
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000107', '-1', 'ORD202606270107', '2067200100000000602', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000107', '-1', '2067080200000000107', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000107', '-1', '2067080200000000107', '南山买家02', '13900400002', '广东省', '深圳市', '南山区', '滨海大道300号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD108: 深圳03首购 → 盟主深圳推荐 → 深圳南山
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000108', '-1', 'ORD202606270108', '2067200100000000606', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000108', '-1', '2067080200000000108', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000108', '-1', '2067080200000000108', '深圳用户03', '13900400006', '广东省', '深圳市', '南山区', '后海路500号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD109: 东莞02首购 → 无推荐人 → 东莞（仅省代理）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000109', '-1', 'ORD202606270109', '2067200100000000604', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000109', '-1', '2067080200000000109', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000109', '-1', '2067080200000000109', '东莞买家02', '13900400004', '广东省', '东莞市', NULL, '东城街道88号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD110: 广州02首购 → 无推荐人 → 广州白云
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000110', '-1', 'ORD202606270110', '2067200100000000102', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000110', '-1', '2067080200000000110', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000110', '-1', '2067080200000000110', '广州用户02', '13900010002', '广东省', '广州市', '白云区', '白云大道300号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD111: 推荐03首购大米 → 服务商D推荐 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000111', '-1', 'ORD202606270111', '2067200100000000203', '20', '20', '10', 49.90, 49.90, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000111', '-1', '2067080200000000111', '2065840100000000002', '2066530100000000002', '青蓝优选东北大米5kg', 49.90, 1, 49.90, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000111', '-1', '2067080200000000111', '推荐用户03', '13900100003', '广东省', '广州市', '天河区', '天河路300号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD112: 南山01购大米 → 无推荐人 → 深圳南山
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000112', '-1', 'ORD202606270112', '2067200100000000601', '20', '20', '10', 49.90, 49.90, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000112', '-1', '2067080200000000112', '2065840100000000002', '2066530100000000002', '青蓝优选东北大米5kg', 49.90, 1, 49.90, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000112', '-1', '2067080200000000112', '南山买家01', '13900400001', '广东省', '深圳市', '南山区', '科技园南路200号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ORD113: 推荐02购花生油 → 盟主E推荐 → 广州天河
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080200000000113', '-1', 'ORD202606270113', '2067200100000000202', '20', '20', '10', 99.00, 99.00, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080300000000113', '-1', '2067080200000000113', '2065840100000000003', '2066530100000000003', '青蓝优选花生油5L', 99.00, 1, 99.00, 'NOT_DELETE', NOW(), '1543837863788879871');
INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067080400000000113', '-1', '2067080200000000113', '推荐用户02', '13900100002', '广东省', '广州市', '天河区', '黄埔大道150号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第六步：佣金计算验证查询（在MySQL中执行）
-- ============================
/*
-- 查询1：所有订单佣金汇总
SELECT o.order_no AS 订单号, o.pay_amount AS 金额,
  a.province AS 省, a.city AS 市, a.district AS 区,
  CASE WHEN ag.parent_user_id='2067200100000000004' THEN '服务商D'
       WHEN ag.parent_user_id='2067200100000000005' THEN '盟主E'
       WHEN ag.parent_user_id='2067200100000000504' THEN '服务商深圳'
       WHEN ag.parent_user_id='2067200100000000505' THEN '盟主深圳'
       WHEN ag.parent_user_id='2067200100000000301' THEN '推广员甲'
       ELSE '无推荐人' END AS 推荐人,
  COUNT(ad.id) AS 分佣条目, SUM(ad.alloc_amount) AS 总分佣,
  GROUP_CONCAT(CONCAT(ad.role_code,':',ad.alloc_amount) ORDER BY ad.alloc_amount DESC SEPARATOR '|') AS 佣金明细
FROM shop_order o
JOIN shop_order_address a ON a.order_id=o.id
LEFT JOIN agent_user ag ON ag.user_id=o.user_id
LEFT JOIN shop_order_alloc_detail ad ON ad.order_id=o.id
WHERE o.order_no LIKE 'ORD20260627%' GROUP BY o.id ORDER BY o.create_time;

-- 查询2：按角色汇总
SELECT ad.role_code AS 角色, COUNT(DISTINCT ad.order_id) AS 订单数,
  SUM(ad.alloc_amount) AS 佣金合计, ROUND(AVG(ad.alloc_amount),2) AS 均单
FROM shop_order_alloc_detail ad
JOIN shop_order o ON o.id=ad.order_id
WHERE o.order_no LIKE 'ORD20260627%' GROUP BY ad.role_code ORDER BY SUM(ad.alloc_amount) DESC;

-- 查询3：推荐人佣金
SELECT o.order_no, o.pay_amount,
  mext.nickname AS 推荐人, ad.role_code, ad.alloc_amount AS 佣金
FROM shop_order o
JOIN agent_user ag ON ag.user_id=o.user_id
JOIN member_user_ext mext ON mext.id=ag.parent_user_id
JOIN shop_order_alloc_detail ad ON ad.order_id=o.id
  AND ad.role_code IN('DIRECT_REFERRER','PARENT_SERVICE_PROVIDER','DIRECT_ALLIANCE')
WHERE o.order_no LIKE 'ORD20260627%' ORDER BY o.create_time;

-- 查询4：区域分红
SELECT o.order_no, a.province,a.city,a.district,
  ad.role_code, ad.alloc_amount AS 分红
FROM shop_order o
JOIN shop_order_address a ON a.order_id=o.id
JOIN shop_order_alloc_detail ad ON ad.order_id=o.id
  AND ad.role_code IN('PROVINCE_AGENT','CITY_AGENT','DISTRICT_AGENT')
WHERE o.order_no LIKE 'ORD20260627%' ORDER BY o.create_time,ad.role_code;

-- 查询5：单条完整佣金链(ORD104: 盟主E推荐+广州天河)
SELECT 'ORD104 ¥39.80 盟主E推荐 广州天河' AS 场景, '' AS 明细
UNION ALL SELECT '盟主E(直接推荐人):', '¥3.00'
UNION ALL SELECT '服务商D(上级抽成):', '¥1.00'
UNION ALL SELECT '省代理(广东省1%):', '¥0.40'
UNION ALL SELECT '市代理(广州市1%):', '¥0.40'
UNION ALL SELECT '区代理(天河区1%):', '¥0.40'
UNION ALL SELECT '仓储中心(固定):', '¥2.00'
UNION ALL SELECT '配送站(固定):', '¥8.00'
UNION ALL SELECT '招商中心(未达1万箱):', '¥0.20'
UNION ALL SELECT '合计:', '¥15.40';
*/
