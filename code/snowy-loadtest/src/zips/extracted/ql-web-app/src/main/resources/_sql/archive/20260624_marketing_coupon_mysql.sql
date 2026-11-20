-- ============================================================
-- 营销模块：优惠券表 + 用户领取记录 + 按钮/API 权限
-- ============================================================

CREATE TABLE IF NOT EXISTS `marketing_coupon` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `coupon_name` varchar(255) DEFAULT NULL COMMENT '优惠券名称',
    `coupon_type` varchar(32) DEFAULT NULL COMMENT '类型：FULL_REDUCTION满减 DISCOUNT折扣',
    `coupon_category` varchar(32) DEFAULT 'NORMAL' COMMENT '种类：NORMAL普通 MEMBER会员',
    `receive_type` varchar(32) DEFAULT NULL COMMENT '领取方式：MANUAL手动 AUTO_NEW_USER新人自动 BACKEND_GIFT后台赠送 PAID_MEMBER付费会员',
    `apply_type` varchar(32) DEFAULT 'ALL' COMMENT '适用类型：ALL通用 CATEGORY品类 PRODUCT商品 BRAND品牌',
    `face_value` decimal(10,2) DEFAULT NULL COMMENT '面值：满减金额或折扣(8折存80)',
    `threshold_type` varchar(32) DEFAULT 'NONE' COMMENT '门槛：NONE无 AMOUNT满额',
    `min_amount` decimal(10,2) DEFAULT 0 COMMENT '最低消费金额',
    `valid_type` varchar(32) DEFAULT 'AFTER_RECEIVE' COMMENT '使用时间：AFTER_RECEIVE领取后 TIME_RANGE时间段',
    `valid_days` int DEFAULT NULL COMMENT '领取后有效天数',
    `valid_start_time` datetime DEFAULT NULL COMMENT '使用开始时间',
    `valid_end_time` datetime DEFAULT NULL COMMENT '使用结束时间',
    `receive_time_type` varchar(32) DEFAULT 'UNLIMITED' COMMENT '领取时间：UNLIMITED不限 LIMITED限时',
    `receive_start_time` datetime DEFAULT NULL COMMENT '领取开始时间',
    `receive_end_time` datetime DEFAULT NULL COMMENT '领取结束时间',
    `is_limited` varchar(32) DEFAULT 'NO' COMMENT '是否限量 YES/NO',
    `total_count` int DEFAULT NULL COMMENT '发放总量',
    `remain_count` int DEFAULT NULL COMMENT '剩余数量',
    `receive_count` int DEFAULT 0 COMMENT '已领取数量',
    `used_count` int DEFAULT 0 COMMENT '已使用数量',
    `limit_per_user` int DEFAULT 1 COMMENT '每人限领',
    `status` varchar(32) DEFAULT 'ENABLED' COMMENT '状态 ENABLED/DISABLED',
    `apply_scope_ids` varchar(4000) DEFAULT NULL COMMENT '适用范围ID，逗号分隔',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_coupon_status` (`status`),
    KEY `idx_coupon_receive_type` (`receive_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券';

CREATE TABLE IF NOT EXISTS `marketing_coupon_user` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `coupon_id` varchar(20) DEFAULT NULL COMMENT '优惠券ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT 'C端用户ID',
    `user_name` varchar(255) DEFAULT NULL COMMENT '用户名/昵称',
    `user_avatar` varchar(500) DEFAULT NULL COMMENT '用户头像',
    `receive_type` varchar(32) DEFAULT NULL COMMENT '领取方式',
    `receive_time` datetime DEFAULT NULL COMMENT '领取时间',
    `use_time` datetime DEFAULT NULL COMMENT '使用时间',
    `use_status` varchar(32) DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/EXPIRED',
    `order_id` varchar(20) DEFAULT NULL COMMENT '使用订单ID',
    `discount_amount` decimal(10,2) DEFAULT NULL COMMENT '抵扣金额',
    `valid_start_time` datetime DEFAULT NULL COMMENT '有效开始',
    `valid_end_time` datetime DEFAULT NULL COMMENT '有效结束',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_coupon_user_coupon` (`coupon_id`),
    KEY `idx_coupon_user_user` (`user_id`),
    KEY `idx_coupon_user_status` (`use_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券领取记录';

-- 按钮权限
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067070100000000111','2067070100000000112','2067070100000000113',
    '2067070100000000114','2067070100000000115','2067070100000000116','2067070100000000117'
);
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067070100000000230';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067070100000000130';

INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000111', '-1', '2067070100000000002', '新增', NULL, 'marketingCouponAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000112', '-1', '2067070100000000002', '编辑', NULL, 'marketingCouponEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000113', '-1', '2067070100000000002', '删除', NULL, 'marketingCouponDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000114', '-1', '2067070100000000002', '复制', NULL, 'marketingCouponCopy', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000115', '-1', '2067070100000000002', '领取记录', NULL, 'marketingCouponReceiveRecord', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000116', '-1', '2067070100000000002', '改状态', NULL, 'marketingCouponChangeStatus', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000117', '-1', '2067070100000000002', '后台赠送', NULL, 'marketingCouponGrant', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 7, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

INSERT INTO `SYS_RESOURCE` VALUES (
    '2067070100000000130', '-1', '0', '添加优惠券', 'marketingCouponForm', 'MktCpnForm',
    'MENU', '2067070100000000001', 'MENU', '/marketing/coupon/form', 'marketing/coupon/form',
    'form-outlined', NULL, 'NO', 'YES', 'YES', 99, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL
);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000002","buttonInfo":["2067070100000000111","2067070100000000112","2067070100000000113","2067070100000000114","2067070100000000115","2067070100000000116","2067070100000000117"]}'
WHERE `ID` = '2067070100000000101';

INSERT INTO `SYS_RELATION` VALUES ('2067070100000000230', '-1', '1570687866138206208', '2067070100000000130', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067070100000000130","buttonInfo":[]}');

-- API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067070300000000101' AND '2067070300000000120';
INSERT INTO `SYS_RELATION` VALUES
('2067070300000000101', '-1', '1570687866138206208', '/marketing/coupon/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000102', '-1', '1570687866138206208', '/marketing/coupon/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000103', '-1', '1570687866138206208', '/marketing/coupon/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000104', '-1', '1570687866138206208', '/marketing/coupon/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000105', '-1', '1570687866138206208', '/marketing/coupon/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000106', '-1', '1570687866138206208', '/marketing/coupon/copy', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/copy","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000107', '-1', '1570687866138206208', '/marketing/coupon/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000108', '-1', '1570687866138206208', '/marketing/coupon/receiveRecordPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/receiveRecordPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000109', '-1', '1570687866138206208', '/marketing/coupon/grant', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/grant","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000110', '-1', '1570687866138206208', '/marketing/coupon/calcOrderDiscount', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/calcOrderDiscount","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000111', '-1', '1570687866138206208', '/marketing/coupon/useCoupon', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/coupon/useCoupon","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
