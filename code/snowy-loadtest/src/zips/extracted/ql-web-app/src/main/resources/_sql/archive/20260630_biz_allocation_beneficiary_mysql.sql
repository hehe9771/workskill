-- ============================================================
-- 分配受益方字典表 + 标准11项种子 + 菜单与 API 权限
-- 日期：2026-06-30
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260630_biz_allocation_beneficiary_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @CU = '1543837863788879871';

CREATE TABLE IF NOT EXISTS `biz_allocation_beneficiary` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `beneficiary_code` varchar(64) NOT NULL COMMENT '受益方编码，规则明细 target_key 引用',
    `beneficiary_name` varchar(128) NOT NULL COMMENT '受益方显示名称',
    `scenario` varchar(32) DEFAULT 'both' COMMENT 'mall/biz/both',
    `resolver_type` varchar(64) NOT NULL COMMENT '解析器类型',
    `resolver_config` varchar(512) DEFAULT NULL COMMENT '解析参数 JSON',
    `role_code` varchar(64) DEFAULT NULL COMMENT '同步商城分佣 role_code',
    `scene_type` varchar(16) DEFAULT NULL COMMENT 'REFERRER/ALLIANCE',
    `split_mode` varchar(32) DEFAULT 'SINGLE' COMMENT 'SINGLE/DUAL_SCENE_PROMOTER/EXTERNAL_ONLY/POOL_PER_UNIT',
    `allowed_alloc_types` varchar(256) DEFAULT 'fixed,percent,percent_of_A,per_unit,disabled' COMMENT '允许的分配类型',
    `default_alloc_type` varchar(32) DEFAULT 'disabled' COMMENT '导入标准项时的默认分配类型',
    `default_alloc_value` decimal(12,4) DEFAULT 0 COMMENT '导入标准项时的默认分配值',
    `sort_code` int DEFAULT 0,
    `is_system` char(1) DEFAULT 'N' COMMENT '系统内置 Y 不可删',
    `enabled` char(1) DEFAULT 'Y',
    `remark` varchar(512) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_beneficiary_code` (`beneficiary_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分配受益方字典';

-- 标准 11 项（INSERT IGNORE 幂等）
INSERT IGNORE INTO `biz_allocation_beneficiary`
(`id`, `tenant_id`, `beneficiary_code`, `beneficiary_name`, `scenario`, `resolver_type`, `resolver_config`,
 `role_code`, `scene_type`, `split_mode`, `allowed_alloc_types`, `default_alloc_type`, `default_alloc_value`,
 `sort_code`, `is_system`, `enabled`, `delete_flag`, `create_time`, `create_user`)
VALUES
('2067300100000000001', '-1', 'providerA', '推广商（直推）', 'both', 'DUAL_SCENE_PROMOTER',
 '{"splits":[{"roleCode":"DIRECT_REFERRER","sceneType":"REFERRER"},{"roleCode":"DIRECT_ALLIANCE","sceneType":"ALLIANCE"}]}',
 'DIRECT_REFERRER,DIRECT_ALLIANCE', NULL, 'DUAL_SCENE_PROMOTER', 'fixed,percent,percent_of_A,per_unit,disabled', 'percent', 20.0000,
 1, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000002', '-1', 'providerB', '服务商（上级）', 'both', 'PARENT_SERVICE_PROVIDER', NULL,
 'PARENT_SERVICE_PROVIDER', NULL, 'SINGLE', 'percent,percent_of_A,disabled', 'percent_of_A', 20.0000,
 2, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000003', '-1', 'deliveryStation', '盟主配送费', 'mall', 'IDENTITY_SINGLE', '{"identityTag":"DELIVERY_STATION"}',
 'DELIVERY_STATION', NULL, 'SINGLE', 'fixed,per_unit,disabled', 'fixed', 3.0000,
 3, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000004', '-1', 'deliveryWarehouse', '服务中心仓储费', 'mall', 'IDENTITY_SINGLE', '{"identityTag":"WAREHOUSE_CENTER"}',
 'WAREHOUSE', NULL, 'SINGLE', 'fixed,per_unit,disabled', 'fixed', 1.0000,
 4, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000005', '-1', 'agentDistrict', '区县代理', 'both', 'REGION_AGENT', '{"level":"DISTRICT"}',
 'DISTRICT_AGENT', NULL, 'SINGLE', 'fixed,percent,disabled', 'percent', 1.0000,
 5, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000006', '-1', 'agentCity', '市级代理', 'both', 'REGION_AGENT', '{"level":"CITY"}',
 'CITY_AGENT', NULL, 'SINGLE', 'fixed,percent,disabled', 'percent', 1.2000,
 6, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000007', '-1', 'agentProvince', '省级代理', 'both', 'REGION_AGENT', '{"level":"PROVINCE"}',
 'PROVINCE_AGENT', NULL, 'SINGLE', 'fixed,percent,disabled', 'percent', 1.2000,
 7, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000008', '-1', 'shareholder', '股东分红', 'both', 'POOL_PER_UNIT_ROLE', '{"roleTypeId":"2067200100000000001"}',
 NULL, NULL, 'POOL_PER_UNIT', 'per_unit,disabled', 'per_unit', 1.0000,
 8, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000009', '-1', 'cofounder', '联创分红', 'both', 'POOL_PER_UNIT_ROLE', '{"roleTypeId":"2067200100000000002"}',
 NULL, NULL, 'POOL_PER_UNIT', 'per_unit,disabled', 'per_unit', 1.0000,
 9, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000010', '-1', 'branch', '分公司', 'both', 'EXTERNAL_ONLY', NULL,
 NULL, NULL, 'EXTERNAL_ONLY', 'fixed,percent,disabled', 'percent', 1.5000,
 10, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU),
('2067300100000000011', '-1', 'investment', '招商服务中心', 'both', 'IDENTITY_SINGLE', '{"identityTag":"INVESTMENT_CENTER"}',
 'INVESTMENT_CENTER', NULL, 'SINGLE', 'fixed,percent,disabled', 'percent', 1.0000,
 11, 'Y', 'Y', 'NOT_DELETE', NOW(), @CU);

-- 菜单：受益方管理（订单分配规则之后 sort=25）
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067300000000000001', '-1', '0', '受益方管理', 'investmentAllocBeneficiary', 'InvBen001', 'MENU', '2067200000000000001', 'MENU',
       '/biz/investment/allocationBeneficiary', 'biz/investment/allocationBeneficiary/index', 'team-outlined', 'YES', 'YES', 'YES', 25, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067300000000000001');

-- API 权限：超管 + 业务管理员
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067300600000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/allocationBeneficiary/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/allocationBeneficiary/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2067300600000000002', '-1', '1570687866138206208', '/biz/allocationBeneficiary/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000003', '-1', '1570687866138206208', '/biz/allocationBeneficiary/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000004', '-1', '1570687866138206208', '/biz/allocationBeneficiary/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000005', '-1', '1570687866138206208', '/biz/allocationBeneficiary/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000006', '-1', '1570687866138206208', '/biz/allocationBeneficiary/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000007', '-1', '1570687866138206208', '/biz/allocationBeneficiary/importStandard', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/importStandard","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000008', '-1', '1570687866138206209', '/biz/allocationBeneficiary/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000009', '-1', '1570687866138206209', '/biz/allocationBeneficiary/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000010', '-1', '1570687866138206209', '/biz/allocationBeneficiary/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000011', '-1', '1570687866138206209', '/biz/allocationBeneficiary/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000012', '-1', '1570687866138206209', '/biz/allocationBeneficiary/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000013', '-1', '1570687866138206209', '/biz/allocationBeneficiary/listEnabled', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/listEnabled","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067300600000000014', '-1', '1570687866138206209', '/biz/allocationBeneficiary/importStandard', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationBeneficiary/importStandard","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

-- 菜单授权：超管 + 业务管理员
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300500000000001', '-1', '1570687866138206208', '2067300000000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067300000000000001","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300500000000001');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067300500000000002', '-1', '1570687866138206209', '2067300000000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067300000000000001","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067300500000000002');
