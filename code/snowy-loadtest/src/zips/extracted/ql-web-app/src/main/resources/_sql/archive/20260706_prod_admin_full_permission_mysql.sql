-- ============================================================
-- 生产环境 admin / superAdmin 全量权限修复（幂等）
-- 问题：
--   1) admin 账号绑定自定义角色 xgfWlLiEmY，仅 6 条 API 权限
--   2) superAdmin 缺少大量 API/菜单授权（如 /storePartner/page）
-- 用法：
--   mysql -h47.97.107.206 -P8868 -uql-cloud-ent -p ql-cloud-ent < this_file
-- 日期：2026-07-06
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @CU = CONVERT('1543837863788879871' USING utf8mb4) COLLATE utf8mb4_general_ci;
SET @SUPER_ROLE = CONVERT('1570687866138206208' USING utf8mb4) COLLATE utf8mb4_general_ci;
SET @SUPER_USER = CONVERT('1543837863788879871' USING utf8mb4) COLLATE utf8mb4_general_ci;
SET @ADMIN_USER = CONVERT('2073314302249504769' USING utf8mb4) COLLATE utf8mb4_general_ci;
SET @CATEGORY_RES = CONVERT('SYS_ROLE_HAS_RESOURCE' USING utf8mb4) COLLATE utf8mb4_general_ci;
SET @CATEGORY_PERM = CONVERT('SYS_ROLE_HAS_PERMISSION' USING utf8mb4) COLLATE utf8mb4_general_ci;

-- -------------------- 1. admin 账号改绑 superAdmin 角色 --------------------
DELETE FROM `SYS_RELATION`
WHERE `OBJECT_ID` = @ADMIN_USER AND `CATEGORY` = 'SYS_USER_HAS_ROLE';

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067060100000000001', '-1', @ADMIN_USER, @SUPER_ROLE, 'SYS_USER_HAS_ROLE', NULL
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_USER` WHERE `ID` = @ADMIN_USER)
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @ADMIN_USER AND `TARGET_ID` = @SUPER_ROLE AND `CATEGORY` = 'SYS_USER_HAS_ROLE'
  );

-- -------------------- 2. superAdmin：重建全部菜单资源授权（含按钮） --------------------
DELETE FROM `SYS_RELATION`
WHERE `OBJECT_ID` = @SUPER_ROLE AND `CATEGORY` = @CATEGORY_RES;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT
  CONCAT('20670602', LPAD(ROW_NUMBER() OVER (ORDER BY m.`ID`), 12, '0')),
  '-1',
  @SUPER_ROLE,
  m.`ID`,
  @CATEGORY_RES,
  JSON_OBJECT(
    'menuId', m.`ID`,
    'buttonInfo', IFNULL((
      SELECT JSON_ARRAYAGG(b.`ID`)
      FROM `SYS_RESOURCE` b
      WHERE b.`PARENT_ID` = m.`ID`
        AND b.`CATEGORY` = 'BUTTON'
        AND b.`DELETE_FLAG` = 'NOT_DELETE'
    ), JSON_ARRAY())
  )
FROM `SYS_RESOURCE` m
WHERE m.`CATEGORY` = 'MENU'
  AND m.`DELETE_FLAG` = 'NOT_DELETE';

-- -------------------- 3. superAdmin：补全全部已知 API 权限（SCOPE_ALL） --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT
  CONCAT('20670603', LPAD(ROW_NUMBER() OVER (ORDER BY api.`TARGET_ID`), 12, '0')),
  '-1',
  @SUPER_ROLE,
  api.`TARGET_ID`,
  @CATEGORY_PERM,
  JSON_OBJECT('apiUrl', api.`TARGET_ID`, 'scopeCategory', 'SCOPE_ALL', 'scopeDefineOrgIdList', JSON_ARRAY())
FROM (
  SELECT DISTINCT `TARGET_ID`
  FROM `SYS_RELATION`
  WHERE `CATEGORY` = @CATEGORY_PERM
    AND `TARGET_ID` LIKE '/%'
) api
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION` r
  WHERE r.`OBJECT_ID` = @SUPER_ROLE
    AND r.`TARGET_ID` = api.`TARGET_ID`
    AND r.`CATEGORY` = @CATEGORY_PERM
);

-- 门店合作 / 店铺装修等关键 API（防止历史脚本未写入 sys_relation）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('20670604', LPAD(ROW_NUMBER() OVER (ORDER BY t.api_url), 12, '0')), '-1', @SUPER_ROLE, t.api_url, @CATEGORY_PERM,
       JSON_OBJECT('apiUrl', t.api_url, 'scopeCategory', 'SCOPE_ALL', 'scopeDefineOrgIdList', JSON_ARRAY())
FROM (
  SELECT CONVERT('/storePartner/page' USING utf8mb4) COLLATE utf8mb4_general_ci AS api_url UNION ALL
  SELECT CONVERT('/storePartner/create' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/storePartner/freeze' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/storePartner/close' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/shop/diy/page' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/shop/diy/detail' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/shop/diy/save' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/shop/diy/delete' USING utf8mb4) COLLATE utf8mb4_general_ci UNION ALL
  SELECT CONVERT('/shop/diy/setHome' USING utf8mb4) COLLATE utf8mb4_general_ci
) t
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION` r
  WHERE r.`OBJECT_ID` = @SUPER_ROLE AND r.`TARGET_ID` = t.api_url AND r.`CATEGORY` = @CATEGORY_PERM
);

-- -------------------- 4. 校验 --------------------
SELECT u.`ACCOUNT`, ro.`CODE` AS role_code, ro.`NAME` AS role_name
FROM `SYS_USER` u
JOIN `SYS_RELATION` r ON r.`OBJECT_ID` = u.`ID` AND r.`CATEGORY` = 'SYS_USER_HAS_ROLE'
JOIN `SYS_ROLE` ro ON ro.`ID` = r.`TARGET_ID`
WHERE u.`ACCOUNT` IN ('admin', 'superAdmin');

SELECT
  (SELECT COUNT(*) FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `CATEGORY` = @CATEGORY_RES) AS menu_grant_cnt,
  (SELECT COUNT(*) FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `CATEGORY` = @CATEGORY_PERM) AS api_grant_cnt,
  (SELECT COUNT(*) FROM `SYS_RELATION` WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/storePartner/page' AND `CATEGORY` = @CATEGORY_PERM) AS store_partner_perm;
