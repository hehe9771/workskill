-- ============================================================
-- 补齐招商管理全部角色实例 + 会员身份（广州天河测试链）
-- 覆盖：股东、联创、省/市分公司、省/市/区代理、招商中心、服务商、推广商、配送站
-- 密码：123456（与 qlTest 系列一致）
-- 日期：2026-06-27
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @PWD = '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb';
SET @CU = '1543837863788879871';
SET @SP = '2067200100000000004';

-- -------------------- 1. 确保角色类型/层级存在 --------------------
INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000001', '-1', 'shareholder', '股东', 'NO', 'NO', 'NO', 'YES', 'NO', 'NO', 'crown', '全局分红-199名股东按营业额分红', 1, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000001');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000002', '-1', 'cofounder', '联创', 'NO', 'NO', 'NO', 'YES', 'NO', 'NO', 'star', '全局分红-27名联创按营业额分红', 2, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000002');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000003', '-1', 'branch', '分公司', 'YES', 'NO', 'NO', 'YES', 'NO', 'NO', 'building-2', '区域管理-省分公司/市分公司', 3, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000003');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000004', '-1', 'agent', '代理', 'YES', 'YES', 'NO', 'YES', 'NO', 'YES', 'user-check', '区域代理-省/市/区县代理', 4, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000004');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000005', '-1', 'investment', '招商服务中心', 'YES', 'NO', 'NO', 'YES', 'NO', 'NO', 'briefcase', '服务区县拓展业务', 5, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000005');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000006', '-1', 'mall', '商城推广', 'NO', 'YES', 'YES', 'NO', 'NO', 'YES', 'shopping-cart', '推荐链-服务商/推广商', 6, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000006');

INSERT INTO `biz_role_type` (`id`, `tenant_id`, `type_code`, `type_name`, `has_region`, `has_ladder`, `in_mall_chain`, `in_biz_chain`, `in_delivery_chain`, `in_cloud_warehouse`, `icon`, `description`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200100000000007', '-1', 'logistics', '仓储配送', 'YES', 'NO', 'NO', 'NO', 'YES', 'NO', 'truck', '物流服务-仓储中心/配送站', 7, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_type` WHERE `id` = '2067200100000000007');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000001', '-1', '2067200100000000001', 'default', '股东', NULL, 1, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000001');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000002', '-1', '2067200100000000002', 'default', '联创', NULL, 2, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000002');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000003', '-1', '2067200100000000003', 'province', '省分公司', 'province', 3, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000003');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000004', '-1', '2067200100000000003', 'city', '市分公司', 'city', 4, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000004');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000005', '-1', '2067200100000000004', 'province', '省代理', 'province', 5, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000005');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000006', '-1', '2067200100000000004', 'city', '市代理', 'city', 6, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000006');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000007', '-1', '2067200100000000004', 'district', '区县代理', 'district', 7, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000007');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000008', '-1', '2067200100000000005', 'district', '区县招商中心', 'district', 8, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000008');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000009', '-1', '2067200100000000006', 'provider', '服务商', NULL, 9, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000009');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000010', '-1', '2067200100000000006', 'promoter', '推广商', NULL, 10, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000010');

INSERT INTO `biz_role_level` (`id`, `tenant_id`, `type_id`, `level_code`, `level_name`, `region_granularity`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200200000000012', '-1', '2067200100000000007', 'station', '配送站', 'district', 12, 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role_level` WHERE `id` = '2067200200000000012');

-- -------------------- 2. qlTest 主链用户（1-9） --------------------
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', '-1', 'qlTestProvinceA', @PWD, '省代理A', '省代理A', '男', '13800000001', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000002', '-1', 'qlTestCityB', @PWD, '市代理B', '市代理B', '男', '13800000002', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000003', '-1', 'qlTestDistrictC', @PWD, '区县代理C', '区县代理C', '男', '13800000003', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000004', '-1', 'qlTestServiceD', @PWD, '服务商D', '服务商D', '男', '13800000004', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000005', '-1', 'qlTestAllianceE', @PWD, '盟主E', '盟主E', '男', '13800000005', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000007', '-1', 'qlTestWarehouse', @PWD, '仓储中心', '仓储中心', '男', '13800000007', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000008', '-1', 'qlTestDelivery', @PWD, '配送站', '配送站', '男', '13800000008', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000009', '-1', 'qlTestInvest', @PWD, '招商中心', '招商中心', '男', '13800000009', 'ENABLE', 'NOT_DELETE', NOW(), @CU);

-- 新增：股东、联创、省分公司、市分公司、推广商
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000011', '-1', 'qlTestShareholder', @PWD, '股东', '股东', '男', '13800000011', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000012', '-1', 'qlTestCofounder', @PWD, '联创', '联创', '男', '13800000012', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000013', '-1', 'qlTestProvBranch', @PWD, '省分公司', '省分公司', '男', '13800000013', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000014', '-1', 'qlTestCityBranch', @PWD, '市分公司', '市分公司', '男', '13800000014', 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200100000000015', '-1', 'qlTestPromoter', @PWD, '推广商', '推广商', '男', '13800000015', 'ENABLE', 'NOT_DELETE', NOW(), @CU);

INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
SELECT CONCAT('20672003', SUBSTRING(id, 10)), id, 'SYSTEM_ADD', 'NOT_DELETE', NOW(), @CU
FROM `client_user`
WHERE id IN (
    '2067200100000000001','2067200100000000002','2067200100000000003','2067200100000000004',
    '2067200100000000005','2067200100000000007','2067200100000000008','2067200100000000009',
    '2067200100000000011','2067200100000000012','2067200100000000013','2067200100000000014','2067200100000000015'
);

-- 会员身份与区域
INSERT INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', '-1', 0, 0, 'PROVINCE_AGENT', '广东省', NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000002', '-1', 0, 0, 'CITY_AGENT', '广东省', '广州市', NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000003', '-1', 0, 0, 'DISTRICT_AGENT', '广东省', '广州市', '天河区', 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000004', '-1', 0, 0, 'SERVICE_PROVIDER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000005', '-1', 0, 0, 'ALLIANCE_LEADER', NULL, NULL, NULL, 'Y', @SP, 'NOT_DELETE', NOW(), @CU),
('2067200100000000007', '-1', 0, 0, 'WAREHOUSE_CENTER', '广东省', '广州市', NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000008', '-1', 0, 0, 'DELIVERY_STATION', '广东省', '广州市', '天河区', 'Y', @SP, 'NOT_DELETE', NOW(), @CU),
('2067200100000000009', '-1', 0, 0, 'INVESTMENT_CENTER', '广东省', '广州市', '天河区', 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000011', '-1', 0, 0, 'SHAREHOLDER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000012', '-1', 0, 0, 'CO_FOUNDER', NULL, NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000013', '-1', 0, 0, 'PROVINCE_AGENT', '广东省', NULL, NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000014', '-1', 0, 0, 'CITY_AGENT', '广东省', '广州市', NULL, 'Y', NULL, 'NOT_DELETE', NOW(), @CU),
('2067200100000000015', '-1', 0, 0, 'PROMOTER', NULL, NULL, NULL, 'Y', @SP, 'NOT_DELETE', NOW(), @CU)
ON DUPLICATE KEY UPDATE
    identity_tag = VALUES(identity_tag),
    region_province = VALUES(region_province),
    region_city = VALUES(region_city),
    region_district = VALUES(region_district),
    commission_calc_enabled = VALUES(commission_calc_enabled),
    bound_service_provider_id = VALUES(bound_service_provider_id);

-- 推广关系：推广商 → 服务商；盟主 → 服务商
INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200200000000005', '-1', '2067200100000000005', @SP, 1, 'ENABLE', 'NOT_DELETE', NOW(), @CU),
('2067200200000000015', '-1', '2067200100000000015', @SP, 1, 'ENABLE', 'NOT_DELETE', NOW(), @CU);

-- -------------------- 3. 招商角色实例 biz_role（11 类全部启用） --------------------
INSERT INTO `biz_role` (`id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `type_id`, `level_id`, `referrer_role_id`, `province`, `city`, `district`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200300000000001', '-1', 'BIZ20260627001', '2067200100000000001', '省代理A', '2067200100000000004', '2067200200000000005', NULL, '广东省', NULL, NULL, 0, 0, 'admin_create', 'active', '省代', 'NOT_DELETE', NOW(), @CU),
('2067200300000000002', '-1', 'BIZ20260627002', '2067200100000000002', '市代理B', '2067200100000000004', '2067200200000000006', NULL, '广东省', '广州市', NULL, 0, 0, 'admin_create', 'active', '市代', 'NOT_DELETE', NOW(), @CU),
('2067200300000000003', '-1', 'BIZ20260627003', '2067200100000000003', '区县代理C', '2067200100000000004', '2067200200000000007', NULL, '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', '区代', 'NOT_DELETE', NOW(), @CU),
('2067200300000000004', '-1', 'BIZ20260627004', '2067200100000000004', '服务商D', '2067200100000000006', '2067200200000000009', NULL, NULL, NULL, NULL, 39800, 39800, 'admin_create', 'active', '服务商', 'NOT_DELETE', NOW(), @CU),
('2067200300000000007', '-1', 'BIZ20260627007', '2067200100000000008', '配送站', '2067200100000000007', '2067200200000000012', '2067200300000000004', '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', '配送站', 'NOT_DELETE', NOW(), @CU),
('2067200300000000008', '-1', 'BIZ20260627008', '2067200100000000009', '招商中心', '2067200100000000005', '2067200200000000008', NULL, '广东省', '广州市', '天河区', 0, 0, 'admin_create', 'active', '招商中心', 'NOT_DELETE', NOW(), @CU),
('2067200300000000010', '-1', 'BIZ20260627010', '2067200100000000011', '股东', '2067200100000000001', '2067200200000000001', NULL, NULL, NULL, NULL, 0, 0, 'admin_create', 'active', '股东', 'NOT_DELETE', NOW(), @CU),
('2067200300000000011', '-1', 'BIZ20260627011', '2067200100000000012', '联创', '2067200100000000002', '2067200200000000002', NULL, NULL, NULL, NULL, 0, 0, 'admin_create', 'active', '联创', 'NOT_DELETE', NOW(), @CU),
('2067200300000000012', '-1', 'BIZ20260627012', '2067200100000000013', '省分公司', '2067200100000000003', '2067200200000000003', NULL, '广东省', NULL, NULL, 0, 0, 'admin_create', 'active', '省分公司', 'NOT_DELETE', NOW(), @CU),
('2067200300000000013', '-1', 'BIZ20260627013', '2067200100000000014', '市分公司', '2067200100000000003', '2067200200000000004', NULL, '广东省', '广州市', NULL, 0, 0, 'admin_create', 'active', '市分公司', 'NOT_DELETE', NOW(), @CU),
('2067200300000000014', '-1', 'BIZ20260627014', '2067200100000000015', '推广商', '2067200100000000006', '2067200200000000010', '2067200300000000004', NULL, NULL, NULL, 0, 0, 'admin_create', 'active', '推广商', 'NOT_DELETE', NOW(), @CU)
ON DUPLICATE KEY UPDATE
    user_name = VALUES(user_name),
    type_id = VALUES(type_id),
    level_id = VALUES(level_id),
    referrer_role_id = VALUES(referrer_role_id),
    province = VALUES(province),
    city = VALUES(city),
    district = VALUES(district),
    status = 'active',
    remark = VALUES(remark),
    delete_flag = 'NOT_DELETE';

-- 配送站业务表
INSERT IGNORE INTO `delivery_station` (`id`, `tenant_id`, `user_id`, `station_name`, `station_address`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES ('2067100200000000001', '-1', '2067200100000000008', '天河配送站', '广东省广州市天河区体育西路100号', 'ENABLE', 'NOT_DELETE', NOW(), @CU);
