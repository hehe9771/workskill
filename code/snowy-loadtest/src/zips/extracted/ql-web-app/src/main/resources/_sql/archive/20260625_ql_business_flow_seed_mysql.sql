
-- -------------------- 测试用户 ID 段 20672001xx --------------------
-- 省代理A 市代理B 区县C 服务商D 盟主E 仓储W 配送S 招商I

INSERT IGNORE INTO `client_user` (`id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `email`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', 'qlTestProvinceA', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '省代理A', '省代理A', '男', '13800000001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000002', 'qlTestCityB', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '市代理B', '市代理B', '男', '13800000002', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000003', 'qlTestDistrictC', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '区县代理C', '区县代理C', '男', '13800000003', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000004', 'qlTestServiceD', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '服务商D', '服务商D', '男', '13800000004', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000005', 'qlTestAllianceE', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '盟主E', '盟主E', '男', '13800000005', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000006', 'qlTestBuyerF', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '买家F', '买家F', '男', '13800000006', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000007', 'qlTestWarehouse', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '仓储中心', '仓储中心', '男', '13800000007', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000008', 'qlTestDelivery', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '配送站', '配送站', '男', '13800000008', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000009', 'qlTestInvest', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '招商中心', '招商中心', '男', '13800000009', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000010', 'qlTestBuyerO', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '无推荐人O', '无推荐人O', '男', '13800000010', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `identity_tag`, `region_province`, `region_city`, `region_district`, `commission_calc_enabled`, `voucher_balance`, `bound_service_provider_id`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200100000000001', '-1', 0, 0, 'PROVINCE_AGENT', '广东省', NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000002', '-1', 0, 0, 'CITY_AGENT', '广东省', '广州市', NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000003', '-1', 0, 0, 'DISTRICT_AGENT', '广东省', '广州市', '天河区', 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000004', '-1', 0, 0, 'SERVICE_PROVIDER', NULL, NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000005', '-1', 0, 0, 'ALLIANCE_LEADER', NULL, NULL, NULL, 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000006', '-1', 0, 0, NULL, NULL, NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000007', '-1', 0, 0, 'WAREHOUSE_CENTER', NULL, NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000008', '-1', 0, 0, 'DELIVERY_STATION', '广东省', '广州市', '天河区', 'Y', 0, '2067200100000000004', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000009', '-1', 0, 0, 'INVESTMENT_CENTER', NULL, NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200100000000010', '-1', 0, 0, NULL, NULL, NULL, NULL, 'Y', 0, NULL, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 分销关系：F->E->D
INSERT IGNORE INTO `agent_user` (`id`, `tenant_id`, `user_id`, `parent_user_id`, `level`, `status`, `money`, `unsettle_money`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067200200000000001', '-1', '2067200100000000005', '2067200100000000004', 1, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067200200000000002', '-1', '2067200100000000006', '2067200100000000005', 2, 'ENABLE', 0, 0, 'NOT_DELETE', NOW(), '1543837863788879871');

-- C端登录必需的 client_user_ext
INSERT IGNORE INTO `client_user_ext` (`id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
SELECT CONCAT('206720030', LPAD(SUBSTRING(id, 10), 12, '0')), id, 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM `client_user` WHERE account LIKE 'qlTest%';
