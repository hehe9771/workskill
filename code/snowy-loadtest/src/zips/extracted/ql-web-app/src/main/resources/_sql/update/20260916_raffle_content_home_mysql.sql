-- 抽红包小程序首页配置 + 导航：表 + 菜单按钮 + API 权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';
SET @MALL_MODULE = '2063985852143710210';
SET @CONTENT_CATALOG = '2067210100000000006';

CREATE TABLE IF NOT EXISTS `raffle_content_home` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `logo_url` varchar(500) DEFAULT NULL COMMENT '顶栏Logo',
    `brand_name` varchar(64) DEFAULT NULL COMMENT '品牌名',
    `slogan` varchar(200) DEFAULT NULL COMMENT '口号',
    `search_placeholder` varchar(64) DEFAULT NULL COMMENT '搜索默认词',
    `notice_label` varchar(32) DEFAULT NULL COMMENT '公告标签',
    `notice_text` varchar(500) DEFAULT NULL COMMENT '公告文案',
    `company_title` varchar(100) DEFAULT NULL COMMENT '公司介绍标题',
    `company_cover_url` varchar(500) DEFAULT NULL COMMENT '公司介绍封面',
    `company_content` longtext COMMENT '公司介绍正文',
    `video_title` varchar(100) DEFAULT NULL COMMENT '视频卡片标题',
    `video_subtitle` varchar(300) DEFAULT NULL COMMENT '视频卡片副文案',
    `video_button_text` varchar(32) DEFAULT NULL COMMENT '视频按钮文字',
    `video_icon_url` varchar(500) DEFAULT NULL COMMENT '视频卡片图标',
    `video_link_type` varchar(32) DEFAULT NULL COMMENT 'PAGE/MINIPROGRAM/H5',
    `video_page_path` varchar(500) DEFAULT NULL COMMENT '本小程序路径',
    `video_mini_app_id` varchar(64) DEFAULT NULL COMMENT '其他小程序AppID',
    `video_mini_path` varchar(500) DEFAULT NULL COMMENT '其他小程序路径',
    `video_h5_url` varchar(1000) DEFAULT NULL COMMENT 'H5地址',
    `tab_json` text COMMENT '底部Tab JSON',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='抽红包首页配置';

CREATE TABLE IF NOT EXISTS `raffle_content_nav` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `group_name` varchar(64) DEFAULT NULL COMMENT '分组标题',
    `title` varchar(32) NOT NULL COMMENT '图标文字',
    `icon_url` varchar(500) NOT NULL COMMENT '图标URL',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(32) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `link_type` varchar(32) DEFAULT NULL COMMENT 'PAGE/MINIPROGRAM/H5',
    `page_path` varchar(500) DEFAULT NULL COMMENT '本小程序路径',
    `mini_app_id` varchar(64) DEFAULT NULL COMMENT '其他小程序AppID',
    `mini_path` varchar(500) DEFAULT NULL COMMENT '其他小程序路径',
    `h5_url` varchar(1000) DEFAULT NULL COMMENT 'H5地址',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_status_group_sort` (`status`, `group_name`, `sort_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='抽红包首页导航';

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000001', '-1', @CONTENT_CATALOG, '配置管理', 'contentRaffleHome', 'contentRaffleHomeMenu', 'MENU', @MALL_MODULE, 'MENU', '/content/raffle/home', 'content/raffle/home/index', 'setting-outlined', NULL, 'YES', 'YES', 'YES', 70, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000001');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000002', '-1', '2068091610000000001', '保存', NULL, 'contentRaffleHomeSave', 'BUTTON', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000002');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000011', '-1', @CONTENT_CATALOG, '导航配置', 'contentRaffleNav', 'contentRaffleNavMenu', 'MENU', @MALL_MODULE, 'MENU', '/content/raffle/nav', 'content/raffle/nav/index', 'appstore-outlined', NULL, 'YES', 'YES', 'YES', 71, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000011');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000012', '-1', '2068091610000000011', '新增', NULL, 'contentRaffleNavAdd', 'BUTTON', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000012');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000013', '-1', '2068091610000000011', '编辑', NULL, 'contentRaffleNavEdit', 'BUTTON', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000013');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000014', '-1', '2068091610000000011', '删除', NULL, 'contentRaffleNavDelete', 'BUTTON', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000014');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068091610000000015', '-1', '2068091610000000011', '改状态', NULL, 'contentRaffleNavChangeStatus', 'BUTTON', NULL, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068091610000000015');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068091610000000201', '-1', @SUPER_ROLE, '2068091610000000001', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068091610000000001","buttonInfo":["2068091610000000002"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2068091610000000201');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068091610000000202', '-1', @SUPER_ROLE, '2068091610000000011', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068091610000000011","buttonInfo":["2068091610000000012","2068091610000000013","2068091610000000014","2068091610000000015"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2068091610000000202');

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2068091610000000301' AND '2068091610000000308';
INSERT INTO `SYS_RELATION` VALUES
('2068091610000000301', '-1', @SUPER_ROLE, '/content/raffle/home/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/home/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000302', '-1', @SUPER_ROLE, '/content/raffle/home/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/home/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000303', '-1', @SUPER_ROLE, '/content/raffle/nav/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000304', '-1', @SUPER_ROLE, '/content/raffle/nav/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000305', '-1', @SUPER_ROLE, '/content/raffle/nav/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000306', '-1', @SUPER_ROLE, '/content/raffle/nav/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000307', '-1', @SUPER_ROLE, '/content/raffle/nav/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068091610000000308', '-1', @SUPER_ROLE, '/content/raffle/nav/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/raffle/nav/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
