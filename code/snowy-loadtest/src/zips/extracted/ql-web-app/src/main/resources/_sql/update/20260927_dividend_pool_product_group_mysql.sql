-- 分红池商品组：订单完成后按组规则入池，与订单分配佣金分开
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();
SET @CU = '1543837863788879871';

CREATE TABLE IF NOT EXISTS `biz_dividend_pool_product_group` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `group_name` varchar(100) NOT NULL COMMENT '组名',
  `scene` varchar(20) NOT NULL COMMENT 'FIRST体验 REPURCHASE复购 ANY其他',
  `calc_type` varchar(20) NOT NULL COMMENT 'PER_UNIT按件 PERCENT_CAP按比例封顶',
  `per_unit_amount` decimal(18,2) DEFAULT NULL COMMENT '每件入池金额',
  `percent_rate` decimal(10,4) DEFAULT NULL COMMENT '比例，1表示1%',
  `cap_amount` decimal(18,2) DEFAULT NULL COMMENT '封顶金额',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bdppg_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分红池商品组';

CREATE TABLE IF NOT EXISTS `biz_dividend_pool_product` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `group_id` bigint NOT NULL COMMENT '分红池商品组ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bdpp_group` (`group_id`),
  KEY `idx_bdpp_product` (`tenant_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分红池商品组成员';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_dividend_pool_income' AND COLUMN_NAME = 'product_id'),
    'SELECT 1',
    'ALTER TABLE `finance_dividend_pool_income` ADD COLUMN `product_id` bigint NULL COMMENT ''商品ID'' AFTER `order_no`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_dividend_pool_income' AND COLUMN_NAME = 'group_id'),
    'SELECT 1',
    'ALTER TABLE `finance_dividend_pool_income` ADD COLUMN `group_id` bigint NULL COMMENT ''分红池商品组ID'' AFTER `product_id`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_dividend_pool_income' AND INDEX_NAME = 'uk_fdpi_order_product_group_pool'),
    'SELECT 1',
    'ALTER TABLE `finance_dividend_pool_income` ADD UNIQUE KEY `uk_fdpi_order_product_group_pool` (`order_id`,`product_id`,`group_id`,`pool_type`)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO `biz_dividend_pool_product_group` (`id`,`tenant_id`,`group_name`,`scene`,`calc_type`,`per_unit_amount`,`percent_rate`,`cap_amount`,`delete_flag`,`create_time`,`create_user`,`update_time`,`update_user`)
SELECT '2069272700000000001', '-1', '体验分红商品组', 'FIRST', 'PER_UNIT', 1.00, NULL, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_dividend_pool_product_group` WHERE `id` = '2069272700000000001');

INSERT INTO `biz_dividend_pool_product_group` (`id`,`tenant_id`,`group_name`,`scene`,`calc_type`,`per_unit_amount`,`percent_rate`,`cap_amount`,`delete_flag`,`create_time`,`create_user`,`update_time`,`update_user`)
SELECT '2069272700000000002', '-1', '复购分红商品组', 'REPURCHASE', 'PER_UNIT', 0.30, NULL, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_dividend_pool_product_group` WHERE `id` = '2069272700000000002');

INSERT INTO `biz_dividend_pool_product_group` (`id`,`tenant_id`,`group_name`,`scene`,`calc_type`,`per_unit_amount`,`percent_rate`,`cap_amount`,`delete_flag`,`create_time`,`create_user`,`update_time`,`update_user`)
SELECT '2069272700000000003', '-1', '其他分红商品组', 'ANY', 'PERCENT_CAP', NULL, 1.0000, 1.00, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_dividend_pool_product_group` WHERE `id` = '2069272700000000003');

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,MODULE,MENU_TYPE,PATH,COMPONENT,ICON,VISIBLE,DISPLAY_LAYOUT,KEEP_LIVE,SORT_CODE,DELETE_FLAG,CREATE_TIME,UPDATE_TIME)
SELECT '2069272700000000101','-1','0','分红池商品组','investmentDividendPoolProduct','InvDivPoolProduct','MENU','2067200000000000001','MENU','/biz/investment/dividendPoolProduct','biz/investment/dividendPoolProduct/index','gold-outlined','YES','YES','YES',32,'NOT_DELETE',NOW(),NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2069272700000000101');

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,MODULE,MENU_TYPE,PATH,COMPONENT,ICON,VISIBLE,DISPLAY_LAYOUT,KEEP_LIVE,SORT_CODE,DELETE_FLAG,CREATE_TIME,UPDATE_TIME)
SELECT '2069272700000000111','-1','2069272700000000101','新增','investmentDividendPoolProductGroupAdd','investmentDividendPoolProductGroupAdd','BUTTON',NULL,'BUTTON',NULL,NULL,NULL,'YES','YES','YES',1,'NOT_DELETE',NOW(),NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2069272700000000111');

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,MODULE,MENU_TYPE,PATH,COMPONENT,ICON,VISIBLE,DISPLAY_LAYOUT,KEEP_LIVE,SORT_CODE,DELETE_FLAG,CREATE_TIME,UPDATE_TIME)
SELECT '2069272700000000112','-1','2069272700000000101','编辑','investmentDividendPoolProductGroupEdit','investmentDividendPoolProductGroupEdit','BUTTON',NULL,'BUTTON',NULL,NULL,NULL,'YES','YES','YES',2,'NOT_DELETE',NOW(),NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2069272700000000112');

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,MODULE,MENU_TYPE,PATH,COMPONENT,ICON,VISIBLE,DISPLAY_LAYOUT,KEEP_LIVE,SORT_CODE,DELETE_FLAG,CREATE_TIME,UPDATE_TIME)
SELECT '2069272700000000113','-1','2069272700000000101','删除','investmentDividendPoolProductGroupDelete','investmentDividendPoolProductGroupDelete','BUTTON',NULL,'BUTTON',NULL,NULL,NULL,'YES','YES','YES',3,'NOT_DELETE',NOW(),NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2069272700000000113');

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000121','-1','1570687866138206208','2069272700000000101','SYS_ROLE_HAS_RESOURCE','{"menuId":"2069272700000000101","buttonInfo":["2069272700000000111","2069272700000000112","2069272700000000113"]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='2069272700000000101' AND CATEGORY='SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000201','-1','1570687866138206208','/biz/investment/dividendPoolProductGroup/page','SYS_ROLE_HAS_PERMISSION',JSON_OBJECT('apiUrl','/biz/investment/dividendPoolProductGroup/page','scopeCategory','SCOPE_ALL','scopeDefineOrgIdList',JSON_ARRAY())
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='/biz/investment/dividendPoolProductGroup/page' AND CATEGORY='SYS_ROLE_HAS_PERMISSION');

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000202','-1','1570687866138206208','/biz/investment/dividendPoolProductGroup/add','SYS_ROLE_HAS_PERMISSION',JSON_OBJECT('apiUrl','/biz/investment/dividendPoolProductGroup/add','scopeCategory','SCOPE_ALL','scopeDefineOrgIdList',JSON_ARRAY())
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='/biz/investment/dividendPoolProductGroup/add' AND CATEGORY='SYS_ROLE_HAS_PERMISSION');

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000203','-1','1570687866138206208','/biz/investment/dividendPoolProductGroup/edit','SYS_ROLE_HAS_PERMISSION',JSON_OBJECT('apiUrl','/biz/investment/dividendPoolProductGroup/edit','scopeCategory','SCOPE_ALL','scopeDefineOrgIdList',JSON_ARRAY())
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='/biz/investment/dividendPoolProductGroup/edit' AND CATEGORY='SYS_ROLE_HAS_PERMISSION');

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000204','-1','1570687866138206208','/biz/investment/dividendPoolProductGroup/delete','SYS_ROLE_HAS_PERMISSION',JSON_OBJECT('apiUrl','/biz/investment/dividendPoolProductGroup/delete','scopeCategory','SCOPE_ALL','scopeDefineOrgIdList',JSON_ARRAY())
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='/biz/investment/dividendPoolProductGroup/delete' AND CATEGORY='SYS_ROLE_HAS_PERMISSION');

INSERT INTO SYS_RELATION (ID,TENANT_ID,OBJECT_ID,TARGET_ID,CATEGORY,EXT_JSON)
SELECT '2069272700000000205','-1','1570687866138206208','/biz/investment/dividendPoolProductGroup/detail','SYS_ROLE_HAS_PERMISSION',JSON_OBJECT('apiUrl','/biz/investment/dividendPoolProductGroup/detail','scopeCategory','SCOPE_ALL','scopeDefineOrgIdList',JSON_ARRAY())
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RELATION WHERE OBJECT_ID='1570687866138206208' AND TARGET_ID='/biz/investment/dividendPoolProductGroup/detail' AND CATEGORY='SYS_ROLE_HAS_PERMISSION');
