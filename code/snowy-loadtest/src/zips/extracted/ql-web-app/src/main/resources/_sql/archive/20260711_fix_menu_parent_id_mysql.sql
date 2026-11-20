-- ============================================================
-- 修复菜单 PARENT_ID：模块下顶级菜单应挂 parentId=0，而非模块 ID
-- 问题：/sys/menu/tree?module=xxx 以 parentId=0 建树，parent 指向 MODULE 的菜单无法显示
-- 日期：2026-07-11
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260711_fix_menu_parent_id_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE` m
INNER JOIN `SYS_RESOURCE` parent_mod ON parent_mod.`ID` = m.`PARENT_ID` AND parent_mod.`CATEGORY` = 'MODULE'
SET m.`PARENT_ID` = '0',
    m.`UPDATE_TIME` = NOW(),
    m.`UPDATE_USER` = '1543837863788879871'
WHERE m.`CATEGORY` = 'MENU'
  AND m.`DELETE_FLAG` = 'NOT_DELETE';
