-- ============================================================
-- 内容模块：视频分类 + 视频 + 按钮权限 + API权限
-- ============================================================

CREATE TABLE IF NOT EXISTS `content_video_category` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `parent_id` varchar(20) DEFAULT '0' COMMENT '上级分类ID',
    `category_name` varchar(255) DEFAULT NULL COMMENT '分类名称',
    `category_intro` varchar(1000) DEFAULT NULL COMMENT '分类简介',
    `category_image` varchar(500) DEFAULT NULL COMMENT '分类图片',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(32) DEFAULT 'SHOW' COMMENT 'SHOW/HIDE',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频分类';

CREATE TABLE IF NOT EXISTS `content_video` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `category_id` varchar(20) DEFAULT NULL COMMENT '话题/分类ID',
    `title` varchar(500) DEFAULT NULL COMMENT '内容标题',
    `intro` varchar(2000) DEFAULT NULL COMMENT '内容简介',
    `content_type` varchar(32) DEFAULT 'IMAGE_TEXT' COMMENT 'IMAGE_TEXT/SHORT_VIDEO',
    `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图',
    `video_url` varchar(500) DEFAULT NULL COMMENT '视频地址',
    `content_images` varchar(2000) DEFAULT NULL COMMENT '图文图片',
    `content_source` varchar(255) DEFAULT NULL COMMENT '内容来源',
    `star_level` int DEFAULT 0 COMMENT '推荐星级0-5',
    `publish_status` varchar(32) DEFAULT 'PENDING' COMMENT 'PUBLISHED/PENDING/REJECTED/FORCED_OFF',
    `related_product_ids` varchar(2000) DEFAULT NULL COMMENT '关联商品ID',
    `view_count` int DEFAULT 0 COMMENT '浏览量',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_publish_status` (`publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频内容';

-- 按钮：视频分类 2067060100000000004
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067060400000000111','2067060400000000112','2067060400000000113','2067060400000000114');
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000111', '-1', '2067060100000000004', '新增', NULL, 'contentVideoCategoryAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000112', '-1', '2067060100000000004', '编辑', NULL, 'contentVideoCategoryEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000113', '-1', '2067060100000000004', '删除', NULL, 'contentVideoCategoryDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000114', '-1', '2067060100000000004', '改状态', NULL, 'contentVideoCategoryChangeStatus', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 按钮：视频列表 2067060100000000005
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067060400000000121','2067060400000000122','2067060400000000123');
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000121', '-1', '2067060100000000005', '新增', NULL, 'contentVideoAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000122', '-1', '2067060100000000005', '编辑', NULL, 'contentVideoEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000123', '-1', '2067060100000000005', '删除', NULL, 'contentVideoDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 隐藏菜单：添加/编辑视频
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067060400000000230';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067060400000000130';
INSERT INTO `SYS_RESOURCE` VALUES ('2067060400000000130', '-1', '0', '添加内容', 'contentVideoForm', 'CtVidForm01', 'MENU', '2067060100000000001', 'MENU', '/content/video/form', 'content/video/form', 'form-outlined', NULL, 'NO', 'YES', 'YES', 99, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067060100000000004","buttonInfo":["2067060400000000111","2067060400000000112","2067060400000000113","2067060400000000114"]}' WHERE `ID` = '2067060100000000103';
UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067060100000000005","buttonInfo":["2067060400000000121","2067060400000000122","2067060400000000123"]}' WHERE `ID` = '2067060100000000104';
INSERT INTO `SYS_RELATION` VALUES ('2067060400000000230', '-1', '1570687866138206208', '2067060400000000130', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067060400000000130","buttonInfo":[]}');

-- API权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067060500000000101' AND '2067060500000000116';
INSERT INTO `SYS_RELATION` VALUES
('2067060500000000101', '-1', '1570687866138206208', '/content/videocategory/treeList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/treeList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000102', '-1', '1570687866138206208', '/content/videocategory/treeSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/treeSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000103', '-1', '1570687866138206208', '/content/videocategory/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000104', '-1', '1570687866138206208', '/content/videocategory/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000105', '-1', '1570687866138206208', '/content/videocategory/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000106', '-1', '1570687866138206208', '/content/videocategory/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000107', '-1', '1570687866138206208', '/content/videocategory/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/videocategory/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000108', '-1', '1570687866138206208', '/content/video/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000109', '-1', '1570687866138206208', '/content/video/statusCount', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/statusCount","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000110', '-1', '1570687866138206208', '/content/video/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000111', '-1', '1570687866138206208', '/content/video/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000112', '-1', '1570687866138206208', '/content/video/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000113', '-1', '1570687866138206208', '/content/video/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000114', '-1', '1570687866138206208', '/content/video/editStar', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/editStar","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000115', '-1', '1570687866138206208', '/content/video/editRelated', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/editRelated","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060500000000116', '-1', '1570687866138206208', '/content/video/changePublishStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/video/changePublishStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
