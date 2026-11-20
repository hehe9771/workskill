-- ============================================================
-- 营销积分：商品赠分 / 订单字段 / 签到 / 积分商品 / 菜单权限
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 商品赠送积分 ----------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'give_points');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_product` ADD COLUMN `give_points` int DEFAULT 0 COMMENT ''购买1件赠送积分'' AFTER `sign_times`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 订单积分字段 ----------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'gift_points');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `gift_points` int DEFAULT 0 COMMENT ''应赠积分快照'' AFTER `pay_amount`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'gift_points_refunded');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `gift_points_refunded` int DEFAULT 0 COMMENT ''已扣回赠分累计'' AFTER `gift_points`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'points_product_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `points_product_id` varchar(20) DEFAULT NULL COMMENT ''积分兑换商品ID'' AFTER `gift_points_refunded`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'points_amount');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `points_amount` int DEFAULT 0 COMMENT ''实扣积分'' AFTER `points_product_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 积分流水幂等 biz_id ----------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_points_log' AND COLUMN_NAME = 'biz_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `member_points_log` ADD COLUMN `biz_id` varchar(64) DEFAULT NULL COMMENT ''业务幂等键'' AFTER `order_no`, ADD INDEX `idx_points_log_scene_biz` (`scene`, `biz_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 签到配置（与首单红包 member_first_order_sign 分离） ----------
CREATE TABLE IF NOT EXISTS `marketing_points_sign_config` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `enabled` varchar(8) DEFAULT 'Y' COMMENT 'Y/N',
    `cycle_days` int DEFAULT 7 COMMENT '周期天数',
    `reset_on_break` varchar(8) DEFAULT 'Y' COMMENT '断签重置 Y/N',
    `rules_json` text COMMENT '阶梯JSON',
    `delete_flag` varchar(255) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分每日签到配置';

CREATE TABLE IF NOT EXISTS `marketing_points_sign_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `sign_date` date NOT NULL COMMENT '签到日(上海时区)',
    `consecutive_days` int DEFAULT 1,
    `points` int DEFAULT 0,
    `config_id` varchar(20) DEFAULT NULL,
    `delete_flag` varchar(255) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_points_sign_user_date` (`user_id`, `sign_date`),
    KEY `idx_points_sign_date` (`sign_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分每日签到记录';

CREATE TABLE IF NOT EXISTS `marketing_points_product` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) DEFAULT NULL COMMENT '商城商品ID(兼容可空)',
    `sku_id` varchar(20) DEFAULT NULL,
    `product_name` varchar(128) DEFAULT NULL COMMENT '商品名称',
    `main_image` varchar(512) DEFAULT NULL COMMENT '主图',
    `detail_content` mediumtext COMMENT '商品详情',
    `exchange_points` int NOT NULL COMMENT '所需积分',
    `exchange_amount` decimal(18,2) DEFAULT 0.00 COMMENT '所需现金,0=纯积分',
    `stock` int DEFAULT 0,
    `sold` int DEFAULT 0,
    `limit_per_user` int DEFAULT 0 COMMENT '0=不限',
    `listing_status` varchar(8) DEFAULT 'OFF' COMMENT 'ON/OFF',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(255) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_mpp_product` (`product_id`, `sku_id`),
    KEY `idx_mpp_listing` (`listing_status`, `sort_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换商品';

-- ---------- 菜单（营销模块下） ----------
DELETE FROM `SYS_RELATION` WHERE `ID` IN (
    '2067080500000000101', '2067080500000000102', '2067080500000000103'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067080500000000001', '2067080500000000002', '2067080500000000003',
    '2067080500000000011', '2067080500000000012', '2067080500000000013',
    '2067080500000000021', '2067080500000000022', '2067080500000000023',
    '2067080500000000024', '2067080500000000025', '2067080500000000026',
    '2067080500000000031', '2067080500000000032', '2067080500000000033'
);

INSERT INTO `SYS_RESOURCE` VALUES (
    '2067080500000000001', '-1', '0', '签到设置', 'marketingPointsSign', 'MktPtsSign',
    'MENU', '2067070100000000001', 'MENU', '/marketing/points/sign', 'marketing/points/sign/index',
    'calendar-outlined', NULL, 'YES', 'YES', 'YES', 70,
    NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
);
INSERT INTO `SYS_RESOURCE` VALUES (
    '2067080500000000002', '-1', '0', '积分商品', 'marketingPointsProduct', 'MktPtsProd',
    'MENU', '2067070100000000001', 'MENU', '/marketing/points/product', 'marketing/points/product/index',
    'gift-outlined', NULL, 'YES', 'YES', 'YES', 80,
    NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
);
INSERT INTO `SYS_RESOURCE` VALUES (
    '2067080500000000003', '-1', '0', '积分兑换订单', 'marketingPointsOrder', 'MktPtsOrd',
    'MENU', '2067070100000000001', 'MENU', '/marketing/points/order', 'marketing/points/order/index',
    'shopping-outlined', NULL, 'YES', 'YES', 'YES', 90,
    NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
);

-- 签到设置按钮
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000011', '-1', '2067080500000000001', '保存', NULL, 'marketingPointsSignSave', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000012', '-1', '2067080500000000001', '签到流水', NULL, 'marketingPointsSignLog', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 积分商品按钮
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000021', '-1', '2067080500000000002', '新增', NULL, 'marketingPointsProductAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000022', '-1', '2067080500000000002', '编辑', NULL, 'marketingPointsProductEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000023', '-1', '2067080500000000002', '删除', NULL, 'marketingPointsProductDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000024', '-1', '2067080500000000002', '改上架', NULL, 'marketingPointsProductListing', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 积分兑换订单按钮
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000031', '-1', '2067080500000000003', '详情', NULL, 'marketingPointsOrderDetail', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067080500000000032', '-1', '2067080500000000003', '发货', NULL, 'marketingPointsOrderDeliver', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

INSERT INTO `SYS_RELATION` VALUES ('2067080500000000101', '-1', '1570687866138206208', '2067080500000000001', 'SYS_ROLE_HAS_RESOURCE',
    '{"menuId":"2067080500000000001","buttonInfo":["2067080500000000011","2067080500000000012"]}');
INSERT INTO `SYS_RELATION` VALUES ('2067080500000000102', '-1', '1570687866138206208', '2067080500000000002', 'SYS_ROLE_HAS_RESOURCE',
    '{"menuId":"2067080500000000002","buttonInfo":["2067080500000000021","2067080500000000022","2067080500000000023","2067080500000000024"]}');
INSERT INTO `SYS_RELATION` VALUES ('2067080500000000103', '-1', '1570687866138206208', '2067080500000000003', 'SYS_ROLE_HAS_RESOURCE',
    '{"menuId":"2067080500000000003","buttonInfo":["2067080500000000031","2067080500000000032"]}');

-- API 权限（超管角色）
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067080500000000201' AND '2067080500000000230';
INSERT INTO `SYS_RELATION` VALUES
('2067080500000000201', '-1', '1570687866138206208', '/marketing/points/sign/config/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/config/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000202', '-1', '1570687866138206208', '/marketing/points/sign/config/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/config/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000203', '-1', '1570687866138206208', '/marketing/points/sign/log/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/log/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000204', '-1', '1570687866138206208', '/marketing/points/sign/client/status', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/client/status","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000205', '-1', '1570687866138206208', '/marketing/points/sign/client/sign', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/client/sign","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000206', '-1', '1570687866138206208', '/marketing/points/sign/client/logs', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/sign/client/logs","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000207', '-1', '1570687866138206208', '/marketing/points/product/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000208', '-1', '1570687866138206208', '/marketing/points/product/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000209', '-1', '1570687866138206208', '/marketing/points/product/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000210', '-1', '1570687866138206208', '/marketing/points/product/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000211', '-1', '1570687866138206208', '/marketing/points/product/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000212', '-1', '1570687866138206208', '/marketing/points/product/changeListingStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/product/changeListingStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000213', '-1', '1570687866138206208', '/marketing/points/exchange/client/preview', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/exchange/client/preview","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000214', '-1', '1570687866138206208', '/marketing/points/exchange/client/create', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/exchange/client/create","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000215', '-1', '1570687866138206208', '/marketing/points/order/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/order/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000216', '-1', '1570687866138206208', '/marketing/points/order/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/order/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080500000000217', '-1', '1570687866138206208', '/marketing/points/order/deliver', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/points/order/deliver","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
