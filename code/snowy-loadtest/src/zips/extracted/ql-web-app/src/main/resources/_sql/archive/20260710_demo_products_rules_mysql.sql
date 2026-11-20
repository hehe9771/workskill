-- Demo products + alloc rules (prod-safe, no broken seed_test_data dependency)
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';

INSERT IGNORE INTO `shop_product_category` (`id`, `parent_id`, `category_name`, `level`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065800100000000001', '0', '桶装水', 1, 10, 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2065800100000000002', '0', '非水产品', 1, 20, 'ENABLE', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `status`, `delivery_mode`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840100000000001', '-1', '2065800100000000001', '青蓝山泉桶装水18.9L', 'QLSQ-TZS-001', '天然山泉水18.9L', 39.80, 29.80, 15.00, '2066530100000000001', 9999, 'ON', 'MALL', 'NOT_DELETE', NOW(), @CU),
('2065840100000000002', '-1', '2065800100000000002', '青蓝优选东北大米5kg', 'QLYX-DM-001', '东北大米5kg', 49.90, 49.90, 30.00, '2066530100000000002', 5000, 'ON', 'MALL', 'NOT_DELETE', NOW(), @CU),
('2065840100000000003', '-1', '2065800100000000002', '青蓝优选花生油5L', 'QLYX-HY-001', '花生油5L', 99.00, 99.00, 55.00, '2066530100000000003', 3000, 'ON', 'MALL', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2066530100000000001', '-1', '2065840100000000001', '默认规格', 'QLSQ-TZS-001-DEF', 39.80, 29.80, 15.00, 9999, 'YES', 'ON', 'NOT_DELETE', NOW(), @CU),
('2066530100000000002', '-1', '2065840100000000002', '默认规格', 'QLYX-DM-001-DEF', 49.90, 49.90, 30.00, 5000, 'YES', 'ON', 'NOT_DELETE', NOW(), @CU),
('2066530100000000003', '-1', '2065840100000000003', '默认规格', 'QLYX-HY-001-DEF', 99.00, 99.00, 55.00, 3000, 'YES', 'ON', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `shop_product_alloc_rule` (`id`, `tenant_id`, `product_id`, `order_type`, `role_code`, `scene_type`, `alloc_type`, `alloc_value`, `fixed_amount`, `refer_rate`, `condition_type`, `condition_value`, `immediate_amount`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065840200000000001', '-1', '2065840100000000001', 'ANY', 'WAREHOUSE', NULL, 'FIXED', NULL, 2.00, NULL, 'NONE', NULL, NULL, 1, 'NOT_DELETE', NOW(), @CU),
('2065840200000000002', '-1', '2065840100000000001', 'ANY', 'DELIVERY_STATION', NULL, 'FIXED', NULL, 8.00, NULL, 'NONE', NULL, NULL, 2, 'NOT_DELETE', NOW(), @CU),
('2065840200000000003', '-1', '2065840100000000001', 'ANY', 'INVESTMENT_CENTER', NULL, 'FIXED', NULL, 1.00, NULL, 'CUMULATIVE_BOXES', 10000.00, 0.20, 3, 'NOT_DELETE', NOW(), @CU),
('2065840200000000004', '-1', '2065840100000000001', 'ANY', 'PROVINCE_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 10, 'NOT_DELETE', NOW(), @CU),
('2065840200000000005', '-1', '2065840100000000001', 'ANY', 'CITY_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 11, 'NOT_DELETE', NOW(), @CU),
('2065840200000000006', '-1', '2065840100000000001', 'ANY', 'DISTRICT_AGENT', NULL, 'PERCENT', 1.0000, NULL, NULL, 'NONE', NULL, NULL, 12, 'NOT_DELETE', NOW(), @CU),
('2065840200000000007', '-1', '2065840100000000001', 'ANY', 'DIRECT_REFERRER', 'REFERRER', 'FIXED', NULL, 4.00, NULL, 'NONE', NULL, NULL, 20, 'NOT_DELETE', NOW(), @CU),
('2065840200000000008', '-1', '2065840100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'REFERRER', 'PERCENT', NULL, NULL, 20.0000, 'NONE', NULL, NULL, 21, 'NOT_DELETE', NOW(), @CU),
('2065840200000000009', '-1', '2065840100000000001', 'ANY', 'DIRECT_ALLIANCE', 'ALLIANCE', 'FIXED', NULL, 3.00, NULL, 'NONE', NULL, NULL, 22, 'NOT_DELETE', NOW(), @CU),
('2065840200000000010', '-1', '2065840100000000001', 'ANY', 'PARENT_SERVICE_PROVIDER', 'ALLIANCE', 'FIXED', NULL, 1.00, NULL, 'NONE', NULL, NULL, 23, 'NOT_DELETE', NOW(), @CU);

-- 推广员甲（commission chain ORD105 依赖）
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000301', '-1', 'promoter_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '推广员甲', '推广员甲', '男', '13900200001', 'ENABLE', 'NOT_DELETE', NOW(), @CU);
INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200300000000301', '2067200100000000301', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU);
INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `commission_calc_enabled`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200100000000301', '-1', 0, 0, 'PROMOTER', 'Y', '2067200100000000004', 'NOT_DELETE', NOW(), @CU);
INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067200200000000301', '-1', '2067200100000000301', '2067200100000000004', 1, 'ENABLE', 'NOT_DELETE', NOW(), @CU);
