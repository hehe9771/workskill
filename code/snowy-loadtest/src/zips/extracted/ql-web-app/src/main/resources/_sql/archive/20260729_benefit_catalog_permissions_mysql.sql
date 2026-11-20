-- ============================================================
-- 权益配置目录：单项 / 套餐 / 身份默认绑定 API 权限（超管 + 业务管理员）
-- 根因：Task 5 新接口 benefitItem|Package|Binding 未入库
-- 日期：2026-07-29
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_benefit_catalog_permissions_mysql.sql
-- ============================================================
-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292900000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/benefitItem/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/benefitItem/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2067292900000000002', '-1', '1570687866138206208', '/biz/benefitItem/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitItem/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000003', '-1', '1570687866138206208', '/biz/benefitItem/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitItem/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000004', '-1', '1570687866138206208', '/biz/benefitItem/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitItem/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000005', '-1', '1570687866138206208', '/biz/benefitItem/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitItem/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000011', '-1', '1570687866138206208', '/biz/benefitPackage/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitPackage/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000012', '-1', '1570687866138206208', '/biz/benefitPackage/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitPackage/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000013', '-1', '1570687866138206208', '/biz/benefitPackage/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitPackage/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000014', '-1', '1570687866138206208', '/biz/benefitPackage/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitPackage/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000015', '-1', '1570687866138206208', '/biz/benefitPackage/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitPackage/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000021', '-1', '1570687866138206208', '/biz/benefitBinding/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitBinding/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000022', '-1', '1570687866138206208', '/biz/benefitBinding/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitBinding/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000023', '-1', '1570687866138206208', '/biz/benefitBinding/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitBinding/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000024', '-1', '1570687866138206208', '/biz/benefitBinding/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitBinding/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067292900000000025', '-1', '1570687866138206208', '/biz/benefitBinding/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitBinding/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

-- 业务管理员：复制超管已有权益目录 API 权限
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067292910000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` REGEXP '^/biz/benefit(Item|Package|Binding)/'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
