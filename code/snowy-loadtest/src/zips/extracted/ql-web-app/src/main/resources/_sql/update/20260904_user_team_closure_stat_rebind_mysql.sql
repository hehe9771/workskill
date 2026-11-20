USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 若环境尚未执行 bigint 主键迁移，请先完成后再执行本脚本（尤其 agent_user.user_id / root_user_id 类型对齐）
-- agent_user 增补（已存在列则跳过：按环境手工核对）
ALTER TABLE `agent_user`
  ADD COLUMN `root_user_id` bigint DEFAULT NULL COMMENT '网体根用户ID' AFTER `parent_user_id`,
  ADD COLUMN `depth` int NOT NULL DEFAULT 0 COMMENT '相对root深度' AFTER `root_user_id`,
  ADD COLUMN `relation_version` bigint NOT NULL DEFAULT 0 COMMENT '改绑版本' AFTER `depth`,
  ADD COLUMN `closure_status` varchar(16) NOT NULL DEFAULT 'READY' COMMENT 'READY/REBUILDING' AFTER `relation_version`,
  ADD KEY `idx_agent_user_root` (`root_user_id`);

-- 回填：无上级则 root=自己；有上级暂置 root=自己，由后续回填 Job 纠正亦可先沿 parent 批处理
UPDATE `agent_user` SET `root_user_id` = `user_id`, `depth` = 0
WHERE `root_user_id` IS NULL;

ALTER TABLE `agent_user` MODIFY COLUMN `root_user_id` bigint NOT NULL COMMENT '网体根用户ID';

CREATE TABLE IF NOT EXISTS `user_team_stat` (
  `user_id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `direct_count` int NOT NULL DEFAULT 0,
  `team_count` int NOT NULL DEFAULT 0 COMMENT '伞下人数不含自己',
  `team_amount` decimal(18,2) NOT NULL DEFAULT 0.00,
  `stat_version` bigint NOT NULL DEFAULT 0,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户团队统计';

CREATE TABLE IF NOT EXISTS `user_team_closure` (
  `ancestor_id` bigint NOT NULL,
  `descendant_id` bigint NOT NULL,
  `depth` int NOT NULL COMMENT '1直推 >1间推 无自反',
  `tenant_id` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`ancestor_id`, `descendant_id`),
  KEY `idx_utc_anc_depth` (`ancestor_id`, `depth`, `descendant_id`),
  KEY `idx_utc_desc` (`descendant_id`, `ancestor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户团队闭包';
-- v1 先不分表分区；数据量上来后再 PARTITION BY KEY(ancestor_id)

CREATE TABLE IF NOT EXISTS `user_team_rebind_task` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `old_parent_user_id` bigint DEFAULT NULL,
  `new_parent_user_id` bigint DEFAULT NULL,
  `target_version` bigint NOT NULL,
  `status` varchar(16) NOT NULL,
  `subtree_count_snap` int NOT NULL DEFAULT 0,
  `subtree_amount_snap` decimal(18,2) NOT NULL DEFAULT 0.00,
  `cursor_descendant_id` bigint NOT NULL DEFAULT 0,
  `stat_applied` tinyint NOT NULL DEFAULT 0 COMMENT '祖先人数/业绩增量是否已应用',
  `batch_size` int NOT NULL DEFAULT 1000,
  `retry_count` int NOT NULL DEFAULT 0,
  `max_retry` int NOT NULL DEFAULT 5,
  `error_msg` varchar(512) DEFAULT NULL,
  `locked_by` varchar(64) DEFAULT NULL,
  `locked_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `finish_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_utrt_user_ver` (`user_id`, `target_version`),
  KEY `idx_utrt_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐人改绑重建任务';

-- 会员详情团队统计 / 伞下成员按钮权限（超管）
SET @CU = '1543837863788879871' COLLATE utf8mb4_0900_ai_ci;
SET @SUPER_ROLE = '1570687866138206208' COLLATE utf8mb4_0900_ai_ci;
SET @MEMBER_MODULE = '2067090100000000001' COLLATE utf8mb4_0900_ai_ci;
SET @TEAM_STAT_BUTTON = '2069040400000000201' COLLATE utf8mb4_0900_ai_ci;
SET @TEAM_MEMBERS_BUTTON = '2069040400000000202' COLLATE utf8mb4_0900_ai_ci;
SET @TEAM_STAT_REL = '2069040400000000203' COLLATE utf8mb4_0900_ai_ci;
SET @TEAM_MEMBERS_REL = '2069040400000000204' COLLATE utf8mb4_0900_ai_ci;
SET @MEMBER_USER_MENU = (
    SELECT `ID` FROM `sys_resource`
    WHERE `PATH` = '/member/user' AND `CATEGORY` = 'MENU' AND `DELETE_FLAG` = 'NOT_DELETE'
    ORDER BY `ID` LIMIT 1
);
SET @MEMBER_USER_PARENT = IFNULL(@MEMBER_USER_MENU, @MEMBER_MODULE);

INSERT INTO `sys_resource` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @TEAM_STAT_BUTTON, '-1', @MEMBER_USER_PARENT, '团队统计', 'memberUserTeamStat', '/member/user/team/stat',
       'BUTTON', @MEMBER_MODULE, NULL, '/member/user/team/stat', NULL, NULL, NULL, 'YES', 'YES', 'YES',
       41, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_resource` WHERE `ID` = @TEAM_STAT_BUTTON
);

INSERT INTO `sys_resource` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @TEAM_MEMBERS_BUTTON, '-1', @MEMBER_USER_PARENT, '伞下成员', 'memberUserTeamMembers', '/member/user/team/members',
       'BUTTON', @MEMBER_MODULE, NULL, '/member/user/team/members', NULL, NULL, NULL, 'YES', 'YES', 'YES',
       42, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_resource` WHERE `ID` = @TEAM_MEMBERS_BUTTON
);

INSERT INTO `sys_relation` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT @TEAM_STAT_REL, '-1', @SUPER_ROLE, '/member/user/team/stat', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/user/team/stat","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_relation`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/user/team/stat'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `sys_relation` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT @TEAM_MEMBERS_REL, '-1', @SUPER_ROLE, '/member/user/team/members', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/user/team/members","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_relation`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/user/team/members'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
