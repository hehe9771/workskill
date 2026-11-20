-- ============================================================
-- 模拟随机订单（基于 mock_user_01~03 + MOCK-DEMO-001/002）
-- 日期：2026-07-09
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260709_mock_random_orders_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 6 笔订单：3 待支付 + 3 已支付
INSERT IGNORE INTO `shop_order` (
  `id`, `tenant_id`, `order_no`, `pay_trade_no`, `user_id`, `user_name`,
  `order_status`, `pay_status`, `delivery_status`, `refund_status`,
  `total_amount`, `freight_amount`, `discount_amount`, `pay_amount`,
  `buyer_remark`, `pay_time`, `delete_flag`, `create_time`, `create_user`
) VALUES
('2067201500000000001', '-1', 'MOCK-ORD-20260709-001', 'MOCK-ORD-20260709-001', '2067201100000000001', '模拟用户张三', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '模拟下单-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), '1543837863788879871'),
('2067201500000000002', '-1', 'MOCK-ORD-20260709-002', 'MOCK-ORD-20260709-002', '2067201100000000002', '模拟用户李四', '20', '20', '10', '0', 68.00, 0.00, 0.00, 68.00, '模拟下单-已支付', DATE_SUB(NOW(), INTERVAL 4 DAY), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), '1543837863788879871'),
('2067201500000000003', '-1', 'MOCK-ORD-20260709-003', 'MOCK-ORD-20260709-003', '2067201100000000003', '模拟用户王五', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '随机联调-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), '1543837863788879871'),
('2067201500000000004', '-1', 'MOCK-ORD-20260709-004', 'MOCK-ORD-20260709-004', '2067201100000000001', '模拟用户张三', '20', '20', '10', '0', 68.00, 0.00, 0.00, 68.00, '青蓝 mock 茶叶', DATE_SUB(NOW(), INTERVAL 2 DAY), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), '1543837863788879871'),
('2067201500000000005', '-1', 'MOCK-ORD-20260709-005', 'MOCK-ORD-20260709-005', '2067201100000000002', '模拟用户李四', '10', '10', '10', '0', 39.90, 0.00, 0.00, 39.90, '测试订单-待支付', NULL, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), '1543837863788879871'),
('2067201500000000006', '-1', 'MOCK-ORD-20260709-006', 'MOCK-ORD-20260709-006', '2067201100000000003', '模拟用户王五', '20', '20', '10', '0', 39.90, 0.00, 0.00, 39.90, '自动种子订单', DATE_SUB(NOW(), INTERVAL 6 HOUR), 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), '1543837863788879871');

INSERT IGNORE INTO `shop_order_product` (
  `id`, `tenant_id`, `order_id`, `product_id`, `sku_id`, `product_name`, `spec_desc`,
  `price`, `quantity`, `total_amount`, `delete_flag`, `create_time`, `create_user`
) VALUES
('2067201510000000001', '-1', '2067201500000000001', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), '1543837863788879871'),
('2067201510000000002', '-1', '2067201500000000002', '2065841100000000002', '2066531100000000002', '青蓝甄选茶叶礼盒', '默认规格', 68.00, 1, 68.00, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), '1543837863788879871'),
('2067201510000000003', '-1', '2067201500000000003', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), '1543837863788879871'),
('2067201510000000004', '-1', '2067201500000000004', '2065841100000000002', '2066531100000000002', '青蓝甄选茶叶礼盒', '默认规格', 68.00, 1, 68.00, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), '1543837863788879871'),
('2067201510000000005', '-1', '2067201500000000005', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), '1543837863788879871'),
('2067201510000000006', '-1', '2067201500000000006', '2065841100000000001', '2066531100000000001', '青蓝体验装桶装水12L', '默认规格', 39.90, 1, 39.90, 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), '1543837863788879871');

INSERT IGNORE INTO `shop_order_address` (
  `id`, `tenant_id`, `order_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`,
  `delete_flag`, `create_time`, `create_user`
) VALUES
('2067201520000000001', '-1', '2067201500000000001', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 5 DAY), '1543837863788879871'),
('2067201520000000002', '-1', '2067201500000000002', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 4 DAY), '1543837863788879871'),
('2067201520000000003', '-1', '2067201500000000003', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 3 DAY), '1543837863788879871'),
('2067201520000000004', '-1', '2067201500000000004', '张三', '13910000001', '广东省', '广州市', '天河区', '体育西路188号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 2 DAY), '1543837863788879871'),
('2067201520000000005', '-1', '2067201500000000005', '李四', '13910000002', '广东省', '深圳市', '南山区', '科技园南路66号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 1 DAY), '1543837863788879871'),
('2067201520000000006', '-1', '2067201500000000006', '王五', '13910000003', '广东省', '东莞市', '南城区', '鸿福路100号', 'NOT_DELETE', DATE_SUB(NOW(), INTERVAL 6 HOUR), '1543837863788879871');

UPDATE `shop_product` SET `sales` = 3, `update_time` = NOW() WHERE `id` = '2065841100000000001' AND `product_code` = 'MOCK-DEMO-001';
UPDATE `shop_product` SET `sales` = 2, `update_time` = NOW() WHERE `id` = '2065841100000000002' AND `product_code` = 'MOCK-DEMO-002';
