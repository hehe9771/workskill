-- 会员推荐人变更审核：无推荐人可直接绑定，已有推荐人提交审核后改绑。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `member_referrer_change` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '申请人用户ID',
  `old_parent_user_id` bigint DEFAULT NULL COMMENT '原推荐人用户ID',
  `new_parent_user_id` bigint NOT NULL COMMENT '更改后推荐人用户ID',
  `status` varchar(16) NOT NULL COMMENT 'PENDING/PASS/REJECT',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '驳回原因',
  `audit_user` varchar(64) DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_member_referrer_change_user` (`user_id`, `status`),
  KEY `idx_member_referrer_change_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员推荐人变更审核';

SET @CU = '1543837863788879871';
SET @MEMBER_CATALOG = '2067210100000000002';
SET @MEMBER_MODULE = '2063985852143710210';
SET @SUPER_ROLE = '1570687866138206208';
SET @MENU_ID = '2068101201000000001';
SET @PASS_ID = '2068101201000000002';
SET @REJECT_ID = '2068101201000000003';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @MENU_ID, '-1', @MEMBER_CATALOG, '推荐人审核', 'memberReferrerChange', 'memberReferrerChange', 'MENU',
       @MEMBER_MODULE, 'MENU', '/member/referrerChange', 'member/referrerChange/index', 'audit-outlined', NULL,
       'YES', 'YES', 'YES', 48, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @PASS_ID, '-1', @MENU_ID, '通过', 'memberReferrerChangePass', 'memberReferrerChangePass', 'BUTTON',
       NULL, NULL, NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 1, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @PASS_ID);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @REJECT_ID, '-1', @MENU_ID, '驳回', 'memberReferrerChangeReject', 'memberReferrerChangeReject', 'BUTTON',
       NULL, NULL, NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 2, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @REJECT_ID);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068101201000000011', '-1', @SUPER_ROLE, @MENU_ID, 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068101201000000001","buttonInfo":["2068101201000000002","2068101201000000003"]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @MENU_ID AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068101200000000021', '-1', @SUPER_ROLE, '/member/referrerChange/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/referrerChange/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/referrerChange/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068101200000000022', '-1', @SUPER_ROLE, '/member/referrerChange/pass', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/referrerChange/pass","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/referrerChange/pass' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068101200000000023', '-1', @SUPER_ROLE, '/member/referrerChange/reject', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/member/referrerChange/reject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/member/referrerChange/reject' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
