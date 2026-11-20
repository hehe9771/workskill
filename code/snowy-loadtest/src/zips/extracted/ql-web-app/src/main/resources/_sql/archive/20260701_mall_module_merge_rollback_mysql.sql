-- ============================================================
-- 商城模块合并回滚：从 backup_mall_merge_* 快照恢复
-- 需先执行过 20260701_mall_module_merge_backup_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 删除合并后新增的目录与授权
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067210100000000099','2067210100000000010','2067210100000000011');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067210100000000002','2067210100000000003');

-- 恢复资源
UPDATE `SYS_RESOURCE` r
INNER JOIN `backup_mall_merge_sys_resource` b ON r.`ID` = b.`ID`
SET
    r.`TENANT_ID` = b.`TENANT_ID`,
    r.`PARENT_ID` = b.`PARENT_ID`,
    r.`TITLE` = b.`TITLE`,
    r.`NAME` = b.`NAME`,
    r.`CODE` = b.`CODE`,
    r.`CATEGORY` = b.`CATEGORY`,
    r.`MODULE` = b.`MODULE`,
    r.`MENU_TYPE` = b.`MENU_TYPE`,
    r.`PATH` = b.`PATH`,
    r.`COMPONENT` = b.`COMPONENT`,
    r.`ICON` = b.`ICON`,
    r.`COLOR` = b.`COLOR`,
    r.`VISIBLE` = b.`VISIBLE`,
    r.`DISPLAY_LAYOUT` = b.`DISPLAY_LAYOUT`,
    r.`KEEP_LIVE` = b.`KEEP_LIVE`,
    r.`SORT_CODE` = b.`SORT_CODE`,
    r.`DELETE_FLAG` = b.`DELETE_FLAG`,
    r.`UPDATE_TIME` = NOW();

-- 恢复角色菜单关系
DELETE rel FROM `SYS_RELATION` rel
INNER JOIN `backup_mall_merge_sys_relation` b ON rel.`ID` = b.`ID`;

INSERT INTO `SYS_RELATION`
SELECT * FROM `backup_mall_merge_sys_relation`;
