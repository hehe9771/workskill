-- ============================================================
-- 权益记录：菜单改名 + 发放流水 API 权限
-- 日期：2026-07-29
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_benefit_issue_log_menu_perm_mysql.sql
-- ============================================================
SET NAMES utf8mb4;

-- 菜单：权益管理 → 权益记录（路由仍为 benefitGrant）
UPDATE `SYS_RESOURCE`
SET `TITLE` = '权益记录',
    `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000007'
  AND `TITLE` = '权益管理';

-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292920000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/biz/benefitIssueLog/page' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/biz/benefitIssueLog/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
    UNION ALL
    SELECT '2067292920000000002', '-1', '1570687866138206208',
           '/biz/benefitIssueLog/detail', 'SYS_ROLE_HAS_PERMISSION',
           '{"apiUrl":"/biz/benefitIssueLog/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067292921000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` REGEXP '^/biz/benefitIssueLog/'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
