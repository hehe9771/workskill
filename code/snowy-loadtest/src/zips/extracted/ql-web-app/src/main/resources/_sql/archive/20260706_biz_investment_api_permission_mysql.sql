-- ============================================================
-- 招商中心：补全 API 权限（超管 + 业务管理员）
-- 根因：菜单已授权但 /biz/role/page 等核心接口权限未入库
-- 日期：2026-07-06
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260706_biz_investment_api_permission_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 模块显示名：招商管理 → 招商中心
UPDATE `SYS_RESOURCE`
SET `TITLE` = '招商中心', `COLOR` = '#13C2C2', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000001';

-- 招商 API 权限清单
-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067200600000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/biz/role/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/biz/role/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2067200600000000002', '-1', '1570687866138206208', '/biz/role/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000000003', '-1', '1570687866138206208', '/biz/role/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000000004', '-1', '1570687866138206208', '/biz/role/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000000005', '-1', '1570687866138206208', '/biz/role/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000011', '-1', '1570687866138206208', '/biz/allocationRule/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationRule/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000012', '-1', '1570687866138206208', '/biz/allocationRule/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationRule/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000013', '-1', '1570687866138206208', '/biz/allocationRule/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationRule/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000014', '-1', '1570687866138206208', '/biz/allocationRule/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationRule/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000015', '-1', '1570687866138206208', '/biz/allocationRule/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/allocationRule/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000021', '-1', '1570687866138206208', '/biz/depositBet/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/depositBet/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000022', '-1', '1570687866138206208', '/biz/depositBet/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/depositBet/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000023', '-1', '1570687866138206208', '/biz/depositBet/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/depositBet/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000024', '-1', '1570687866138206208', '/biz/depositBet/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/depositBet/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000025', '-1', '1570687866138206208', '/biz/depositBet/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/depositBet/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000031', '-1', '1570687866138206208', '/biz/benefitTemplate/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitTemplate/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000032', '-1', '1570687866138206208', '/biz/benefitTemplate/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitTemplate/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000033', '-1', '1570687866138206208', '/biz/benefitTemplate/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitTemplate/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000034', '-1', '1570687866138206208', '/biz/benefitTemplate/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitTemplate/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000035', '-1', '1570687866138206208', '/biz/benefitTemplate/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitTemplate/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000041', '-1', '1570687866138206208', '/biz/ladder/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/ladder/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000042', '-1', '1570687866138206208', '/biz/ladder/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/ladder/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000043', '-1', '1570687866138206208', '/biz/ladder/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/ladder/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000044', '-1', '1570687866138206208', '/biz/ladder/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/ladder/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000045', '-1', '1570687866138206208', '/biz/ladder/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/ladder/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000051', '-1', '1570687866138206208', '/biz/benefitGrant/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitGrant/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000052', '-1', '1570687866138206208', '/biz/benefitGrant/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitGrant/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000053', '-1', '1570687866138206208', '/biz/benefitGrant/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/benefitGrant/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000054', '-1', '1570687866138206208', '/biz/betExclude/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/betExclude/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000055', '-1', '1570687866138206208', '/biz/preCondition/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/preCondition/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000056', '-1', '1570687866138206208', '/biz/preCondition/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/preCondition/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000061', '-1', '1570687866138206208', '/biz/earningRecord/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/earningRecord/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067200600000062', '-1', '1570687866138206208', '/biz/earningRecord/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/earningRecord/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067990600000013', '-1', '1570687866138206208', '/biz/role/submitAudit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/submitAudit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' UNION ALL
    SELECT '2067990600000014', '-1', '1570687866138206208', '/biz/role/payRemaining', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/role/payRemaining","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

-- 业务管理员：复制超管已有招商 API 权限（含本次补全）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067200800000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` REGEXP '^/biz/(role|ladder|allocationRule|depositBet|benefitTemplate|benefitGrant|betExclude|preCondition|earningRecord)'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
