-- 供应商分类管理：表、种子数据、菜单与权限
-- 注意：菜单 ID 不可与商品审核(2067170100000000001)冲突，挂到商城·供应商中心下
-- mysql --default-character-set=utf8mb4 < this_file

SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';
SET @BIZ_ROLE = '1570687866138206209';
SET @MALL_MODULE = '2063985852143710210';
SET @SUPPLIER_CATALOG = '2067210100000000005';
SET @MENU = '2067220100000000001';
SET @BTN_ADD = '2067220100000000002';
SET @BTN_EDIT = '2067220100000000003';
SET @BTN_DEL = '2067220100000000004';

CREATE TABLE IF NOT EXISTS `supplier_category` (
    `id`            varchar(32)  NOT NULL COMMENT '主键',
    `tenant_id`     varchar(20)  DEFAULT '-1' COMMENT '租户ID',
    `category_name` varchar(64)  NOT NULL COMMENT '分类名称',
    `sort_code`     int          DEFAULT 99 COMMENT '排序',
    `status`        varchar(20)  DEFAULT 'ENABLE' COMMENT '状态 ENABLE/DISABLE',
    `remark`        varchar(255) DEFAULT NULL COMMENT '备注',
    `delete_flag`   varchar(20)  DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time`   datetime     DEFAULT NULL COMMENT '创建时间',
    `create_user`   varchar(20)  DEFAULT NULL COMMENT '创建人',
    `update_time`   datetime     DEFAULT NULL COMMENT '更新时间',
    `update_user`   varchar(20)  DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_supplier_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商分类';

-- 兼容历史字典 SUPPLIER_TYPE 的取值，id 使用原字典值
INSERT INTO `supplier_category` (`id`, `tenant_id`, `category_name`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT 'FOOD_BEVERAGE', '-1', '食品饮料', 10, 'ENABLE', '历史字典迁移', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier_category` WHERE `id` = 'FOOD_BEVERAGE');

INSERT INTO `supplier_category` (`id`, `tenant_id`, `category_name`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT 'AGRICULTURAL', '-1', '农产品', 20, 'ENABLE', '历史字典迁移', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier_category` WHERE `id` = 'AGRICULTURAL');

INSERT INTO `supplier_category` (`id`, `tenant_id`, `category_name`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT 'CRAFT', '-1', '工艺品', 30, 'ENABLE', '历史字典迁移', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier_category` WHERE `id` = 'CRAFT');

INSERT INTO `supplier_category` (`id`, `tenant_id`, `category_name`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT 'DAILY', '-1', '日用品', 40, 'ENABLE', '历史字典迁移', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier_category` WHERE `id` = 'DAILY');

INSERT INTO `supplier_category` (`id`, `tenant_id`, `category_name`, `sort_code`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT 'OTHER', '-1', '其他', 50, 'ENABLE', '历史字典迁移', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `supplier_category` WHERE `id` = 'OTHER');

-- 清理历史错误：误挂到商品审核下的分类删除按钮
DELETE FROM `SYS_RESOURCE`
WHERE `ID` = '2067170100000000004' AND `CODE` = 'supplierCategoryDelete';

-- 菜单：商城 · 供应商中心 · 供应商分类
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @MENU, '-1', @SUPPLIER_CATALOG, '供应商分类', 'supplierCategory', 'SupCategory001', 'MENU', @MALL_MODULE, 'MENU', '/supplier/category', 'supplier/category/index', 'appstore-outlined', NULL, 'YES', 'YES', 'YES', 5, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `PATH` = '/supplier/category' AND `CATEGORY` = 'MENU' AND `DELETE_FLAG` = 'NOT_DELETE');

-- 若已通过接口创建过菜单（path 已存在），同步挂到供应商中心
UPDATE `SYS_RESOURCE`
SET `PARENT_ID` = @SUPPLIER_CATALOG,
    `MODULE` = @MALL_MODULE,
    `TITLE` = '供应商分类',
    `NAME` = 'supplierCategory',
    `COMPONENT` = 'supplier/category/index',
    `ICON` = 'appstore-outlined',
    `SORT_CODE` = 5,
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = @CU
WHERE `PATH` = '/supplier/category' AND `CATEGORY` = 'MENU' AND `DELETE_FLAG` = 'NOT_DELETE';

SET @MENU_REAL = (SELECT `ID` FROM `SYS_RESOURCE` WHERE `PATH` = '/supplier/category' AND `CATEGORY` = 'MENU' AND `DELETE_FLAG` = 'NOT_DELETE' LIMIT 1);

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_ADD, '-1', @MENU_REAL, '新增', NULL, 'supplierCategoryAdd', 'BUTTON', @MALL_MODULE, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE @MENU_REAL IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `CODE` = 'supplierCategoryAdd' AND `CATEGORY` = 'BUTTON' AND `DELETE_FLAG` = 'NOT_DELETE');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_EDIT, '-1', @MENU_REAL, '编辑', NULL, 'supplierCategoryEdit', 'BUTTON', @MALL_MODULE, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE @MENU_REAL IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `CODE` = 'supplierCategoryEdit' AND `CATEGORY` = 'BUTTON' AND `DELETE_FLAG` = 'NOT_DELETE');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT @BTN_DEL, '-1', @MENU_REAL, '删除', NULL, 'supplierCategoryDelete', 'BUTTON', @MALL_MODULE, 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE @MENU_REAL IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `CODE` = 'supplierCategoryDelete' AND `CATEGORY` = 'BUTTON' AND `DELETE_FLAG` = 'NOT_DELETE');

-- 角色授权菜单（超管 / 业管）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000101', '-1', @SUPER_ROLE, @MENU_REAL, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_REAL, '","buttonInfo":[',
              IFNULL((SELECT CONCAT('"', GROUP_CONCAT(`ID` SEPARATOR '","'), '"') FROM `SYS_RESOURCE`
                      WHERE `PARENT_ID` = @MENU_REAL AND `CATEGORY` = 'BUTTON' AND `DELETE_FLAG` = 'NOT_DELETE'), ''),
              ']}')
FROM DUAL WHERE @MENU_REAL IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @MENU_REAL AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000102', '-1', @BIZ_ROLE, @MENU_REAL, 'SYS_ROLE_HAS_RESOURCE',
       CONCAT('{"menuId":"', @MENU_REAL, '","buttonInfo":[',
              IFNULL((SELECT CONCAT('"', GROUP_CONCAT(`ID` SEPARATOR '","'), '"') FROM `SYS_RESOURCE`
                      WHERE `PARENT_ID` = @MENU_REAL AND `CATEGORY` = 'BUTTON' AND `DELETE_FLAG` = 'NOT_DELETE'), ''),
              ']}')
FROM DUAL WHERE @MENU_REAL IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = @MENU_REAL AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE');

-- API 权限
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000201', '-1', @SUPER_ROLE, '/supplier/category/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000202', '-1', @SUPER_ROLE, '/supplier/category/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/add' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000203', '-1', @SUPER_ROLE, '/supplier/category/edit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/edit' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000204', '-1', @SUPER_ROLE, '/supplier/category/delete', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/delete' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000205', '-1', @SUPER_ROLE, '/supplier/category/detail', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/detail' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000206', '-1', @SUPER_ROLE, '/supplier/category/list', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/supplier/category/list' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000211', '-1', @BIZ_ROLE, '/supplier/category/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000212', '-1', @BIZ_ROLE, '/supplier/category/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/add' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000213', '-1', @BIZ_ROLE, '/supplier/category/edit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/edit' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000214', '-1', @BIZ_ROLE, '/supplier/category/delete', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/delete' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000215', '-1', @BIZ_ROLE, '/supplier/category/detail', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/detail' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067220100000000216', '-1', @BIZ_ROLE, '/supplier/category/list', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/category/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '/supplier/category/list' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');
