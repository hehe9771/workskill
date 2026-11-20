-- F3: member grade + balance/points log + menus
-- 20260625: Added missing columns to member_user_ext (merge_user_id, remark, special_identity, identity_tag)
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

CREATE TABLE IF NOT EXISTS `member_grade` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `grade_name` varchar(64) NOT NULL,
    `weight` int DEFAULT 0,
    `discount_rate` int DEFAULT 100,
    `is_default` varchar(8) NOT NULL,
    `sort_code` int DEFAULT 0,
    `status` varchar(16) DEFAULT 'ENABLE',
    `remark` varchar(512) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `member_balance_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `scene` varchar(32) NOT NULL,
    `amount` decimal(12,2) NOT NULL,
    `after_balance` decimal(12,2) NOT NULL,
    `description` varchar(256) DEFAULT NULL,
    `remark` varchar(512) DEFAULT NULL,
    `order_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_member_balance_log_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `member_points_log` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` varchar(20) NOT NULL,
    `scene` varchar(32) NOT NULL,
    `points_change` int NOT NULL,
    `after_points` int NOT NULL,
    `description` varchar(256) DEFAULT NULL,
    `remark` varchar(512) DEFAULT NULL,
    `order_id` varchar(20) DEFAULT NULL,
    `order_no` varchar(64) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_member_points_log_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `member_grade` (`id`, `tenant_id`, `grade_name`, `weight`, `discount_rate`, `is_default`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067090200000000001', '-1', '普通会员', 10, 100, 'YES', 1, 'ENABLE', '默认等级', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_grade` WHERE `id` = '2067090200000000001');

INSERT INTO `member_grade` (`id`, `tenant_id`, `grade_name`, `weight`, `discount_rate`, `is_default`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067090200000000002', '-1', '银卡会员', 20, 95, 'NO', 2, 'ENABLE', '银卡等级', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_grade` WHERE `id` = '2067090200000000002');

INSERT INTO `member_user_ext` (`id`, `tenant_id`, `balance`, `points`, `grade_id`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT cu.`ID`, cu.`TENANT_ID`, 0.00, 0, '2067090200000000001', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM `CLIENT_USER` cu
WHERE NOT EXISTS (SELECT 1 FROM `member_user_ext` me WHERE me.`id` COLLATE utf8mb4_general_ci = cu.`ID` COLLATE utf8mb4_general_ci);

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067090100000000104', '2067090100000000105', '2067090100000000106');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067090100000000004', '2067090100000000005', '2067090100000000006');

INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000004', '-1', '0', '会员等级', 'memberGrade', 'MemGrade001', 'MENU', '2067090100000000001', 'MENU', '/member/grade', 'member/grade/index', 'crown-outlined', NULL, 'YES', 'YES', 'YES', 30, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000005', '-1', '0', '余额流水', 'memberBalanceLog', 'MemBalLog001', 'MENU', '2067090100000000001', 'MENU', '/member/balanceLog', 'member/balanceLog/index', 'wallet-outlined', NULL, 'YES', 'YES', 'YES', 40, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067090100000000006', '-1', '0', '积分流水', 'memberPointsLog', 'MemPtsLog001', 'MENU', '2067090100000000001', 'MENU', '/member/pointsLog', 'member/pointsLog/index', 'gift-outlined', NULL, 'YES', 'YES', 'YES', 50, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067090100000000104', '-1', '1570687866138206208', '2067090100000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000004","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067090100000000105', '-1', '1570687866138206208', '2067090100000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000005","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067090100000000106', '-1', '1570687866138206208', '2067090100000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067090100000000006","buttonInfo":[]}');
