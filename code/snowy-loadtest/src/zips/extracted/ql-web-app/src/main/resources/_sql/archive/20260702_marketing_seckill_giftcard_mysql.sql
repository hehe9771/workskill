-- ============================================================
-- 营销模块：秒杀 + 礼品卡（Phase 1 MVP）
-- 日期：2026-07-02
-- ============================================================

-- ---------- 秒杀 ----------

CREATE TABLE IF NOT EXISTS `marketing_seckill_time_slot` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `slot_name` varchar(64) DEFAULT NULL COMMENT '场次名称',
    `slot_image` varchar(500) DEFAULT NULL COMMENT '展示图',
    `slot_desc` varchar(255) DEFAULT NULL COMMENT '描述',
    `start_time` varchar(8) DEFAULT NULL COMMENT '开始时间 HH:mm:ss',
    `end_time` varchar(8) DEFAULT NULL COMMENT '结束时间 HH:mm:ss',
    `status` varchar(16) DEFAULT 'ENABLED' COMMENT 'ENABLED/DISABLED',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_seckill_slot_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀时间段';

CREATE TABLE IF NOT EXISTS `marketing_seckill_activity` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `activity_name` varchar(128) DEFAULT NULL COMMENT '活动名称',
    `activity_image` varchar(500) DEFAULT NULL COMMENT '氛围图',
    `activity_start_date` date DEFAULT NULL COMMENT '活动开始日期',
    `activity_end_date` date DEFAULT NULL COMMENT '活动结束日期',
    `daily_start_time` varchar(8) DEFAULT NULL COMMENT '每日开始 HH:mm:ss',
    `daily_end_time` varchar(8) DEFAULT NULL COMMENT '每日结束 HH:mm:ss',
    `time_slot_ids` varchar(2000) DEFAULT NULL COMMENT '关联时段ID逗号分隔',
    `daily_buy_limit` int DEFAULT 0 COMMENT '每人每日限购0不限',
    `total_buy_limit` int DEFAULT 0 COMMENT '活动总限购0不限',
    `listing_status` varchar(16) DEFAULT 'ON' COMMENT 'ON/OFF',
    `is_recommend` varchar(8) DEFAULT 'NO' COMMENT 'YES/NO',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_seckill_activity_listing` (`listing_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动';

-- ---------- 礼品卡 ----------

CREATE TABLE IF NOT EXISTS `marketing_giftcard_batch` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `batch_name` varchar(64) DEFAULT NULL COMMENT '卡次名称',
    `card_prefix` varchar(32) DEFAULT '' COMMENT '卡号前缀',
    `card_suffix` varchar(32) DEFAULT '' COMMENT '卡号后缀',
    `total_count` int DEFAULT 0 COMMENT '总量',
    `used_count` int DEFAULT 0 COMMENT '已用',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品卡卡次';

CREATE TABLE IF NOT EXISTS `marketing_giftcard` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `giftcard_name` varchar(64) DEFAULT NULL COMMENT '礼品卡名称',
    `giftcard_type` varchar(16) DEFAULT 'EXCHANGE' COMMENT 'BALANCE/EXCHANGE',
    `batch_id` varchar(20) DEFAULT NULL COMMENT '关联卡次',
    `total_count` int DEFAULT 0 COMMENT '发行总量',
    `used_count` int DEFAULT 0 COMMENT '已兑换',
    `cover_image` varchar(500) DEFAULT NULL COMMENT '封面',
    `instructions` text COMMENT '使用须知',
    `valid_type` varchar(16) DEFAULT 'PERMANENT' COMMENT 'PERMANENT/TIME_RANGE',
    `valid_start_time` datetime DEFAULT NULL COMMENT '有效开始',
    `valid_end_time` datetime DEFAULT NULL COMMENT '有效结束',
    `balance_amount` decimal(10,2) DEFAULT 0.00 COMMENT '储值金额',
    `exchange_mode` varchar(16) DEFAULT 'FIXED_BUNDLE' COMMENT 'FIXED_BUNDLE/PICK_N',
    `pick_count` int DEFAULT 0 COMMENT '任选件数',
    `status` varchar(16) DEFAULT 'ENABLED' COMMENT 'ENABLED/DISABLED',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_giftcard_batch` (`batch_id`),
    KEY `idx_giftcard_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品卡';

CREATE TABLE IF NOT EXISTS `marketing_giftcard_code` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `batch_id` varchar(20) DEFAULT NULL COMMENT '卡次ID',
    `giftcard_id` varchar(20) DEFAULT NULL COMMENT '礼品卡ID',
    `card_number` varchar(64) DEFAULT NULL COMMENT '卡号',
    `card_password` varchar(128) DEFAULT NULL COMMENT '卡密',
    `card_type` varchar(16) DEFAULT NULL COMMENT 'BALANCE/EXCHANGE',
    `user_id` varchar(20) DEFAULT NULL COMMENT '兑换用户',
    `code_status` varchar(16) DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/ALLOCATED/EXPIRED',
    `active_time` datetime DEFAULT NULL COMMENT '激活时间',
    `expire_time` datetime DEFAULT NULL COMMENT '到期时间',
    `remark` varchar(255) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_giftcard_card_number` (`card_number`),
    KEY `idx_giftcard_code_batch` (`batch_id`),
    KEY `idx_giftcard_code_giftcard` (`giftcard_id`),
    KEY `idx_giftcard_code_status` (`code_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品卡卡密';

-- ---------- 秒杀按钮权限 ----------

DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067070500000000111','2067070500000000112','2067070500000000113',
    '2067070500000000114','2067070500000000115','2067070500000000116'
);
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067070500000000134';

INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000111', '-1', '2067070100000000006', '新增', NULL, 'marketingSeckillAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000112', '-1', '2067070100000000006', '编辑', NULL, 'marketingSeckillEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000113', '-1', '2067070100000000006', '删除', NULL, 'marketingSeckillDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000114', '-1', '2067070100000000006', '改上架', NULL, 'marketingSeckillChangeListing', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000115', '-1', '2067070100000000006', '时段管理', NULL, 'marketingSeckillTimeSlot', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000116', '-1', '2067070100000000006', '时段编辑', NULL, 'marketingSeckillTimeSlotEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000006","buttonInfo":["2067070500000000111","2067070500000000112","2067070500000000113","2067070500000000114","2067070500000000115","2067070500000000116"]}'
WHERE `OBJECT_ID` = '2067070100000000006' AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE';

-- ---------- 礼品卡按钮权限 ----------

DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067070500000000121','2067070500000000122','2067070500000000123',
    '2067070500000000124','2067070500000000125','2067070500000000126'
);

INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000121', '-1', '2067070100000000007', '新增', NULL, 'marketingGiftcardAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000122', '-1', '2067070100000000007', '编辑', NULL, 'marketingGiftcardEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000123', '-1', '2067070100000000007', '删除', NULL, 'marketingGiftcardDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000124', '-1', '2067070100000000007', '改状态', NULL, 'marketingGiftcardChangeStatus', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000125', '-1', '2067070100000000007', '卡次管理', NULL, 'marketingGiftcardBatch', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067070500000000126', '-1', '2067070100000000007', '卡密管理', NULL, 'marketingGiftcardCode', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067070100000000007","buttonInfo":["2067070500000000121","2067070500000000122","2067070500000000123","2067070500000000124","2067070500000000125","2067070500000000126"]}'
WHERE `OBJECT_ID` = '2067070100000000007' AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE';

-- ---------- API 权限 ----------

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067070500000000201' AND '2067070500000000230';

INSERT INTO `SYS_RELATION` VALUES
('2067070500000000201', '-1', '1570687866138206208', '/marketing/seckill/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000202', '-1', '1570687866138206208', '/marketing/seckill/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000203', '-1', '1570687866138206208', '/marketing/seckill/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000204', '-1', '1570687866138206208', '/marketing/seckill/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000205', '-1', '1570687866138206208', '/marketing/seckill/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000206', '-1', '1570687866138206208', '/marketing/seckill/changeListingStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/changeListingStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000207', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000208', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000209', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000210', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000211', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000211d', '-1', '1570687866138206208', '/marketing/seckill/timeSlot/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/timeSlot/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000211e', '-1', '1570687866138206208', '/marketing/giftcard/batch/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000212', '-1', '1570687866138206208', '/marketing/giftcard/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000213', '-1', '1570687866138206208', '/marketing/giftcard/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000214', '-1', '1570687866138206208', '/marketing/giftcard/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000215', '-1', '1570687866138206208', '/marketing/giftcard/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000216', '-1', '1570687866138206208', '/marketing/giftcard/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000217', '-1', '1570687866138206208', '/marketing/giftcard/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000218', '-1', '1570687866138206208', '/marketing/giftcard/batch/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000219', '-1', '1570687866138206208', '/marketing/giftcard/batch/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000220', '-1', '1570687866138206208', '/marketing/giftcard/batch/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000221', '-1', '1570687866138206208', '/marketing/giftcard/batch/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000222', '-1', '1570687866138206208', '/marketing/giftcard/batch/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/batch/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000223', '-1', '1570687866138206208', '/marketing/giftcard/code/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/code/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000224', '-1', '1570687866138206208', '/marketing/giftcard/code/generate', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/code/generate","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070500000000225', '-1', '1570687866138206208', '/marketing/giftcard/code/remark', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/code/remark","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
