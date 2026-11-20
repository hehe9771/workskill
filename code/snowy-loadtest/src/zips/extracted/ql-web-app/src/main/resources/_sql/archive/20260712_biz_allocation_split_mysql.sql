-- 订单分配 / 招商分配 拆分：菜单、新表、种子数据、权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @CU = '1543837863788879871';
SET @INVEST_MODULE = '2067200000000000001';
SET @SUPER_ROLE = '1570687866138206208';
SET @BIZ_ADMIN_ROLE = '1570687866138206209';

-- ========== 菜单改名 ==========
UPDATE `SYS_RESOURCE` SET `TITLE` = '订单分配', `UPDATE_TIME` = NOW(), `UPDATE_USER` = @CU
WHERE `ID` = '2067200000000000003';

-- ========== 招商分配菜单 ==========
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067200000000000020', '-1', '0', '招商分配', 'investmentBizAlloc', 'InvBizAlloc001', 'MENU', @INVEST_MODULE, 'MENU',
       '/biz/investment/bizAllocation', 'biz/investment/bizAllocation/index', 'partition-outlined', 'YES', 'YES', 'YES', 21, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067200000000000020');

-- ========== 招商分配表 ==========
CREATE TABLE IF NOT EXISTS `biz_biz_allocation_setting` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `calc_basis` varchar(32) DEFAULT 'receivable' COMMENT 'receivable=应收金额 received=实收金额',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商分配全局设置';

CREATE TABLE IF NOT EXISTS `biz_biz_allocation_item` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `source_beneficiary_code` varchar(64) NOT NULL COMMENT '招商对象编码',
    `target_beneficiary_code` varchar(64) NOT NULL COMMENT '分配对象编码',
    `alloc_type` varchar(32) NOT NULL COMMENT 'fixed/percent',
    `alloc_value` decimal(12,4) DEFAULT 0 COMMENT '分配值',
    `enabled` char(1) DEFAULT 'Y' COMMENT 'Y/N',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_biz_alloc_item_source` (`source_beneficiary_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招商分配明细';

-- 默认全局设置
INSERT INTO `biz_biz_allocation_setting` (`id`, `tenant_id`, `calc_basis`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067200800000000001', '-1', 'receivable', 'NOT_DELETE', NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_biz_allocation_setting` WHERE `id` = '2067200800000000001');

-- 默认分配规则（对齐产品设计稿）
INSERT INTO `biz_biz_allocation_item`
(`id`, `tenant_id`, `source_beneficiary_code`, `target_beneficiary_code`, `alloc_type`, `alloc_value`, `enabled`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT * FROM (
    SELECT '2067200800000000101' AS id, '-1' AS tenant_id, 'cofounder' AS source_beneficiary_code, 'providerB' AS target_beneficiary_code, 'fixed' AS alloc_type, 10.0000 AS alloc_value, 'Y' AS enabled, 1 AS sort_code, 'NOT_DELETE' AS delete_flag, NOW() AS create_time, @CU AS create_user
    UNION ALL SELECT '2067200800000000102', '-1', 'branch', 'providerB', 'percent', 8.0000, 'Y', 2, 'NOT_DELETE', NOW(), @CU
    UNION ALL SELECT '2067200800000000103', '-1', 'citycompany', 'providerB', 'percent', 5.0000, 'Y', 3, 'NOT_DELETE', NOW(), @CU
    UNION ALL SELECT '2067200800000000104', '-1', 'agentProvince', 'providerB', 'percent', 10.0000, 'Y', 4, 'NOT_DELETE', NOW(), @CU
    UNION ALL SELECT '2067200800000000105', '-1', 'agentCity', 'providerB', 'percent', 5.0000, 'Y', 5, 'NOT_DELETE', NOW(), @CU
) t
WHERE NOT EXISTS (SELECT 1 FROM `biz_biz_allocation_item` LIMIT 1);

-- 市分公司受益方（若不存在则补）
INSERT IGNORE INTO `biz_allocation_beneficiary`
(`id`, `tenant_id`, `beneficiary_code`, `beneficiary_name`, `scenario`, `resolver_type`, `split_mode`,
 `allowed_alloc_types`, `default_alloc_type`, `default_alloc_value`, `sort_code`, `is_system`, `enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067300100000000012', '-1', 'citycompany', '市分公司', 'biz', 'EXTERNAL_ONLY', 'EXTERNAL_ONLY',
 'fixed,percent,disabled', 'percent', 5.0000, 11, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU);

-- 历史 biz 场景规则明细迁移至招商分配（幂等：仅当新表为空且存在 biz 明细时）
INSERT INTO `biz_biz_allocation_item`
(`id`, `tenant_id`, `source_beneficiary_code`, `target_beneficiary_code`, `alloc_type`, `alloc_value`, `enabled`, `sort_code`, `delete_flag`, `create_time`, `create_user`)
SELECT CONCAT('MIG', i.`id`), i.`tenant_id`, i.`target_key`, 'providerB', i.`alloc_type`, i.`alloc_value`, i.`enabled`, i.`sort_code`, 'NOT_DELETE', NOW(), @CU
FROM `biz_allocation_rule_item` i
INNER JOIN `biz_allocation_rule` r ON r.`id` = i.`rule_id` AND r.`delete_flag` = 'NOT_DELETE'
WHERE i.`delete_flag` = 'NOT_DELETE'
  AND (r.`scenario` = 'biz' OR i.`item_scenario` = 'biz')
  AND NOT EXISTS (SELECT 1 FROM `biz_biz_allocation_item` LIMIT 1);

-- 订单分配规则统一为 mall
UPDATE `biz_allocation_rule` SET `scenario` = 'mall', `update_time` = NOW()
WHERE `scenario` IN ('biz', 'both') AND `delete_flag` = 'NOT_DELETE';

-- ========== 菜单授权 ==========
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000001', '-1', @SUPER_ROLE, '2067200000000000020', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067200000000000020","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000001');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000002', '-1', @BIZ_ADMIN_ROLE, '2067200000000000020', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067200000000000020","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000002');

-- ========== API 权限 ==========
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000011', '-1', @SUPER_ROLE, '/biz/investment/bizAllocation/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000011');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000012', '-1', @SUPER_ROLE, '/biz/investment/bizAllocation/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000012');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000013', '-1', @SUPER_ROLE, '/biz/investment/bizAllocation/sourceRoles', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/sourceRoles","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000013');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000021', '-1', @BIZ_ADMIN_ROLE, '/biz/investment/bizAllocation/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000021');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000022', '-1', @BIZ_ADMIN_ROLE, '/biz/investment/bizAllocation/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000022');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067200800000000023', '-1', @BIZ_ADMIN_ROLE, '/biz/investment/bizAllocation/sourceRoles', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/investment/bizAllocation/sourceRoles","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067200800000000023');
