-- ============================================================
-- 业绩商品设置 + 商品购买业绩规则：表结构、菜单与 API 权限
-- 日期：2026-08-15
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260815_performance_product_purchase_rule_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @CU = '1543837863788879871';
SET @db = DATABASE();

-- -------------------- 1. 业绩统计商品名单 --------------------
CREATE TABLE IF NOT EXISTS `biz_performance_product` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL COMMENT '商品ID',
  `enabled` char(1) NOT NULL DEFAULT 'Y' COMMENT 'Y可作为统计',
  `DELETE_FLAG` varchar(255) DEFAULT NULL,
  `CREATE_TIME` datetime DEFAULT NULL,
  `CREATE_USER` varchar(20) DEFAULT NULL,
  `UPDATE_TIME` datetime DEFAULT NULL,
  `UPDATE_USER` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bpp_tenant_product` (`tenant_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业绩统计商品名单';

-- -------------------- 2. shop_product 购买规则字段 --------------------
SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'perf_rule_enabled'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `perf_rule_enabled` varchar(1) NOT NULL DEFAULT ''N'' COMMENT ''购买业绩规则启用：Y/N'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'perf_time_mode'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `perf_time_mode` varchar(16) NOT NULL DEFAULT ''LONG_TERM'' COMMENT ''购买规则时间模式：LONG_TERM/DAYS'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'perf_window_days'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `perf_window_days` int NULL COMMENT ''购买规则天数窗口（DAYS 模式）'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- -------------------- 3. 商品购买业绩规则档位 --------------------
CREATE TABLE IF NOT EXISTS `shop_product_perf_step` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `sort_code` int NOT NULL DEFAULT 0,
  `required_direct_perf` decimal(12,2) NOT NULL DEFAULT 0 COMMENT '直推业绩门槛，起始档0',
  `quota_qty` int NOT NULL COMMENT '本档可买件数',
  `DELETE_FLAG` varchar(255) DEFAULT NULL,
  `CREATE_TIME` datetime DEFAULT NULL,
  `CREATE_USER` varchar(20) DEFAULT NULL,
  `UPDATE_TIME` datetime DEFAULT NULL,
  `UPDATE_USER` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_spps_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品购买业绩规则档位';

-- -------------------- 4. 菜单：业绩商品设置 --------------------
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068151500000000001', '-1', '0', '业绩商品设置', 'investmentPerformanceProduct', 'InvPerfProduct001', 'MENU', '2067200000000000001', 'MENU', '/biz/investment/performanceProduct', 'biz/investment/performanceProduct/index', 'gold-outlined', 'YES', 'YES', 'YES', 31, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151500000000001');

-- -------------------- 5. 按钮：保存（CODE 必须等于前端 hasPerm） --------------------
INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2068151500000000191', '-1', '2068151500000000001', '保存', 'investmentPerformanceProductSave', 'investmentPerformanceProductSave', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068151500000000191');

-- -------------------- 6. 超管：菜单 + 按钮授权 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068151500000000002', '-1', '1570687866138206208', '2068151500000000001', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068151500000000001","buttonInfo":["2068151500000000191"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2068151500000000002');

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2068151500000000001","buttonInfo":["2068151500000000191"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2068151500000000001';

-- -------------------- 7. 超管：API 权限 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2068151600000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/performanceProduct/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/performanceProduct/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2068151600000000002', '-1', '1570687866138206208', '/biz/performanceProduct/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProduct/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2068151600000000003', '-1', '1570687866138206208', '/biz/performanceProduct/replace', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/performanceProduct/replace","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
