-- ============================================================
-- 模拟测试数据：C端消费者 + 商品 + 订单
-- 基于FAQ业务模型生成
-- 日期：2026-06-27
-- ============================================================

-- ============================
-- 1. 补充C端消费者 (ID: 20672010xxx)
-- ============================
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `email`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
-- 普通消费者
('2067200100000000101', 'user_gz_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '广州用户01', '广州小明', '男', '13900010001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000102', 'user_gz_02', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '广州用户02', '广州小红', '女', '13900010002', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000103', 'user_gz_03', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '广州用户03', '广州阿强', '男', '13900010003', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000104', 'user_sz_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '深圳用户01', '深圳大刘', '男', '13900020001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000105', 'user_sz_02', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '深圳用户02', '深圳小芳', '女', '13900020002', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000106', 'user_dg_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '东莞用户01', '东莞阿杰', '男', '13900030001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 通过服务商D推荐的新用户
('2067200100000000201', 'user_ref_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推荐用户01', '推荐用户老王', '男', '13900100001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000202', 'user_ref_02', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推荐用户02', '推荐用户小陈', '男', '13900100002', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000203', 'user_ref_03', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推荐用户03', '推荐用户阿梅', '女', '13900100003', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- C端扩展信息
INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
SELECT CONCAT('206720030', LPAD(SUBSTRING(id, 10), 12, '0')), id, 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM `client_user` WHERE account LIKE 'user_%';

-- 会员扩展信息
INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `voucher_balance`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000101', '-1', 50, 100, NULL, '广东省', '广州市', '天河区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000102', '-1', 30, 50, NULL, '广东省', '广州市', '白云区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000103', '-1', 80, 200, NULL, '广东省', '广州市', '天河区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000104', '-1', 100, 300, NULL, '广东省', '深圳市', '南山区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000105', '-1', 20, 80, NULL, '广东省', '深圳市', '福田区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000106', '-1', 60, 150, NULL, '广东省', '东莞市', NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000201', '-1', 0, 0, NULL, '广东省', '广州市', '天河区', 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000202', '-1', 0, 0, NULL, '广东省', '广州市', '天河区', 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000203', '-1', 0, 0, NULL, '广东省', '深圳市', '南山区', 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 分销关系：推荐用户 → 盟主E (2067200100000000005) → 服务商D (2067200100000000004)
INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `money`, `unsettle_money`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200200000000101', '-1', '2067200100000000201', '2067200100000000005', 2, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200200000000102', '-1', '2067200100000000202', '2067200100000000005', 2, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200200000000103', '-1', '2067200100000000203', '2067200100000000005', 2, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 推广员（服务商D的下级，用于测试推荐佣金）
INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `email`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000301', 'promoter_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推广员甲', '推广员甲', '男', '13900200001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000301', '2067200100000000301', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `voucher_balance`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000301', '-1', 0, 0, 'PROMOTER', NULL, NULL, NULL, 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `money`, `unsettle_money`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200200000000301', '-1', '2067200100000000301', '2067200100000000004', 1, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 2. 商品分类 (ID: 20658001xxx)
-- ============================
INSERT IGNORE INTO `shop_product_category` (`id`, `parent_id`, `category_name`, `level`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065800100000000001', '0', '桶装水', 1, 10, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065800100000000002', '0', '非水产品', 1, 20, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065800100000000003', '0', '身份套餐', 1, 30, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 3. 商品 (ID: 20658401xxx) + SKU (ID: 20665301xxx)
-- ============================

-- 3.1 水产品：青蓝山泉桶装水 体验购¥39.8 复购¥29.8
INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `brand_id`, `main_image`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `sales`, `sort_code`, `is_hot`, `is_new`, `status`, `delivery_mode`, `description`, `product_type`, `first_order_limit`, `first_order_red_packet`, `sign_times`, `balance_ratio`, `voucher_ratio`, `purchase_eligibility`, `require_referrer`, `need_logistics`, `config_status`, `repurchase_unlimited`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840100000000001', '-1', '2065800100000000001', '青蓝山泉桶装水18.9L', 'QLSQ-TZS-001', '天然山泉水，18.9L桶装，广州市区配送', NULL, NULL, 39.80, 29.80, 15.00, '2066530100000000001', 9999, 0, 10, 'Y', 'Y', 'ON', 'MALL', '青蓝山泉天然桶装水，源自深山，甘甜可口', 'WATER', 'Y', 'Y', 24, 93, 7, 'ALL', 'N', 'Y', 'CONFIGURED', 'N', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `sales`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000001', '-1', '2065840100000000001', '默认规格', 'QLSQ-TZS-001-DEF', 39.80, 29.80, 15.00, 9999, 0, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 3.2 非水产品：青蓝优选大米 ¥49.9
INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `sort_code`, `is_hot`, `status`, `delivery_mode`, `description`, `product_type`, `first_order_limit`, `first_order_red_packet`, `sign_times`, `balance_ratio`, `voucher_ratio`, `purchase_eligibility`, `need_logistics`, `config_status`, `repurchase_unlimited`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840100000000002', '-1', '2065800100000000002', '青蓝优选东北大米5kg', 'QLYX-DM-001', '东北优质大米，5kg装，云仓发货', 49.90, 49.90, 30.00, '2066530100000000002', 5000, 10, 'Y', 'ON', 'MALL', '东北黑土地优质大米，粒粒饱满', 'NON_WATER', 'Y', 'N', 0, 0, 0, 'ALL', 'N', 'CONFIGURED', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000002', '-1', '2065840100000000002', '默认规格', 'QLYX-DM-001-DEF', 49.90, 49.90, 30.00, 5000, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 3.3 非水产品：青蓝优选花生油 ¥99.0
INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `sort_code`, `is_new`, `status`, `delivery_mode`, `product_type`, `first_order_limit`, `first_order_red_packet`, `sign_times`, `purchase_eligibility`, `need_logistics`, `config_status`, `repurchase_unlimited`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840100000000003', '-1', '2065800100000000002', '青蓝优选花生油5L', 'QLYX-HSY-001', '纯物理压榨花生油，5L装，云仓发货', 99.00, 99.00, 60.00, '2066530100000000003', 3000, 20, 'Y', 'ON', 'MALL', 'NON_WATER', 'N', 'N', 0, 'ALL', 'N', 'CONFIGURED', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000003', '-1', '2065840100000000003', '默认规格', 'QLYX-HSY-001-DEF', 99.00, 99.00, 60.00, 3000, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 3.4 套餐：3980服务商权益包 (SPECIAL, 仅服务商/盟主可购买)
VALUES
('2065840100000000004', '-1', '2065800100000000003', '青蓝3980服务商权益包', 'QLTC-3980-001', '100桶水+100张优惠券，240次签到红包', 3980.00, 2000.00, '2066530100000000004', 999, 10, 'ON', 'SPECIAL', 'Y', 'Y', 240, 93, 7, 'SERVICE_ALLIANCE_ONLY', 'N', 'N', 'CONFIGURED', '2067200100000000006', '2067200200000000009', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000004', '-1', '2065840100000000004', '默认规格', 'QLTC-3980-001-DEF', 3980.00, 2000.00, 999, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 3.5 套餐：19999定制套餐 (需盟主/服务商推荐)
INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `cost_price`, `default_sku_id`, `stock`, `sort_code`, `status`, `product_type`, `first_order_limit`, `first_order_red_packet`, `sign_times`, `balance_ratio`, `voucher_ratio`, `purchase_eligibility`, `require_referrer`, `need_logistics`, `config_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840100000000005', '-1', '2065800100000000003', '青蓝19999定制套餐', 'QLTC-19999-001', '定制套餐，480次签到红包，需盟主或服务商推荐', 19999.00, 10000.00, '2066530100000000005', 99, 20, 'ON', 'SPECIAL', 'Y', 'Y', 480, 93, 7, 'ALL', 'Y', 'N', 'CONFIGURED', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000005', '-1', '2065840100000000005', '默认规格', 'QLTC-19999-001-DEF', 19999.00, 10000.00, 99, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 3.6 套餐：39800身份套餐
VALUES
('2065840100000000006', '-1', '2065800100000000003', '青蓝39800身份套餐', 'QLTC-39800-001', '成为服务商的身份套餐，购买后自动获得服务商身份', 39800.00, 20000.00, '2066530100000000006', 99, 30, 'ON', 'SPECIAL', 'Y', 'N', 0, 'ALL', 'N', 'CONFIGURED', '2067200100000000006', '2067200200000000009', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2066530100000000006', '-1', '2065840100000000006', '默认规格', 'QLTC-39800-001-DEF', 39800.00, 20000.00, 99, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 4. 商品分配规则 (佣金配置)
-- ============================

-- 4.1 水产品首单分配规则
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `alloc_value`, `fixed_amount`, `refer_rate`, `condition_type`, `condition_value`, `immediate_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
-- 仓储中心 ¥2/单
('2065840200000000001', '-1', '2065840100000000001', 'ANY', 'WAREHOUSE', NULL, 'FIXED', NULL, 2.00, NULL, 'NONE', NULL, NULL, 1, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 配送站 ¥8/单
('2065840200000000002', '-1', '2065840100000000001', 'ANY', 'DELIVERY_STATION', NULL, 'FIXED', NULL, 8.00, NULL, 'NONE', NULL, NULL, 2, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 招商中心 ¥1/单（需达1万箱，未达时¥0.2）
('2065840200000000003', '-1', '2065840100000000001', 'ANY', 'INVESTMENT_CENTER', NULL, 'FIXED', NULL, 1.00, NULL, 'CUMULATIVE_BOXES', 10000.00, 0.20, 3, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 省代理 1%
('2065840200000000004', '-1', '2065840100000000001', 'ANY', 'PROVINCE_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 10, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 市代理 1%
('2065840200000000005', '-1', '2065840100000000001', 'ANY', 'CITY_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 11, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 区县代理 1%
('2065840200000000006', '-1', '2065840100000000001', 'ANY', 'DISTRICT_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 12, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 直接推荐人（服务商推荐场景） ¥4/单
('2065840200000000007', '-1', '2065840100000000001', 'ANY', 'DIRECT_REFERRER', 'REFERRER', 'FIXED', NULL, 4.00, NULL, 'NONE', NULL, NULL, 20, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 上级服务商抽成 推荐人佣金的20%
('2065840200000000008', '-1', '2065840100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'REFERRER', 'PERCENT', NULL, NULL, 20.0000, 'NONE', NULL, NULL, 21, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 盟主推荐 ¥3/单
('2065840200000000009', '-1', '2065840100000000001', 'ANY', 'DIRECT_ALLIANCE', 'ALLIANCE', 'FIXED', NULL, 3.00, NULL, 'NONE', NULL, NULL, 22, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 盟主场景下服务商固定 ¥1
('2065840200000000010', '-1', '2065840100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'ALLIANCE', 'FIXED', NULL, 1.00, NULL, 'NONE', NULL, NULL, 23, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 4.2 非水产品分配规则（只有代理分红，无仓储/配送）
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `alloc_value`, `fixed_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000020', '-1', '2065840100000000002', 'ANY', 'PROVINCE_AGENT', NULL, 'PERCENT', 1.0000, NULL, 1, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000021', '-1', '2065840100000000002', 'ANY', 'CITY_AGENT', NULL, 'PERCENT', 1.0000, NULL, 2, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000022', '-1', '2065840100000000002', 'ANY', 'DISTRICT_AGENT', NULL, 'PERCENT', 1.0000, NULL, 3, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000023', '-1', '2065840100000000002', 'ANY', 'DIRECT_REFERRER', 'REFERRER', 'FIXED', NULL, 2.00, 4, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 花生油也配置代理分红
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `alloc_type`, `alloc_value`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000030', '-1', '2065840100000000003', 'ANY', 'PROVINCE_AGENT', 'PERCENT', 1.0000, 1, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000031', '-1', '2065840100000000003', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 2, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000032', '-1', '2065840100000000003', 'ANY', 'DISTRICT_AGENT', 'PERCENT', 1.0000, 3, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 4.3 19999套餐推荐人佣金 ¥2000
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `fixed_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000040', '-1', '2065840100000000005', 'FIRST', 'DIRECT_REFERRER', 'REFERRER', 'FIXED', 2000.00, 1, 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 5. 招商角色实例 (biz_role)
-- ============================
INSERT IGNORE INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `referrer_role_id`, `province`, `city`, `district`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
-- 省代理
('2067200300000000001', '-1', 'BIZ20260627001', '2067200100000000001', '省代理A', '2067200100000000004', '2067200200000000005', NULL, '广东省', NULL, NULL, 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 市代理
('2067200300000000002', '-1', 'BIZ20260627002', '2067200100000000002', '市代理B', '2067200100000000004', '2067200200000000006', NULL, '广东省', '广州市', NULL, 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 区县代理
('2067200300000000003', '-1', 'BIZ20260627003', '2067200100000000003', '区县代理C', '2067200100000000004', '2067200200000000007', NULL, '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 服务商D
('2067200300000000004', '-1', 'BIZ20260627004', '2067200100000000004', '服务商D', '2067200100000000006', '2067200200000000009', NULL, NULL, NULL, NULL, 39800, 39800, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 盟主E （服务商D下级）
('2067200300000000005', '-1', 'BIZ20260627005', '2067200100000000005', '盟主E', '2067200100000000006', '2067200200000000010', '2067200300000000004', NULL, NULL, NULL, 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 仓储中心
('2067200300000000006', '-1', 'BIZ20260627006', '2067200100000000007', '仓储中心', '2067200100000000007', '2067200200000000011', NULL, '广东省', '广州市', NULL, 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 配送站（服务商D下级）
('2067200300000000007', '-1', 'BIZ20260627007', '2067200100000000008', '配送站', '2067200100000000007', '2067200200000000012', '2067200300000000004', '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 招商中心
('2067200300000000008', '-1', 'BIZ20260627008', '2067200100000000009', '招商中心', '2067200100000000005', '2067200200000000008', NULL, '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 推广员甲（服务商D下级）
('2067200300000000009', '-1', 'BIZ20260627009', '2067200100000000301', '推广员甲', '2067200100000000006', '2067200200000000010', '2067200300000000004', NULL, NULL, NULL, 0, 0, 'admin_create', 'active', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 6. 配送站设置
-- ============================
INSERT IGNORE INTO `delivery_station` (`id`, `tenant_id`, `user_id`, `station_name`, `province`, `city`, `district`, `address`, `latitude`, `longitude`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067100200000000001', '-1', '2067200100000000008', '天河配送站', '广东省', '广州市', '天河区', '广州市天河区体育西路100号', 23.1250, 113.3200, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 7. 模拟订单 (shop_order + shop_order_product + shop_order_address)
-- 订单号: ORD20260627xxxx
-- ============================

-- 7.1 买家F首单购买桶装水（体验购¥39.8，收货广州天河）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `freight_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000001', '-1', 'ORD20260627000001', '2067200100000000006', '20', '20', '10', 39.80, 39.80, 0, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000001', '-1', '2067080200000000001', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000001', '-1', '2067080200000000001', '买家F', '13800000006', '广东省', '广州市', '天河区', '天河路100号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 首单签到记录（24次签到，总红包=39.8*93%=37.01）
INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000001', '-1', '2067200100000000006', '2067080200000000001', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 首单记录
INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000001', '-1', '2067200100000000006', '2065840100000000001', '2067080200000000001', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.2 买家F复购桶装水（¥29.8）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000002', '-1', 'ORD20260627000002', '2067200100000000006', '20', '20', '10', 29.80, 29.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000002', '-1', '2067080200000000002', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 29.80, 2, 59.60, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000002', '-1', '2067080200000000002', '买家F', '13800000006', '广东省', '广州市', '天河区', '天河路100号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.3 广州用户01首单（无推荐人，广州天河）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000003', '-1', 'ORD20260627000003', '2067200100000000101', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000003', '-1', '2067080200000000003', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000003', '-1', '2067080200000000003', '广州用户01', '13900010001', '广东省', '广州市', '天河区', '体育西路50号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 首单签到
INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000003', '-1', '2067200100000000101', '2067080200000000003', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000003', '-1', '2067200100000000101', '2065840100000000001', '2067080200000000003', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.4 深圳用户04首单（深圳南山，无推荐人）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000004', '-1', 'ORD20260627000004', '2067200100000000104', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000004', '-1', '2067080200000000004', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000004', '-1', '2067080200000000004', '深圳用户01', '13900020001', '广东省', '深圳市', '南山区', '科技园路88号', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000004', '-1', '2067200100000000104', '2067080200000000004', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000004', '-1', '2067200100000000104', '2065840100000000001', '2067080200000000004', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.5 推荐用户01首单（通过盟主E推荐，广州天河）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000005', '-1', 'ORD20260627000005', '2067200100000000201', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000005', '-1', '2067080200000000005', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000005', '-1', '2067080200000000005', '推荐用户01', '13900100001', '广东省', '广州市', '天河区', '天河路200号', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000005', '-1', '2067200100000000201', '2067080200000000005', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000005', '-1', '2067200100000000201', '2065840100000000001', '2067080200000000005', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.6 买家F购买大米（非水产品，广州天河）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000006', '-1', 'ORD20260627000006', '2067200100000000006', '20', '20', '10', 49.90, 49.90, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000006', '-1', '2067080200000000006', '2065840100000000002', '2066530100000000002', '青蓝优选东北大米5kg', '默认规格', 49.90, 1, 49.90, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000006', '-1', '2067080200000000006', '买家F', '13800000006', '广东省', '广州市', '天河区', '天河路100号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.7 广州用户02购买花生油（非水产品，广州白云）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000007', '-1', 'ORD20260627000007', '2067200100000000102', '20', '20', '10', 99.00, 99.00, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000007', '-1', '2067080200000000007', '2065840100000000003', '2066530100000000003', '青蓝优选花生油5L', '默认规格', 99.00, 1, 99.00, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000007', '-1', '2067080200000000007', '广州用户02', '13900010002', '广东省', '广州市', '白云区', '白云大道300号', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.8 东莞用户06首单（东莞市，无推荐人）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000008', '-1', 'ORD20260627000008', '2067200100000000106', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000008', '-1', '2067080200000000008', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000008', '-1', '2067080200000000008', '东莞用户01', '13900030001', '广东省', '东莞市', NULL, '东莞东城街道50号', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000008', '-1', '2067200100000000106', '2067080200000000008', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000008', '-1', '2067200100000000106', '2065840100000000001', '2067080200000000008', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.9 推荐用户02首单（通过盟主E推荐，广州天河，2桶）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000009', '-1', 'ORD20260627000009', '2067200100000000202', '20', '20', '10', 79.60, 79.60, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000009', '-1', '2067080200000000009', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 2, 79.60, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000009', '-1', '2067080200000000009', '推荐用户02', '13900100002', '广东省', '广州市', '天河区', '黄埔大道150号', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000009', '-1', '2067200100000000202', '2067080200000000009', '2065840100000000001', 24, 0, 74.03, 0, 5.57, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000009', '-1', '2067200100000000202', '2065840100000000001', '2067080200000000009', 'NOT_DELETE', NOW(), '1543837863788879871');

-- 7.10 广州用户03首单（广州天河，无推荐人）
INSERT IGNORE INTO `shop_order` (`id`, `tenant_id`, `order_no`, `user_id`, `order_status`, `pay_status`, `delivery_status`, `pay_amount`, `total_amount`, `pay_time`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080200000000010', '-1', 'ORD20260627000010', '2067200100000000103', '20', '20', '10', 39.80, 39.80, NOW(), 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `first_price`, `quantity`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080300000000010', '-1', '2067080200000000010', '2065840100000000001', '2066530100000000001', '青蓝山泉桶装水18.9L', '默认规格', 39.80, 1, 39.80, 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067080400000000010', '-1', '2067080200000000010', '广州用户03', '13900010003', '广东省', '广州市', '天河区', '华景路10号', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_first_order_sign` (`id`, `tenant_id`, `user_id`, `order_id`, `product_id`, `total_sign_times`, `signed_times`, `total_balance_amount`, `granted_balance`, `total_voucher_amount`, `granted_voucher`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067090500000000010', '-1', '2067200100000000103', '2067080200000000010', '2065840100000000001', 24, 0, 37.01, 0, 2.79, 0, 'ACTIVE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_user_product_first` (`id`, `tenant_id`, `user_id`, `product_id`, `order_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067090600000000010', '-1', '2067200100000000103', '2065840100000000001', '2067080200000000010', 'NOT_DELETE', NOW(), '1543837863788879871');
