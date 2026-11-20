-- ============================================================
-- 购买业绩规则模板：表结构、商品绑定、旧数据迁移、菜单与 API 权限
-- 日期：2026-08-15
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260815_performance_rule_template_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;
SET @CU = '1543837863788879871';
SET @db = DATABASE();

CREATE TABLE IF NOT EXISTS `biz_performance_rule` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `time_mode` varchar(16) NOT NULL DEFAULT 'LONG_TERM' COMMENT 'LONG_TERM/DAYS',
  `window_days` int NULL COMMENT 'DAYS 窗口天数',
  `enabled` char(1) NOT NULL DEFAULT 'Y',
  `DELETE_FLAG` varchar(255) DEFAULT NULL,
  `CREATE_TIME` datetime DEFAULT NULL,
  `CREATE_USER` varchar(20) DEFAULT NULL,
  `UPDATE_TIME` datetime DEFAULT NULL,
  `UPDATE_USER` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bpr_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买业绩规则模板';

CREATE TABLE IF NOT EXISTS `biz_performance_rule_step` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `rule_id` varchar(20) NOT NULL,
  `sort_code` int NOT NULL DEFAULT 0,
  `required_direct_perf` decimal(12,2) NOT NULL DEFAULT 0,
  `quota_qty` int NOT NULL,
  `DELETE_FLAG` varchar(255) DEFAULT NULL,
  `CREATE_TIME` datetime DEFAULT NULL,
  `CREATE_USER` varchar(20) DEFAULT NULL,
  `UPDATE_TIME` datetime DEFAULT NULL,
  `UPDATE_USER` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bprs_rule` (`rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买业绩规则档位';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'perf_rule_id'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `perf_rule_id` varchar(20) NULL COMMENT ''绑定购买业绩规则ID'''
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 旧启用商品：规则主键复用商品 id（跨表不冲突）
INSERT INTO `biz_performance_rule` (`id`,`tenant_id`,`rule_name`,`time_mode`,`window_days`,`enabled`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`)
SELECT p.`id`, IFNULL(p.`tenant_id`, '-1'),
       IF(IFNULL(p.`product_name`,'') = '', CONCAT('商品', p.`id`, '购买规则'), CONCAT(p.`product_name`, '购买规则')),
       IF(p.`perf_time_mode` = 'DAYS', 'DAYS', 'LONG_TERM'),
       p.`perf_window_days`, 'Y', 'NOT_DELETE', NOW(), @CU
FROM `shop_product` p
WHERE p.`perf_rule_enabled` = 'Y'
  AND (p.`perf_rule_id` IS NULL OR p.`perf_rule_id` = '')
  AND IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND NOT EXISTS (SELECT 1 FROM `biz_performance_rule` r WHERE r.`id` COLLATE utf8mb4_general_ci = p.`id` COLLATE utf8mb4_general_ci);

INSERT INTO `biz_performance_rule_step` (`id`,`tenant_id`,`rule_id`,`sort_code`,`required_direct_perf`,`quota_qty`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`)
SELECT s.`id`, IFNULL(s.`tenant_id`, '-1'), s.`product_id`, s.`sort_code`, s.`required_direct_perf`, s.`quota_qty`,
       'NOT_DELETE', NOW(), @CU
FROM `shop_product_perf_step` s
INNER JOIN `shop_product` p ON p.`id` COLLATE utf8mb4_general_ci = s.`product_id` COLLATE utf8mb4_general_ci
WHERE p.`perf_rule_enabled` = 'Y'
  AND (p.`perf_rule_id` IS NULL OR p.`perf_rule_id` = '')
  AND IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(s.`DELETE_FLAG`, 'NOT_DELETE') = 'NOT_DELETE'
  AND NOT EXISTS (SELECT 1 FROM `biz_performance_rule_step` t WHERE t.`id` COLLATE utf8mb4_general_ci = s.`id` COLLATE utf8mb4_general_ci);

INSERT INTO `biz_performance_rule_step` (`id`,`tenant_id`,`rule_id`,`sort_code`,`required_direct_perf`,`quota_qty`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`)
SELECT CONCAT('ps', SUBSTRING(p.`id`, 3, 18)), IFNULL(p.`tenant_id`, '-1'), p.`id`, 0, 0, 1, 'NOT_DELETE', NOW(), @CU
FROM `shop_product` p
WHERE p.`perf_rule_enabled` = 'Y'
  AND (p.`perf_rule_id` IS NULL OR p.`perf_rule_id` = '')
  AND IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND NOT EXISTS (SELECT 1 FROM `shop_product_perf_step` s WHERE s.`product_id` COLLATE utf8mb4_general_ci = p.`id` COLLATE utf8mb4_general_ci AND IFNULL(s.`DELETE_FLAG`, 'NOT_DELETE') = 'NOT_DELETE')
  AND NOT EXISTS (SELECT 1 FROM `biz_performance_rule_step` t WHERE t.`rule_id` COLLATE utf8mb4_general_ci = p.`id` COLLATE utf8mb4_general_ci);

UPDATE `shop_product` p
SET p.`perf_rule_id` = p.`id`
WHERE p.`perf_rule_enabled` = 'Y'
  AND (p.`perf_rule_id` IS NULL OR p.`perf_rule_id` = '')
  AND IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE';

-- 菜单 业绩规则设置
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068151700000000001', '-1', '0', '业绩规则设置', 'investmentPerformanceRule', 'InvPerfRule001', 'MENU', '2067200000000000001', 'MENU', '/biz/investment/performanceRule', 'biz/investment/performanceRule/index', 'gold-outlined', 'YES', 'YES', 'YES', 30, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151700000000001');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068151700000000191', '-1', '2068151700000000001', '添加', 'investmentPerformanceRuleAdd', 'investmentPerformanceRuleAdd', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151700000000191');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068151700000000192', '-1', '2068151700000000001', '编辑', 'investmentPerformanceRuleEdit', 'investmentPerformanceRuleEdit', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151700000000192');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068151700000000193', '-1', '2068151700000000001', '删除', 'investmentPerformanceRuleDelete', 'investmentPerformanceRuleDelete', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151700000000193');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068151700000000002', '-1', '1570687866138206208', '2068151700000000001', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068151700000000001","buttonInfo":["2068151700000000191","2068151700000000192","2068151700000000193"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2068151700000000002');

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2068151700000000001","buttonInfo":["2068151700000000191","2068151700000000192","2068151700000000193"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2068151700000000001';

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2068151800000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/performanceRule/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/performanceRule/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2068151800000000002', '-1', '1570687866138206208', '/biz/performanceRule/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceRule/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2068151800000000003', '-1', '1570687866138206208', '/biz/performanceRule/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceRule/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2068151800000000004', '-1', '1570687866138206208', '/biz/performanceRule/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceRule/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2068151800000000005', '-1', '1570687866138206208', '/biz/performanceRule/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceRule/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2068151800000000006', '-1', '1570687866138206208', '/biz/performanceRule/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceRule/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
