-- ============================================================
-- 少量模拟 C 端用户 + 商品 + 菜单图标修复 + 权限 JSON 补全
-- 密码均为 123456（hash: 207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb）
-- 日期：2026-07-08
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260708_mock_users_products_icon_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- -------------------- 1. 模拟 C 端用户（3 个普通消费者） --------------------
INSERT IGNORE INTO `client_user` (`id`, `tenant_id`, `account`, `password`, `name`, `nickname`, `gender`, `phone`, `email`, `user_status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201100000000001', '-1', 'mock_user_01', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '模拟用户张三', '张三', '男', '13910000001', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201100000000002', '-1', 'mock_user_02', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '模拟用户李四', '李四', '女', '13910000002', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201100000000003', '-1', 'mock_user_03', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '模拟用户王五', '王五', '男', '13910000003', NULL, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `CLIENT_USER_EXT` (`id`, `tenant_id`, `user_id`, `source_from_type`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201300000000001', '-1', '2067201100000000001', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201300000000002', '-1', '2067201100000000002', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201300000000003', '-1', '2067201100000000003', 'SYSTEM_ADD', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201100000000001', '-1', 100.00, 200, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201100000000002', '-1', 50.00, 80, 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201100000000003', '-1', 30.00, 50, 'NOT_DELETE', NOW(), '1543837863788879871');

-- 收货地址（供后续随机下单使用）
INSERT IGNORE INTO `member_user_address` (`id`, `tenant_id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067201400000000001', '-1', '2067201100000000001', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201400000000002', '-1', '2067201100000000002', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067201400000000003', '-1', '2067201100000000003', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

-- -------------------- 2. 模拟商品（2 个可下单 SKU，兼容基础表结构） --------------------
INSERT IGNORE INTO `shop_product` (`id`, `tenant_id`, `category_id`, `product_name`, `product_code`, `summary`, `first_price`, `repurchase_price`, `cost_price`, `default_sku_id`, `stock`, `sales`, `sort_code`, `is_hot`, `status`, `delivery_mode`, `description`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2065841100000000001', '-1', '2065800100000000001', '青蓝体验装桶装水12L', 'MOCK-DEMO-001', '模拟数据-体验购桶装水，首单39.9复购29.9', 39.90, 29.90, 12.00, '2066531100000000001', 9999, 0, 5, 'Y', 'ON', 'MALL', '用于联调/测试的模拟水产品', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2065841100000000002', '-1', '2065800100000000002', '青蓝甄选茶叶礼盒', 'MOCK-DEMO-002', '模拟数据-非水产品，固定价68元', 68.00, 68.00, 35.00, '2066531100000000002', 5000, 0, 6, 'N', 'ON', 'MALL', '用于联调/测试的模拟非水产品', 'NOT_DELETE', NOW(), '1543837863788879871');

INSERT IGNORE INTO `shop_product_sku` (`id`, `tenant_id`, `product_id`, `spec_desc`, `sku_code`, `first_price`, `repurchase_price`, `cost_price`, `stock`, `sales`, `is_default`, `status`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2066531100000000001', '-1', '2065841100000000001', '默认规格', 'MOCK-DEMO-001-DEF', 39.90, 29.90, 12.00, 9999, 0, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2066531100000000002', '-1', '2065841100000000002', '默认规格', 'MOCK-DEMO-002-DEF', 68.00, 68.00, 35.00, 5000, 0, 'YES', 'ON', 'NOT_DELETE', NOW(), '1543837863788879871');

-- -------------------- 3. 招商中心菜单图标（Ant Design 格式） --------------------
UPDATE `SYS_RESOURCE` SET `TITLE` = '招商中心', `ICON` = 'fund-projection-screen-outlined', `COLOR` = '#13C2C2', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000001';

UPDATE `SYS_RESOURCE` SET `ICON` = 'user-check-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000002';
UPDATE `SYS_RESOURCE` SET `ICON` = 'shopping-cart-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000003';
UPDATE `SYS_RESOURCE` SET `ICON` = 'rise-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000004';
UPDATE `SYS_RESOURCE` SET `ICON` = 'aim-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000005';
UPDATE `SYS_RESOURCE` SET `ICON` = 'gift-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000006';
UPDATE `SYS_RESOURCE` SET `ICON` = 'container-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000007';
UPDATE `SYS_RESOURCE` SET `ICON` = 'filter-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000008';
UPDATE `SYS_RESOURCE` SET `ICON` = 'branches-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000009';
UPDATE `SYS_RESOURCE` SET `ICON` = 'dollar-outlined', `UPDATE_TIME` = NOW() WHERE `ID` = '2067200000000000010';

-- -------------------- 4. 登录权限 JSON 空值修复 --------------------
UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(`EXT_JSON`, '$.buttonInfo', JSON_ARRAY())
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `EXT_JSON` IS NOT NULL
  AND JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo') IS NULL;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(`EXT_JSON`, '$.scopeCategory', 'SCOPE_ALL')
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_PERMISSION', 'SYS_USER_HAS_PERMISSION')
  AND `EXT_JSON` IS NOT NULL
  AND JSON_EXTRACT(`EXT_JSON`, '$.scopeCategory') IS NULL;
