-- 用户推广分析接口权限 + 超管授权(存档,计划由 ql-admin-web/scripts/apply-user-promotion-permission.mjs 直连远程库执行)
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260819_operations_user_promotion_permission_mysql.sql

USE `ql-cloud-ent`;
SET @SUPER = '1570687866138206208';

-- 用户推广分析 4 接口权限(幂等,已存在则跳过)
INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT '2068181800000000503','-1',@SUPER,'/operations/userPromotion/profile','SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/operations/userPromotion/profile","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE BINARY `OBJECT_ID` = @SUPER AND BINARY `TARGET_ID` = '/operations/userPromotion/profile'
  AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT '2068181800000000504','-1',@SUPER,'/operations/userPromotion/summary','SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/operations/userPromotion/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE BINARY `OBJECT_ID` = @SUPER AND BINARY `TARGET_ID` = '/operations/userPromotion/summary'
  AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT '2068181800000000505','-1',@SUPER,'/operations/userPromotion/structure','SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/operations/userPromotion/structure","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE BINARY `OBJECT_ID` = @SUPER AND BINARY `TARGET_ID` = '/operations/userPromotion/structure'
  AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT '2068181800000000506','-1',@SUPER,'/operations/userPromotion/trend','SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/operations/userPromotion/trend","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE BINARY `OBJECT_ID` = @SUPER AND BINARY `TARGET_ID` = '/operations/userPromotion/trend'
  AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
