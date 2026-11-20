-- ============================================================
-- 淼达推送 / 刷新状态：超管接口权限
-- 日期：2026-09-27
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067092710000000701', '-1', '1570687866138206208', '/order/manage/pushMiaoda',
       'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/order/manage/pushMiaoda","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID`='1570687866138206208'
    AND `TARGET_ID`='/order/manage/pushMiaoda'
    AND `CATEGORY`='SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067092710000000702', '-1', '1570687866138206208', '/order/manage/miaodaRefresh',
       'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/order/manage/miaodaRefresh","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID`='1570687866138206208'
    AND `TARGET_ID`='/order/manage/miaodaRefresh'
    AND `CATEGORY`='SYS_ROLE_HAS_PERMISSION'
);
