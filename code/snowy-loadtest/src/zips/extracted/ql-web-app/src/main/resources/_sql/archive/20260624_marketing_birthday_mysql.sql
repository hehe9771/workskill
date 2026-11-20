-- ============================================================
-- 营销模块：生日有礼表 + 按钮/API 权限
-- ============================================================

CREATE TABLE IF NOT EXISTS `marketing_birthday_gift` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `task_name` varchar(30) DEFAULT NULL COMMENT '任务名称',
    `task_type` varchar(32) DEFAULT 'BIRTHDAY' COMMENT '任务类型',
    `validity_type` varchar(32) DEFAULT 'PERMANENT' COMMENT '有效期：PERMANENT永久 CUSTOM自定义',
    `valid_start_time` datetime DEFAULT NULL COMMENT '有效开始时间',
    `valid_end_time` datetime DEFAULT NULL COMMENT '有效结束时间',
    `birthday_range` varchar(32) DEFAULT 'ON_DAY' COMMENT '生日范围：ON_DAY当天 WEEK当周 MONTH当月',
    `push_time_type` varchar(32) DEFAULT 'ALL' COMMENT '推送时段：ALL全时段 SPECIFIED指定时段',
    `push_time_start` varchar(16) DEFAULT NULL COMMENT '推送开始时段 HH:mm',
    `push_time_end` varchar(16) DEFAULT NULL COMMENT '推送结束时段 HH:mm',
    `push_advance_days` int DEFAULT 0 COMMENT '提前推送天数，0为当天',
    `audience_type` varchar(32) DEFAULT 'ALL' COMMENT '推送人群：ALL全部 SPECIFIED指定',
    `audience_scope_ids` varchar(4000) DEFAULT NULL COMMENT '指定人群标识，逗号分隔',
    `gift_coupon_enabled` varchar(8) DEFAULT 'NO' COMMENT '是否赠优惠券 YES/NO',
    `coupon_ids` varchar(4000) DEFAULT NULL COMMENT '优惠券ID，逗号分隔',
    `gift_points_enabled` varchar(8) DEFAULT 'NO' COMMENT '是否赠送积分 YES/NO',
    `gift_points` int DEFAULT 0 COMMENT '赠送积分数',
    `multi_points_enabled` varchar(8) DEFAULT 'NO' COMMENT '是否多倍积分 YES/NO',
    `multi_points_rate` decimal(10,2) DEFAULT 1 COMMENT '多倍积分倍数',
    `gift_balance_enabled` varchar(8) DEFAULT 'NO' COMMENT '是否赠送余额 YES/NO',
    `gift_balance` decimal(10,2) DEFAULT 0 COMMENT '赠送余额',
    `free_shipping_enabled` varchar(8) DEFAULT 'NO' COMMENT '是否全场包邮 YES/NO',
    `push_channel_message` varchar(8) DEFAULT 'NO' COMMENT '消息提醒 YES/NO',
    `push_channel_popup` varchar(8) DEFAULT 'NO' COMMENT '弹框广告 YES/NO',
    `status` varchar(32) DEFAULT 'ENABLED' COMMENT '状态 ENABLED/DISABLED',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_birthday_gift_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生日有礼任务';

-- 按钮权限（挂载生日有礼菜单 2067070100000000003）
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067070100000000121','2067070100000000122','2067070100000000123','2067070100000000124'
);
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067070100000000231';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067070100000000131';

INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000121', '-1', '2067070100000000003', '新增', NULL, 'marketingBirthdayAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000122', '-1', '2067070100000000003', '编辑', NULL, 'marketingBirthdayEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000123', '-1', '2067070100000000003', '删除', NULL, 'marketingBirthdayDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070100000000124', '-1', '2067070100000000003', '改状态', NULL, 'marketingBirthdayChangeStatus', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

INSERT INTO `SYS_RESOURCE` VALUES (
    '2067070100000000131', '-1', '0', '创建生日有礼', 'marketingBirthdayForm', 'MktBirthForm',
    'MENU', '2067070100000000001', 'MENU', '/marketing/birthday/form', 'marketing/birthday/form',
    'form-outlined', NULL, 'NO', 'YES', 'YES', 98, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL
);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000003","buttonInfo":["2067070100000000121","2067070100000000122","2067070100000000123","2067070100000000124"]}'
WHERE `ID` = '2067070100000000102';

INSERT INTO `SYS_RELATION` VALUES ('2067070100000000231', '-1', '1570687866138206208', '2067070100000000131', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067070100000000131","buttonInfo":[]}');

-- API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067070300000000121' AND '2067070300000000126';
INSERT INTO `SYS_RELATION` VALUES
('2067070300000000121', '-1', '1570687866138206208', '/marketing/birthday/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000122', '-1', '1570687866138206208', '/marketing/birthday/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000123', '-1', '1570687866138206208', '/marketing/birthday/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000124', '-1', '1570687866138206208', '/marketing/birthday/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000125', '-1', '1570687866138206208', '/marketing/birthday/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070300000000126', '-1', '1570687866138206208', '/marketing/birthday/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/birthday/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
