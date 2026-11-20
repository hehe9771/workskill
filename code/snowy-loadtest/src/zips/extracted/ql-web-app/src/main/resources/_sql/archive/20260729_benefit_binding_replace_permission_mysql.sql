-- ============================================================
-- 权益绑定：replaceForSubject API 权限（超管 + 业务管理员）
-- 日期：2026-07-29
-- ============================================================
-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292900000000026' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/biz/benefitBinding/replaceForSubject' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/biz/benefitBinding/replaceForSubject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067292910000026', '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` = '/biz/benefitBinding/replaceForSubject'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
