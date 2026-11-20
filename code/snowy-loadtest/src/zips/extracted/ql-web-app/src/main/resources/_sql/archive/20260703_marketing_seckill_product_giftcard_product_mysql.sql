-- ============================================================
-- 营销模块 Phase2：秒杀商品/SKU + 礼品卡兑换商品 + C端权限
-- 日期：2026-07-03
-- ============================================================

CREATE TABLE IF NOT EXISTS `marketing_seckill_product` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '秒杀活动ID',
    `shop_product_id` varchar(20) DEFAULT NULL COMMENT '商城商品ID',
    `seckill_title` varchar(255) DEFAULT NULL COMMENT '秒杀标题',
    `seckill_intro` varchar(500) DEFAULT NULL COMMENT '简介',
    `main_image` varchar(500) DEFAULT NULL COMMENT '主图',
    `slider_images` varchar(4000) DEFAULT NULL COMMENT '轮播图逗号分隔',
    `description` text COMMENT '详情',
    `seckill_price` decimal(10,2) DEFAULT NULL COMMENT '展示秒杀价',
    `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
    `cost_price` decimal(10,2) DEFAULT NULL COMMENT '成本价',
    `stock` int DEFAULT 0 COMMENT '总库存',
    `sales_count` int DEFAULT 0 COMMENT '销量',
    `total_limit` int DEFAULT 0 COMMENT '限购总量0不限',
    `single_buy_limit` int DEFAULT 0 COMMENT '单次限购0不限',
    `time_slot_ids` varchar(2000) DEFAULT NULL COMMENT '参与时段',
    `listing_status` varchar(16) DEFAULT 'ON' COMMENT 'ON/OFF',
    `is_hot` varchar(8) DEFAULT 'NO' COMMENT 'YES/NO',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_seckill_product_activity` (`activity_id`),
    KEY `idx_seckill_product_shop` (`shop_product_id`),
    KEY `idx_seckill_product_listing` (`listing_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品';

CREATE TABLE IF NOT EXISTS `marketing_seckill_sku` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '活动ID',
    `seckill_product_id` varchar(20) DEFAULT NULL COMMENT '秒杀商品ID',
    `shop_sku_id` varchar(20) DEFAULT NULL COMMENT '商城SKU ID',
    `spec_desc` varchar(255) DEFAULT NULL COMMENT '规格描述',
    `sku_image` varchar(500) DEFAULT NULL COMMENT '规格图',
    `seckill_price` decimal(10,2) DEFAULT NULL COMMENT '秒杀价',
    `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
    `stock` int DEFAULT 0 COMMENT '库存',
    `sales_count` int DEFAULT 0 COMMENT '销量',
    `enabled` varchar(8) DEFAULT 'YES' COMMENT 'YES/NO',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_seckill_sku_product` (`seckill_product_id`),
    KEY `idx_seckill_sku_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀规格';

CREATE TABLE IF NOT EXISTS `marketing_giftcard_product` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `giftcard_id` varchar(20) DEFAULT NULL COMMENT '礼品卡ID',
    `shop_product_id` varchar(20) DEFAULT NULL COMMENT '商品ID',
    `shop_sku_id` varchar(20) DEFAULT NULL COMMENT 'SKU ID',
    `product_name` varchar(255) DEFAULT NULL COMMENT '商品名称',
    `spec_desc` varchar(255) DEFAULT NULL COMMENT '规格描述',
    `main_image` varchar(500) DEFAULT NULL COMMENT '商品图',
    `gift_quantity` int DEFAULT 1 COMMENT '赠送数量',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_giftcard_product_giftcard` (`giftcard_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换卡商品';

-- 秒杀商品按钮
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067070500000000117','2067070500000000118');
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000117', '-1', '2067070100000000006', '添加商品', NULL, 'marketingSeckillProductAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 7, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000118', '-1', '2067070100000000006', '编辑商品', NULL, 'marketingSeckillProductEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 8, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000006","buttonInfo":["2067070500000000111","2067070500000000112","2067070500000000113","2067070500000000114","2067070500000000115","2067070500000000116","2067070500000000117","2067070500000000118"]}'
WHERE `OBJECT_ID` = '2067070100000000006' AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE';

-- API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067070600000000301' AND '2067070600000000320';
INSERT INTO `SYS_RELATION` VALUES
('2067070600000000301', '-1', '1570687866138206208', '/marketing/seckill/product/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000302', '-1', '1570687866138206208', '/marketing/seckill/product/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000303', '-1', '1570687866138206208', '/marketing/seckill/product/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000304', '-1', '1570687866138206208', '/marketing/seckill/product/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000305', '-1', '1570687866138206208', '/marketing/seckill/product/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000306', '-1', '1570687866138206208', '/marketing/seckill/product/changeListingStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/product/changeListingStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000307', '-1', '1570687866138206208', '/marketing/giftcard/product/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/product/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000308', '-1', '1570687866138206208', '/marketing/giftcard/product/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/product/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000309', '-1', '1570687866138206208', '/marketing/seckill/client/timeSlotList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/client/timeSlotList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000310', '-1', '1570687866138206208', '/marketing/seckill/client/productPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/client/productPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000311', '-1', '1570687866138206208', '/marketing/seckill/client/productDetail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/client/productDetail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000312', '-1', '1570687866138206208', '/marketing/giftcard/client/verify', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/client/verify","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070600000000313', '-1', '1570687866138206208', '/marketing/giftcard/client/receive', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/client/receive","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
