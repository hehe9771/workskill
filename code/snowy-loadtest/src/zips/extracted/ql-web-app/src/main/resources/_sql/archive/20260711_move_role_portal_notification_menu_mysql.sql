-- ============================================================
-- 通知管理：从招商中心移至商城 > 内容管理 > 文章列表下方
-- 日期：2026-07-11
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260711_move_role_portal_notification_menu_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE`
SET `PARENT_ID` = '2067210100000000006',
    `TITLE` = '通知管理',
    `MODULE` = '2063985852143710210',
    `SORT_CODE` = 25,
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = '1543837863788879871'
WHERE `ID` = '2067110300000000021';
