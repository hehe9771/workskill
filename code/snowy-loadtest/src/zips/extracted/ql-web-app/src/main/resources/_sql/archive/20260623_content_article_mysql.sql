-- ============================================================
-- 内容模块：文章分类 + 文章表 + 按钮权限
-- ============================================================

CREATE TABLE IF NOT EXISTS `content_article_category` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `parent_id` varchar(20) DEFAULT '0' COMMENT '上级分类ID，0为顶级',
    `category_name` varchar(255) DEFAULT NULL COMMENT '分类名称',
    `category_intro` varchar(1000) DEFAULT NULL COMMENT '分类简介',
    `category_image` varchar(500) DEFAULT NULL COMMENT '分类图片',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(32) DEFAULT 'SHOW' COMMENT '状态：SHOW显示 HIDE隐藏',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类';

CREATE TABLE IF NOT EXISTS `content_article` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `category_id` varchar(20) DEFAULT NULL COMMENT '文章分类ID',
    `title` varchar(500) DEFAULT NULL COMMENT '标题',
    `author` varchar(100) DEFAULT NULL COMMENT '作者',
    `video_url` varchar(500) DEFAULT NULL COMMENT '视频地址',
    `intro` varchar(2000) DEFAULT NULL COMMENT '文章简介',
    `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图',
    `material_image` varchar(500) DEFAULT NULL COMMENT '素材图',
    `content` longtext COMMENT '文章内容',
    `related_product_ids` varchar(2000) DEFAULT NULL COMMENT '关联商品ID，逗号分隔',
    `view_count` int DEFAULT 0 COMMENT '浏览量',
    `banner_show` varchar(32) DEFAULT 'NO' COMMENT 'Banner显示 YES/NO',
    `hot_show` varchar(32) DEFAULT 'NO' COMMENT '热门文章 YES/NO',
    `publish_status` varchar(32) DEFAULT 'PENDING' COMMENT 'PUBLISHED/PENDING/REJECTED/FORCED_OFF',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_publish_status` (`publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章';

-- 示例分类
INSERT INTO `content_article_category` (`id`, `tenant_id`, `parent_id`, `category_name`, `category_intro`, `category_image`, `sort_code`, `status`, `delete_flag`, `create_time`)
SELECT '2067060200000000001', '-1', '0', '内容管理', '内容管理分类', NULL, 1, 'SHOW', 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `content_article_category` WHERE `id` = '2067060200000000001');

INSERT INTO `content_article_category` (`id`, `tenant_id`, `parent_id`, `category_name`, `category_intro`, `category_image`, `sort_code`, `status`, `delete_flag`, `create_time`)
SELECT '2067060200000000002', '-1', '2067060200000000001', '官方动态', '官方动态分类', NULL, 1, 'SHOW', 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `content_article_category` WHERE `id` = '2067060200000000002');

-- 按钮权限：文章分类 2067060100000000002
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067060100000000211','2067060100000000212','2067060100000000213','2067060100000000214','2067060100000000221','2067060100000000222','2067060100000000223','2067060100000000230');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
    '2067060100000000111','2067060100000000112','2067060100000000113','2067060100000000114',
    '2067060100000000121','2067060100000000122','2067060100000000123','2067060100000000130'
);

INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000111', '-1', '2067060100000000002', '新增', NULL, 'contentArticleCategoryAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000112', '-1', '2067060100000000002', '编辑', NULL, 'contentArticleCategoryEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000113', '-1', '2067060100000000002', '删除', NULL, 'contentArticleCategoryDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000114', '-1', '2067060100000000002', '改状态', NULL, 'contentArticleCategoryChangeStatus', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 按钮权限：文章列表 2067060100000000003
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000121', '-1', '2067060100000000003', '新增', NULL, 'contentArticleAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000122', '-1', '2067060100000000003', '编辑', NULL, 'contentArticleEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('2067060100000000123', '-1', '2067060100000000003', '删除', NULL, 'contentArticleDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL);

-- 隐藏菜单：添加/编辑文章
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067060100000000230';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067060100000000130';
INSERT INTO `SYS_RESOURCE` VALUES (
    '2067060100000000130', '-1', '0', '添加文章', 'contentArticleForm', 'CtArtForm01',
    'MENU', '2067060100000000001', 'MENU', '/content/article/form', 'content/article/form',
    'form-outlined', NULL, 'NO', 'YES', 'YES', 99, NULL, 'NOT_DELETE', NOW(), NULL, NULL, NULL
);

-- 更新已有菜单授权（合并按钮）
UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067060100000000002","buttonInfo":["2067060100000000111","2067060100000000112","2067060100000000113","2067060100000000114"]}'
WHERE `ID` = '2067060100000000101';

UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067060100000000003","buttonInfo":["2067060100000000121","2067060100000000122","2067060100000000123"]}'
WHERE `ID` = '2067060100000000102';

INSERT INTO `SYS_RELATION` VALUES ('2067060100000000230', '-1', '1570687866138206208', '2067060100000000130', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067060100000000130","buttonInfo":[]}');

-- 超管 API 权限（Sa-Token 接口鉴权）
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067060300000000101' AND '2067060300000000115';
INSERT INTO `SYS_RELATION` VALUES
('2067060300000000101', '-1', '1570687866138206208', '/content/articlecategory/treeList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/treeList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000102', '-1', '1570687866138206208', '/content/articlecategory/treeSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/treeSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000103', '-1', '1570687866138206208', '/content/articlecategory/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000104', '-1', '1570687866138206208', '/content/articlecategory/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000105', '-1', '1570687866138206208', '/content/articlecategory/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000106', '-1', '1570687866138206208', '/content/articlecategory/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000107', '-1', '1570687866138206208', '/content/articlecategory/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000108', '-1', '1570687866138206208', '/content/article/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000109', '-1', '1570687866138206208', '/content/article/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000110', '-1', '1570687866138206208', '/content/article/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000111', '-1', '1570687866138206208', '/content/article/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000112', '-1', '1570687866138206208', '/content/article/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000113', '-1', '1570687866138206208', '/content/article/editMaterial', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/editMaterial","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000114', '-1', '1570687866138206208', '/content/article/editRelated', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/editRelated","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
