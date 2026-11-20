-- ============================================================
-- 商城模块合并 Phase2 前备份：快递(原配送) + 供应商 + 内容
-- 回滚见 20260711_mall_module_merge_phase2_rollback_mysql.sql
-- 日期：2026-07-11
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS `backup_mall_merge_p2_sys_resource`;
DROP TABLE IF EXISTS `backup_mall_merge_p2_sys_relation`;

CREATE TABLE `backup_mall_merge_p2_sys_resource` AS
SELECT r.*
FROM `SYS_RESOURCE` r
WHERE r.`DELETE_FLAG` = 'NOT_DELETE'
  AND (
    r.`ID` IN (
        '2063985852143710210',
        '2067100100000000001', '2067140100000000001', '2067060100000000001',
        '2067210100000000002', '2067210100000000003'
    )
    OR r.`MODULE` IN (
        '2063985852143710210',
        '2067100100000000001', '2067140100000000001', '2067060100000000001'
    )
    OR r.`ID` IN (
        '2067100100000000002', '2067100100000000003', '2067100100000000004',
        '2067100100000000005', '2067100100000000006', '2067100100000000100',
        '2067140100000000002', '2067140100000000003',
        '2067060100000000002', '2067060100000000003', '2067060100000000004',
        '2067060100000000005', '2067060100000000006'
    )
  );

CREATE TABLE `backup_mall_merge_p2_sys_relation` AS
SELECT rel.*
FROM `SYS_RELATION` rel
WHERE rel.`CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND rel.`TARGET_ID` IN (SELECT `ID` FROM `backup_mall_merge_p2_sys_resource`);
