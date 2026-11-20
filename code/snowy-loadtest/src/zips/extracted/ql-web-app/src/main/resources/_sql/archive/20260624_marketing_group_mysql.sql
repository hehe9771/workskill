-- ============================================================
-- 营销模块：拼团活动 + 规格 + 开团记录 + 参与记录 + 权限
-- ============================================================

CREATE TABLE IF NOT EXISTS `marketing_group_activity` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `product_source` varchar(32) DEFAULT 'SHOP' COMMENT '商品来源 SHOP商城 INDEPENDENT独立',
    `shop_product_id` varchar(20) DEFAULT NULL COMMENT '商城商品ID',
    `group_name` varchar(50) DEFAULT NULL COMMENT '拼团名称',
    `group_intro` varchar(500) DEFAULT NULL COMMENT '拼团简介',
    `unit` varchar(32) DEFAULT '件' COMMENT '单位',
    `main_image` varchar(500) DEFAULT NULL COMMENT '主图',
    `slider_images` varchar(4000) DEFAULT NULL COMMENT '轮播图逗号分隔',
    `description` text COMMENT '商品详情',
    `activity_start_time` datetime DEFAULT NULL COMMENT '活动开始',
    `activity_end_time` datetime DEFAULT NULL COMMENT '活动结束',
    `group_time_limit` int DEFAULT 24 COMMENT '拼团时效小时',
    `group_people_num` int DEFAULT 2 COMMENT '拼团人数',
    `total_buy_limit` int DEFAULT 1 COMMENT '总购买数量限制',
    `single_buy_limit` int DEFAULT 1 COMMENT '单次购买数量限制',
    `virtual_fill_num` int DEFAULT 0 COMMENT '虚拟补齐人数',
    `virtual_fill_rate` int DEFAULT 100 COMMENT '虚拟成团比例%',
    `delivery_mode` varchar(128) DEFAULT NULL COMMENT '配送方式',
    `regular_price` decimal(10,2) DEFAULT NULL COMMENT '日常售价展示',
    `group_price` decimal(10,2) DEFAULT NULL COMMENT '拼团价展示',
    `total_limit` int DEFAULT NULL COMMENT '限量',
    `remain_limit` int DEFAULT NULL COMMENT '限量剩余',
    `participant_count` int DEFAULT 0 COMMENT '参与人数',
    `success_group_count` int DEFAULT 0 COMMENT '成团数量',
    `listing_status` varchar(32) DEFAULT 'ON' COMMENT '上架状态 ON/OFF',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_group_activity_listing` (`listing_status`),
    KEY `idx_group_activity_shop` (`shop_product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动';

CREATE TABLE IF NOT EXISTS `marketing_group_sku` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '拼团活动ID',
    `shop_sku_id` varchar(20) DEFAULT NULL COMMENT '商城SKU ID',
    `spec_desc` varchar(255) DEFAULT NULL COMMENT '规格描述',
    `sku_image` varchar(500) DEFAULT NULL COMMENT '规格图片',
    `cost_price` decimal(10,2) DEFAULT NULL COMMENT '成本价',
    `regular_price` decimal(10,2) DEFAULT NULL COMMENT '日常售价',
    `group_price` decimal(10,2) DEFAULT NULL COMMENT '拼团价',
    `stock` int DEFAULT 0 COMMENT '库存',
    `limit_count` int DEFAULT NULL COMMENT '限量',
    `weight` decimal(10,2) DEFAULT NULL COMMENT '重量KG',
    `enabled` varchar(8) DEFAULT 'YES' COMMENT '是否参与 YES/NO',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_group_sku_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团规格';

CREATE TABLE IF NOT EXISTS `marketing_group_record` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '拼团活动ID',
    `leader_user_id` varchar(20) DEFAULT NULL COMMENT '团长用户ID',
    `leader_user_name` varchar(255) DEFAULT NULL COMMENT '团长昵称',
    `leader_user_avatar` varchar(500) DEFAULT NULL COMMENT '团长头像',
    `group_size` int DEFAULT 2 COMMENT '成团人数',
    `current_size` int DEFAULT 1 COMMENT '当前人数',
    `start_time` datetime DEFAULT NULL COMMENT '开团时间',
    `end_time` datetime DEFAULT NULL COMMENT '结束时间',
    `status` varchar(32) DEFAULT 'IN_PROGRESS' COMMENT 'IN_PROGRESS/SUCCESS/FAILED',
    `pay_amount` decimal(10,2) DEFAULT 0 COMMENT '支付金额',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_group_record_activity` (`activity_id`),
    KEY `idx_group_record_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团开团记录';

CREATE TABLE IF NOT EXISTS `marketing_group_participant` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '拼团活动ID',
    `record_id` varchar(20) DEFAULT NULL COMMENT '开团记录ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `user_name` varchar(255) DEFAULT NULL COMMENT '用户昵称',
    `user_phone` varchar(32) DEFAULT NULL COMMENT '手机号',
    `user_avatar` varchar(500) DEFAULT NULL COMMENT '头像',
    `order_id` varchar(20) DEFAULT NULL COMMENT '订单ID',
    `pay_amount` decimal(10,2) DEFAULT 0 COMMENT '支付金额',
    `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
    `is_leader` varchar(8) DEFAULT 'NO' COMMENT '是否团长 YES/NO',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_group_participant_activity` (`activity_id`),
    KEY `idx_group_participant_record` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团参与记录';

DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067070100000000141','2067070100000000142','2067070100000000143',
    '2067070100000000144','2067070100000000145','2067070100000000146'
);
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067070100000000232','2067070100000000233');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067070100000000132','2067070100000000133');

INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000141', '-1', '2067070100000000005', '新增', NULL, 'marketingGroupAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000142', '-1', '2067070100000000005', '编辑', NULL, 'marketingGroupEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000143', '-1', '2067070100000000005', '删除', NULL, 'marketingGroupDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000144', '-1', '2067070100000000005', '复制', NULL, 'marketingGroupCopy', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000145', '-1', '2067070100000000005', '统计', NULL, 'marketingGroupStatistics', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000146', '-1', '2067070100000000005', '改上架', NULL, 'marketingGroupChangeListing', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

INSERT INTO `SYS_RESOURCE` VALUES (
    '2067070100000000132', '-1', '0', '添加拼团商品', 'marketingGroupForm', 'MktGroupForm',
    'MENU', '2067070100000000001', 'MENU', '/marketing/group/form', 'marketing/group/form',
    'form-outlined', NULL, 'NO', 'YES', 'YES', 97, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL
);
INSERT INTO `SYS_RESOURCE` VALUES (
    '2067070100000000133', '-1', '0', '拼团统计', 'marketingGroupStatistics', 'MktGroupStat',
    'MENU', '2067070100000000001', 'MENU', '/marketing/group/statistics', 'marketing/group/statistics',
    'bar-chart-outlined', NULL, 'NO', 'YES', 'YES', 96, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL
);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000005","buttonInfo":["2067070100000000141","2067070100000000142","2067070100000000143","2067070100000000144","2067070100000000145","2067070100000000146"]}'
WHERE `ID` = '2067070100000000104';

INSERT INTO `SYS_RELATION` VALUES ('2067070100000000232', '-1', '1570687866138206208', '2067070100000000132', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067070100000000132","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067070100000000233', '-1', '1570687866138206208', '2067070100000000133', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067070100000000133","buttonInfo":[]}');

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067070300000000131' AND '2067070300000000140';
INSERT INTO `SYS_RELATION` VALUES
('2067070300000000131', '-1', '1570687866138206208', '/marketing/group/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000132', '-1', '1570687866138206208', '/marketing/group/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000133', '-1', '1570687866138206208', '/marketing/group/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000134', '-1', '1570687866138206208', '/marketing/group/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000135', '-1', '1570687866138206208', '/marketing/group/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000136', '-1', '1570687866138206208', '/marketing/group/copy', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/copy","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000137', '-1', '1570687866138206208', '/marketing/group/changeListingStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/changeListingStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000138', '-1', '1570687866138206208', '/marketing/group/statistics', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/statistics","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000139', '-1', '1570687866138206208', '/marketing/group/recordPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/recordPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000140', '-1', '1570687866138206208', '/marketing/group/participantPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/group/participantPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
