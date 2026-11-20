-- ============================================================
-- 商城模块合并前备份：SYS_RESOURCE + SYS_RELATION 快照表
-- 回滚见 20260701_mall_module_merge_rollback_mysql.sql
-- 日期：2026-07-01
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS `backup_mall_merge_sys_resource`;
DROP TABLE IF EXISTS `backup_mall_merge_sys_relation`;

CREATE TABLE `backup_mall_merge_sys_resource` AS
SELECT r.*
FROM `SYS_RESOURCE` r
WHERE r.`DELETE_FLAG` = 'NOT_DELETE'
  AND (
    r.`ID` IN ('2063985852143710210', '2067080100000000001', '2067090100000000001')
    OR r.`MODULE` IN ('2063985852143710210', '2067080100000000001', '2067090100000000001')
    OR r.`PARENT_ID` IN (
        SELECT `ID` FROM (
            SELECT `ID` FROM `SYS_RESOURCE`
            WHERE `DELETE_FLAG` = 'NOT_DELETE'
              AND (
                `MODULE` IN ('2063985852143710210', '2067080100000000001', '2067090100000000001')
                OR `ID` IN ('2065821373184937986', '2066520476185366530')
              )
        ) t
    )
  );

CREATE TABLE `backup_mall_merge_sys_relation` AS
SELECT rel.*
FROM `SYS_RELATION` rel
WHERE rel.`CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND rel.`TARGET_ID` IN (SELECT `ID` FROM `backup_mall_merge_sys_resource`);
