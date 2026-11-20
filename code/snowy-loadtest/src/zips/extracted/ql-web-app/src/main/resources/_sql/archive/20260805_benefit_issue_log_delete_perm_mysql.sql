-- ============================================================
-- 权益记录：删除流水 API 权限
-- 日期：2026-08-05
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260805_benefit_issue_log_delete_perm_mysql.sql
-- ============================================================
SET NAMES utf8mb4;

-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292920000000003' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/biz/benefitIssueLog/delete' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/biz/benefitIssueLog/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067292922000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` = '/biz/benefitIssueLog/delete'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
