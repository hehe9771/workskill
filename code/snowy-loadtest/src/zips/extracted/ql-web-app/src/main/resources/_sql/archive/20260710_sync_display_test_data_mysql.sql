-- ============================================================
-- 统一测试数据：角色用户 + mock 用户/商品/订单 + 分佣明细（本地/生产一致）
-- 密码均为 123456
-- 前置：20260710_business_flow_schema_safe_mysql.sql
-- 日期：2026-07-10
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @PWD = '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb';
SET @CU = '1543837863788879871';

-- -------------------- 1. 分佣角色测试用户（qlTest 链） --------------------
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', '-1', 'qlTestProvinceA', @PWD, '省代理A', '省代理A', '男', '13800000001', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000002', '-1', 'qlTestCityB', @PWD, '市代理B', '市代理B', '男', '13800000002', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000003', '-1', 'qlTestDistrictC', @PWD, '区县代理C', '区县代理C', '男', '13800000003', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000004', '-1', 'qlTestServiceD', @PWD, '服务商D', '服务商D', '男', '13800000004', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000005', '-1', 'qlTestAllianceE', @PWD, '盟主E', '盟主E', '男', '13800000005', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000007', '-1', 'qlTestWarehouse', @PWD, '仓储中心', '仓储中心', '男', '13800000007', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000008', '-1', 'qlTestDelivery', @PWD, '配送站', '配送站', '男', '13800000008', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000009', '-1', 'qlTestInvest', @PWD, '招商中心', '招商中心', '男', '13800000009', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000006', '-1', 'qlTestBuyerF', @PWD, '买家F', '买家F', '男', '13800000006', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000010', '-1', 'qlTestBuyerO', @PWD, '无推荐人O', '无推荐人O', '男', '13800000010', 'ENABLE', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200300000000001', '2067200100000000001', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000002', '2067200100000000002', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000003', '2067200100000000003', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000004', '2067200100000000004', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000005', '2067200100000000005', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000007', '2067200100000000007', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000008', '2067200100000000008', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000009', '2067200100000000009', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000006', '2067200100000000006', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067200300000000010', '2067200100000000010', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', '-1', 0, 0, 'PROVINCE_AGENT', '广东省', NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000002', '-1', 0, 0, 'CITY_AGENT', '广东省', '广州市', NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000003', '-1', 0, 0, 'DISTRICT_AGENT', '广东省', '广州市', '天河区', 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000004', '-1', 0, 0, 'SERVICE_PROVIDER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000005', '-1', 0, 0, 'ALLIANCE_LEADER', NULL, NULL, NULL, 'Y', '2067200100000000004', 'NOT_DELETE', NOW(), @CU),
('2067200100000000007', '-1', 0, 0, 'WAREHOUSE_CENTER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000008', '-1', 0, 0, 'DELIVERY_STATION', '广东省', '广州市', '天河区', 'Y', '2067200100000000004', 'NOT_DELETE', NOW(), @CU),
('2067200100000000009', '-1', 0, 0, 'INVESTMENT_CENTER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000006', '-1', 0, 0, NULL, NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000010', '-1', 0, 0, NULL, NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200200000000001', '-1', '2067200100000000005', '2067200100000000004', 1, 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200200000000101', '-1', '2067201100000000001', '2067200100000000005', 2, 'ENABLE', 'NOT_DELETE', NOW(), @CU);

-- -------------------- 2. mock C 端用户 + 商品（与 20260708 一致） --------------------
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201100000000001', '-1', 'mock_user_01', @PWD, '模拟用户张三', '张三', '男', '13910000001', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067201100000000002', '-1', 'mock_user_02', @PWD, '模拟用户李四', '李四', '女', '13910000002', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067201100000000003', '-1', 'mock_user_03', @PWD, '模拟用户王五', '王五', '男', '13910000003', 'ENABLE', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201300000000001', '2067201100000000001', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067201300000000002', '2067201100000000002', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU),
('2067201300000000003', '2067201100000000003', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `commission_calc_enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201100000000001', '-1', 100.00, 200, 'Y', 'NOT_DELETE', NOW(), @CU),
('2067201100000000002', '-1', 50.00, 80, 'Y', 'NOT_DELETE', NOW(), @CU),
('2067201100000000003', '-1', 30.00, 50, 'Y', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `member_user_address` (`id`, `tenant_id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201400000000001', '-1', '2067201100000000001', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067201400000000002', '-1', '2067201100000000002', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067201400000000003', '-1', '2067201100000000003', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'Y', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `sales`, `sort_code`, `is_hot`, `status`, `delivery_mode`, `description`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065841100000000001', '-1', '2065800100000000001', '青蓝体验装桶装水12L', 'MOCK-DEMO-001', '模拟数据-体验购桶装水', 39.90, 29.90, 12.00, '2066531100000000001', 9999, 3, 5, 'Y', 'ON', 'MALL', '联调测试水产品', 'NOT_DELETE', NOW(), @CU),
('2065841100000000002', '-1', '2065800100000000002', '青蓝甄选茶叶礼盒', 'MOCK-DEMO-002', '模拟数据-非水产品', 68.00, 68.00, 35.00, '2066531100000000002', 5000, 2, 6, 'N', 'ON', 'MALL', '联调测试非水产品', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `sales`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2066531100000000001', '-1', '2065841100000000001', '默认规格', 'MOCK-DEMO-001-DEF', 39.90, 29.90, 12.00, 9999, 0, 'YES', 'ON', 'NOT_DELETE', NOW(), @CU),
('2066531100000000002', '-1', '2065841100000000002', '默认规格', 'MOCK-DEMO-002-DEF', 68.00, 68.00, 35.00, 5000, 0, 'YES', 'ON', 'NOT_DELETE', NOW(), @CU);

-- -------------------- 3. mock 商品分佣规则 --------------------
INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `alloc_type`, `alloc_value`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065841100000000101', '-1', '2065841100000000001', 'ANY', 'PROVINCE_AGENT', 'PERCENT', 1.0000, 1, 'NOT_DELETE', NOW(), @CU),
('2065841100000000102', '-1', '2065841100000000001', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 2, 'NOT_DELETE', NOW(), @CU),
('2065841100000000103', '-1', '2065841100000000001', 'ANY', 'DISTRICT_AGENT', 'PERCENT', 1.0000, 3, 'NOT_DELETE', NOW(), @CU),
('2065841100000000104', '-1', '2065841100000000002', 'ANY', 'PROVINCE_AGENT', 'PERCENT', 1.0000, 1, 'NOT_DELETE', NOW(), @CU),
('2065841100000000105', '-1', '2065841100000000002', 'ANY', 'CITY_AGENT', 'PERCENT', 1.0000, 2, 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `fixed_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065841100000000106', '-1', '2065841100000000001', 'ANY', 'WAREHOUSE', NULL, 'FIXED', 2.00, 10, 'NOT_DELETE', NOW(), @CU),
('2065841100000000107', '-1', '2065841100000000001', 'ANY', 'DELIVERY_STATION', NULL, 'FIXED', 8.00, 11, 'NOT_DELETE', NOW(), @CU),
('2065841100000000108', '-1', '2065841100000000001', 'ANY', 'INVESTMENT_CENTER', NULL, 'FIXED', 0.20, 12, 'NOT_DELETE', NOW(), @CU),
('2065841100000000109', '-1', '2065841100000000001', 'ANY', 'DIRECT_REFERRER', 'ALLIANCE', 'FIXED', 3.00, 20, 'NOT_DELETE', NOW(), @CU),
('2065841100000000110', '-1', '2065841100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'ALLIANCE', 'FIXED', 1.00, 21, 'NOT_DELETE', NOW(), @CU),
('2065841100000000111', '-1', '2065841100000000002', 'ANY', 'WAREHOUSE', NULL, 'FIXED', 2.00, 10, 'NOT_DELETE', NOW(), @CU),
('2065841100000000112', '-1', '2065841100000000002', 'ANY', 'DELIVERY_STATION', NULL, 'FIXED', 8.00, 11, 'NOT_DELETE', NOW(), @CU);

-- -------------------- 4. mock 订单（6 笔，与 20260709 一致） --------------------
INSERT IGNORE INTO `shop_order` (
  `id`, `tenant_id`, `order_no`, `pay_trade_no`, `user_id`, `user_name`,
  `order_status`, `pay_status`, `delivery_status`, `refund_status`,
  `total_amount`, `freight_amount`, `discount_amount`, `pay_amount`,
  `buyer_remark`, `pay_time`, `delete_flag`, `create_time`, `create_user`
) VALUES
('2067201500000000001', '-1', 'MOCK-ORD-20260709-001', 'MOCK-ORD-20260709-001', '2067201100000000001', '模拟用户张三', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '模拟下单-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), @CU),
('2067201500000000002', '-1', 'MOCK-ORD-20260709-002', 'MOCK-ORD-20260709-002', '2067201100000000002', '模拟用户李四', '20', '20', '10', '0', 68.00, 0.00, 0.00, 68.00, '模拟下单-已支付', DATE_SUB(NOW(), INTERVAL 4 DAY), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), @CU),
('2067201500000000003', '-1', 'MOCK-ORD-20260709-003', 'MOCK-ORD-20260709-003', '2067201100000000003', '模拟用户王五', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '随机联调-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), @CU),
('2067201500000000004', '-1', 'MOCK-ORD-20260709-004', 'MOCK-ORD-20260709-004', '2067201100000000001', '模拟用户张三', '20', '20', '10', '0', 68.00, 0.00, 0.00, 68.00, '青蓝 mock 茶叶', DATE_SUB(NOW(), INTERVAL 2 DAY), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), @CU),
('2067201500000000005', '-1', 'MOCK-ORD-20260709-005', 'MOCK-ORD-20260709-005', '2067201100000000002', '模拟用户李四', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '测试订单-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), @CU),
('2067201500000000006', '-1', 'MOCK-ORD-20260709-006', 'MOCK-ORD-20260709-006', '2067201100000000003', '模拟用户王五', '20', '20', '10', '0', 39.90, 0.00, 0.00, 39.90, '自动种子订单', DATE_SUB(NOW(), INTERVAL 6 HOUR), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), @CU);

INSERT IGNORE INTO `shop_order_product` (`id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`, `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201510000000001', '-1', '2067201500000000001', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), @CU),
('2067201510000000002', '-1', '2067201500000000002', '2065841100000000002', '2066531100000000002', '青蓝甄选茶叶礼盒', '默认规格', 68.00, 1, 68.00, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), @CU),
('2067201510000000003', '-1', '2067201500000000003', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), @CU),
('2067201510000000004', '-1', '2067201500000000004', '2065841100000000002', '2066531100000000002', '青蓝甄选茶叶礼盒', '默认规格', 68.00, 1, 68.00, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), @CU),
('2067201510000000005', '-1', '2067201500000000005', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), @CU),
('2067201510000000006', '-1', '2067201500000000006', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), @CU);

INSERT IGNORE INTO `shop_order_address` (`id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201520000000001', '-1', '2067201500000000001', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), @CU),
('2067201520000000002', '-1', '2067201500000000002', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), @CU),
('2067201520000000003', '-1', '2067201500000000003', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), @CU),
('2067201520000000004', '-1', '2067201500000000004', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), @CU),
('2067201520000000005', '-1', '2067201500000000005', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), @CU),
('2067201520000000006', '-1', '2067201500000000006', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), @CU);

-- -------------------- 5. 已支付订单分佣明细（后台订单详情可见） --------------------
-- MOCK-002 茶叶 ¥68 深圳（省/市/仓储/配送）
INSERT IGNORE INTO `shop_order_alloc_detail` (`id`, `tenant_id`, `order_id`, `order_no`, `product_id`, `beneficiary_user_id`, `role_code`, `alloc_amount`, `settle_status`, `remark`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201600000000001', '-1', '2067201500000000002', 'MOCK-ORD-20260709-002', '2065841100000000002', '2067200100000000001', 'PROVINCE_AGENT', 0.68, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000002', '-1', '2067201500000000002', 'MOCK-ORD-20260709-002', '2065841100000000002', '2067200100000000007', 'WAREHOUSE', 2.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000003', '-1', '2067201500000000002', 'MOCK-ORD-20260709-002', '2065841100000000002', '2067200100000000008', 'DELIVERY_STATION', 8.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU);

-- MOCK-004 茶叶 ¥68 广州天河（含推荐人盟主E + 上级服务商D）
INSERT IGNORE INTO `shop_order_alloc_detail` (`id`, `tenant_id`, `order_id`, `order_no`, `product_id`, `beneficiary_user_id`, `role_code`, `alloc_amount`, `settle_status`, `remark`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201600000000004', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000001', 'PROVINCE_AGENT', 0.68, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000005', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000002', 'CITY_AGENT', 0.68, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000006', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000003', 'DISTRICT_AGENT', 0.68, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000007', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000005', 'DIRECT_REFERRER', 3.00, 'SETTLED', '盟主E推荐', 'NOT_DELETE', NOW(), @CU),
('2067201600000000008', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000004', 'PARENT_SERVICE_PROVIDER', 1.00, 'SETTLED', '服务商D抽成', 'NOT_DELETE', NOW(), @CU),
('2067201600000000009', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000007', 'WAREHOUSE', 2.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000010', '-1', '2067201500000000004', 'MOCK-ORD-20260709-004', '2065841100000000002', '2067200100000000008', 'DELIVERY_STATION', 8.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU);

-- MOCK-006 桶装水 ¥39.9 东莞（省代 + 招商 + 仓储 + 配送）
INSERT IGNORE INTO `shop_order_alloc_detail` (`id`, `tenant_id`, `order_id`, `order_no`, `product_id`, `beneficiary_user_id`, `role_code`, `alloc_amount`, `settle_status`, `remark`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201600000000011', '-1', '2067201500000000006', 'MOCK-ORD-20260709-006', '2065841100000000001', '2067200100000000001', 'PROVINCE_AGENT', 0.40, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000012', '-1', '2067201500000000006', 'MOCK-ORD-20260709-006', '2065841100000000001', '2067200100000000009', 'INVESTMENT_CENTER', 0.20, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000013', '-1', '2067201500000000006', 'MOCK-ORD-20260709-006', '2065841100000000001', '2067200100000000007', 'WAREHOUSE', 2.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU),
('2067201600000000014', '-1', '2067201500000000006', 'MOCK-ORD-20260709-006', '2065841100000000001', '2067200100000000008', 'DELIVERY_STATION', 8.00, 'SETTLED', 'mock分佣', 'NOT_DELETE', NOW(), @CU);

-- -------------------- 6. 菜单图标（Ant Design） --------------------
UPDATE `SYS_RESOURCE` SET `ICON` = 'fund-projection-screen-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000001';
UPDATE `SYS_RESOURCE` SET `ICON` = 'user-check-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000002';
UPDATE `SYS_RESOURCE` SET `ICON` = 'shopping-cart-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000003';
