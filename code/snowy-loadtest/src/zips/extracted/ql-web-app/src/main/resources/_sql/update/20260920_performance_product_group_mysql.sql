-- 业绩商品组：名单改组，规则/阶梯绑定组
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();
SET @CU = '1543837863788879871';

CREATE TABLE IF NOT EXISTS `biz_performance_product_group` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `group_name` varchar(100) NOT NULL COMMENT '组名',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bppg_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='业绩商品组';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_product' AND COLUMN_NAME = 'group_id'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_product` ADD COLUMN `group_id` bigint NULL COMMENT ''商品组ID'' AFTER `product_id`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_rule' AND COLUMN_NAME = 'product_group_id'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_rule` ADD COLUMN `product_group_id` bigint NULL COMMENT ''业绩商品组ID'' AFTER `enabled`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_ladder' AND COLUMN_NAME = 'product_group_id'),
    'SELECT 1',
    'ALTER TABLE `biz_ladder` ADD COLUMN `product_group_id` bigint NULL COMMENT ''业绩商品组ID'' AFTER `role_level_id`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO `biz_performance_product_group` (`id`, `tenant_id`, `group_name`, `delete_flag`, `create_time`, `create_user`)
SELECT UUID_SHORT(), src.tenant_id, '默认业绩商品组', 'NOT_DELETE', NOW(), @CU
FROM (
  SELECT DISTINCT COALESCE(tenant_id, '-1') AS tenant_id FROM biz_performance_product
  UNION
  SELECT DISTINCT COALESCE(tenant_id, '-1') FROM biz_performance_rule
  UNION
  SELECT DISTINCT COALESCE(tenant_id, '-1') FROM biz_ladder
) src
WHERE NOT EXISTS (
  SELECT 1 FROM biz_performance_product_group g
  WHERE g.tenant_id <=> src.tenant_id AND g.group_name = '默认业绩商品组'
    AND (g.delete_flag = 'NOT_DELETE' OR g.delete_flag IS NULL)
);

UPDATE biz_performance_product p
INNER JOIN biz_performance_product_group g
  ON g.tenant_id <=> COALESCE(p.tenant_id, '-1') AND g.group_name = '默认业绩商品组'
  AND (g.delete_flag = 'NOT_DELETE' OR g.delete_flag IS NULL)
SET p.group_id = g.id
WHERE p.group_id IS NULL;

UPDATE biz_performance_rule r
INNER JOIN biz_performance_product_group g
  ON g.tenant_id <=> COALESCE(r.tenant_id, '-1') AND g.group_name = '默认业绩商品组'
  AND (g.delete_flag = 'NOT_DELETE' OR g.delete_flag IS NULL)
SET r.product_group_id = g.id
WHERE r.product_group_id IS NULL;

UPDATE biz_ladder l
INNER JOIN biz_performance_product_group g
  ON g.tenant_id <=> COALESCE(l.tenant_id, '-1') AND g.group_name = '默认业绩商品组'
  AND (g.delete_flag = 'NOT_DELETE' OR g.delete_flag IS NULL)
SET l.product_group_id = g.id
WHERE l.product_group_id IS NULL;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_product' AND COLUMN_NAME = 'group_id' AND IS_NULLABLE = 'NO'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_product` MODIFY COLUMN `group_id` bigint NOT NULL COMMENT ''商品组ID'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_rule' AND COLUMN_NAME = 'product_group_id' AND IS_NULLABLE = 'NO'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_rule` MODIFY COLUMN `product_group_id` bigint NOT NULL COMMENT ''业绩商品组ID'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_ladder' AND COLUMN_NAME = 'product_group_id' AND IS_NULLABLE = 'NO'),
    'SELECT 1',
    'ALTER TABLE `biz_ladder` MODIFY COLUMN `product_group_id` bigint NOT NULL COMMENT ''业绩商品组ID'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_product' AND INDEX_NAME = 'uk_bpp_tenant_product'),
    'ALTER TABLE `biz_performance_product` DROP INDEX `uk_bpp_tenant_product`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_performance_product' AND INDEX_NAME = 'uk_bpp_tenant_group_product'),
    'SELECT 1',
    'ALTER TABLE `biz_performance_product` ADD UNIQUE KEY `uk_bpp_tenant_group_product` (`tenant_id`,`group_id`,`product_id`)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `SYS_RESOURCE`
SET `TITLE` = '业绩商品组', `UPDATE_TIME` = NOW()
WHERE `ID` = '2068151500000000001' AND `TITLE` <> '业绩商品组';

UPDATE `SYS_RESOURCE`
SET `DELETE_FLAG` = 'DELETED', `UPDATE_TIME` = NOW()
WHERE `ID` = '2068151500000000191' AND `DELETE_FLAG` <> 'DELETED';

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069202000000000192', '-1', '2068151500000000001', '新增', 'investmentPerformanceProductGroupAdd', 'investmentPerformanceProductGroupAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2069202000000000192');
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069202000000000193', '-1', '2068151500000000001', '编辑', 'investmentPerformanceProductGroupEdit', 'investmentPerformanceProductGroupEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2069202000000000193');
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069202000000000194', '-1', '2068151500000000001', '删除', 'investmentPerformanceProductGroupDelete', 'investmentPerformanceProductGroupDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2069202000000000194');

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2068151500000000001","buttonInfo":["2069202000000000192","2069202000000000193","2069202000000000194"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2068151500000000001';

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2069202000000001001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/performanceProductGroup/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/performanceProductGroup/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2069202000000001002', '-1', '1570687866138206208', '/biz/performanceProductGroup/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProductGroup/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2069202000000001003', '-1', '1570687866138206208', '/biz/performanceProductGroup/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProductGroup/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2069202000000001004', '-1', '1570687866138206208', '/biz/performanceProductGroup/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProductGroup/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2069202000000001005', '-1', '1570687866138206208', '/biz/performanceProductGroup/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProductGroup/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2069202000000001006', '-1', '1570687866138206208', '/biz/performanceProductGroup/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProductGroup/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
