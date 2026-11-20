-- 商城消息：主表、投放对象、已读，以及通知管理菜单改指向
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';

CREATE TABLE IF NOT EXISTS `biz_mall_message` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `title` varchar(180) DEFAULT NULL COMMENT '标题',
  `summary` varchar(255) DEFAULT NULL COMMENT '摘要',
  `content` longtext COMMENT '正文',
  `message_type` varchar(32) DEFAULT NULL COMMENT '消息类型',
  `priority` int DEFAULT NULL COMMENT '优先级',
  `jump_type` varchar(32) DEFAULT NULL COMMENT '跳转类型',
  `jump_url` varchar(500) DEFAULT NULL COMMENT '跳转地址',
  `send_mode` varchar(32) DEFAULT NULL COMMENT '发送方式',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `expire_time` datetime DEFAULT NULL COMMENT '失效时间',
  `status` int DEFAULT NULL COMMENT '10草稿 30已发布 50已撤回 60已过期',
  `target_type` int DEFAULT NULL COMMENT '投放对象',
  `doc_param` varchar(255) DEFAULT NULL COMMENT '首页推送参数',
  `receiver_count` int DEFAULT NULL COMMENT '接收人数',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bmm_status` (`status`),
  KEY `idx_bmm_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商城消息';

CREATE TABLE IF NOT EXISTS `biz_mall_message_target` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `message_id` bigint NOT NULL COMMENT '消息ID',
  `target_value` varchar(64) NOT NULL COMMENT '等级编码或用户ID',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bmmt_message_value` (`message_id`, `target_value`),
  KEY `idx_bmmt_message` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商城消息投放对象';

CREATE TABLE IF NOT EXISTS `biz_mall_message_read` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `message_id` bigint NOT NULL COMMENT '消息ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bmmr_message_user` (`message_id`, `user_id`),
  KEY `idx_bmmr_message` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商城消息已读';

UPDATE `SYS_RESOURCE`
SET `COMPONENT` = 'biz/mallMessage/index', `TITLE` = '消息通知', `PATH` = '/biz/mallMessage', `UPDATE_TIME` = NOW()
WHERE `CODE` = 'RolePortalNotify';

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000101', '-1', p.`ID`, '新增', 'bizMallMessageAdd', 'bizMallMessageAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM `SYS_RESOURCE` p
WHERE p.`CODE` = 'RolePortalNotify'
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` b WHERE b.`CODE` = 'bizMallMessageAdd')
LIMIT 1;
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000102', '-1', p.`ID`, '保存草稿', 'bizMallMessageDraft', 'bizMallMessageDraft', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM `SYS_RESOURCE` p
WHERE p.`CODE` = 'RolePortalNotify'
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` b WHERE b.`CODE` = 'bizMallMessageDraft')
LIMIT 1;
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000103', '-1', p.`ID`, '发布', 'bizMallMessagePublish', 'bizMallMessagePublish', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM `SYS_RESOURCE` p
WHERE p.`CODE` = 'RolePortalNotify'
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` b WHERE b.`CODE` = 'bizMallMessagePublish')
LIMIT 1;
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000104', '-1', p.`ID`, '撤回', 'bizMallMessageWithdraw', 'bizMallMessageWithdraw', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM `SYS_RESOURCE` p
WHERE p.`CODE` = 'RolePortalNotify'
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` b WHERE b.`CODE` = 'bizMallMessageWithdraw')
LIMIT 1;
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000105', '-1', p.`ID`, '详情', 'bizMallMessageDetail', 'bizMallMessageDetail', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM `SYS_RESOURCE` p
WHERE p.`CODE` = 'RolePortalNotify'
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` b WHERE b.`CODE` = 'bizMallMessageDetail')
LIMIT 1;

USE `mysql`;
SET @MALL_MSG_MENU = (SELECT `ID` FROM `ql-cloud-ent`.`SYS_RESOURCE` WHERE `CODE` = 'RolePortalNotify' LIMIT 1);

INSERT INTO `ql-cloud-ent`.`SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT LEFT(MD5(CONCAT(roles.role_id, apis.api)), 20), '-1', roles.role_id, apis.api, 'SYS_ROLE_HAS_PERMISSION', apis.ext
FROM (
    SELECT DISTINCT r.`OBJECT_ID` AS role_id
    FROM `ql-cloud-ent`.`SYS_RELATION` r
    WHERE r.`CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
      AND r.`TARGET_ID` = @MALL_MSG_MENU
) roles
CROSS JOIN (
    SELECT '/biz/mallMessage/page' AS api, '{"apiUrl":"/biz/mallMessage/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '/biz/mallMessage/stats', '{"apiUrl":"/biz/mallMessage/stats","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '/biz/mallMessage/detail', '{"apiUrl":"/biz/mallMessage/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '/biz/mallMessage/draft', '{"apiUrl":"/biz/mallMessage/draft","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '/biz/mallMessage/publish', '{"apiUrl":"/biz/mallMessage/publish","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '/biz/mallMessage/withdraw', '{"apiUrl":"/biz/mallMessage/withdraw","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) apis
WHERE NOT EXISTS (
    SELECT 1 FROM `ql-cloud-ent`.`SYS_RELATION` existing
    WHERE existing.`OBJECT_ID` = roles.role_id
      AND existing.`TARGET_ID` = apis.api
      AND existing.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_OBJECT(
    'menuId', @MALL_MSG_MENU,
    'buttonInfo', JSON_ARRAY('2069242400000000101', '2069242400000000102', '2069242400000000103', '2069242400000000104', '2069242400000000105')
)
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NULL;

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_SET(CAST(`EXT_JSON` AS JSON), '$.buttonInfo', JSON_ARRAY_APPEND(COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()), '$', '2069242400000000101'))
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NOT NULL
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2069242400000000101"', '$.buttonInfo'), 0) = 0;

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_SET(CAST(`EXT_JSON` AS JSON), '$.buttonInfo', JSON_ARRAY_APPEND(COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()), '$', '2069242400000000102'))
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NOT NULL
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2069242400000000102"', '$.buttonInfo'), 0) = 0;

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_SET(CAST(`EXT_JSON` AS JSON), '$.buttonInfo', JSON_ARRAY_APPEND(COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()), '$', '2069242400000000103'))
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NOT NULL
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2069242400000000103"', '$.buttonInfo'), 0) = 0;

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_SET(CAST(`EXT_JSON` AS JSON), '$.buttonInfo', JSON_ARRAY_APPEND(COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()), '$', '2069242400000000104'))
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NOT NULL
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2069242400000000104"', '$.buttonInfo'), 0) = 0;

UPDATE `ql-cloud-ent`.`SYS_RELATION`
SET `EXT_JSON` = JSON_SET(CAST(`EXT_JSON` AS JSON), '$.buttonInfo', JSON_ARRAY_APPEND(COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()), '$', '2069242400000000105'))
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = @MALL_MSG_MENU
  AND `EXT_JSON` IS NOT NULL
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2069242400000000105"', '$.buttonInfo'), 0) = 0;
