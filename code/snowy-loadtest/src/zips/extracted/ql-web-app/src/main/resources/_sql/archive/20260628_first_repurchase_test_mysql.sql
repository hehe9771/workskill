-- ============================================================
-- 首购/复购分佣对比测试（10用户×首购+复购）
-- 日期：2026-06-28
-- ============================================================

-- ============================
-- 第一步：创建首购分配规则 (FIRST only - 体验购专属)
-- ============================
INSERT IGNORE INTO shop_product_alloc_rule (id, tenant_id, product_id, order_type, role_code, scene_type, alloc_type, alloc_value, fixed_amount, refer_rate, sort_code, delete_flag, create_time, create_user)
VALUES
-- 首购红包触发标记（通过product字段控制，此处仅做记录）
-- 首购推荐人 ¥4 + 上级服务商抽20%
('2065840200000000101', '-1', '2065840100000000001', 'FIRST', 'DIRECT_REFERRER', 'REFERRER', 'FIXED', NULL, 4.00, NULL, 20, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000102', '-1', '2065840100000000001', 'FIRST', 'PARENT_SERVICE_PROVIDER', 'REFERRER', 'PERCENT', NULL, NULL, 20.00, 21, 'NOT_DELETE', NOW(), '1543837863788879871'),
-- 首购盟主 ¥3 + 服务商 ¥1
('2065840200000000103', '-1', '2065840100000000001', 'FIRST', 'DIRECT_ALLIANCE', 'ALLIANCE', 'FIXED', NULL, 3.00, NULL, 22, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000104', '-1', '2065840100000000001', 'FIRST', 'PARENT_SERVICE_PROVIDER', 'ALLIANCE', 'FIXED', NULL, 1.00, NULL, 23, 'NOT_DELETE', NOW(), '1543837863788879871');

-- ============================
-- 第二步：创建复购分配规则 (REPURCHASE only - 复购无推荐人佣金)
-- ============================
INSERT IGNORE INTO shop_product_alloc_rule (id, tenant_id, product_id, order_type, role_code, alloc_type, alloc_value, fixed_amount, sort_code, delete_flag, create_time, create_user)
VALUES
-- 复购：仅区域代理+仓储+配送，无推荐人佣金
('2065840200000000201', '-1', '2065840100000000001', 'REPURCHASE', 'WAREHOUSE', 'FIXED', NULL, 2.00, 1, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000202', '-1', '2065840100000000001', 'REPURCHASE', 'DELIVERY_STATION', 'FIXED', NULL, 8.00, 2, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000203', '-1', '2065840100000000001', 'REPURCHASE', 'PROVINCE_AGENT', 'PERCENT', 1.0000, NULL, 3, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000204', '-1', '2065840100000000001', 'REPURCHASE', 'CITY_AGENT', 'PERCENT', 1.0000, NULL, 4, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000205', '-1', '2065840100000000001', 'REPURCHASE', 'DISTRICT_AGENT', 'PERCENT', 1.0000, NULL, 5, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065840200000000206', '-1', '2065840100000000001', 'REPURCHASE', 'INVESTMENT_CENTER', 'FIXED', NULL, 1.00, 6, 'NOT_DELETE', NOW(), '1543837863788879871');
