-- ============================================================
-- 门户通知按用户阅读记录
-- 日期：2026-08-29
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260829_notification_read_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;
SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';

CREATE TABLE IF NOT EXISTS `role_portal_notification_read` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `notification_id` varchar(20) NOT NULL COMMENT '通知ID',
    `user_id` varchar(20) NOT NULL COMMENT '阅读用户ID',
    `read_time` datetime NOT NULL COMMENT '首次阅读时间',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rpnr_notify_user` (`notification_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色门户通知阅读记录';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2068292900000000343', '-1', '2067110300000000021', '阅读记录',
       'rolePortalNotificationReadPage', 'rolePortalNotificationReadPage', 'BUTTON',
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068292900000000343');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068292900000000224', '-1', @SUPER_ROLE, '/biz/rolePortalNotification/readPage',
       'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/biz/rolePortalNotification/readPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE
      AND `TARGET_ID` = '/biz/rolePortalNotification/readPage'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2067110300000000021","buttonInfo":["2068151500000000341","2068151500000000342","2068292900000000343"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067110300000000021';
