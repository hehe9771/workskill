-- ============================================================
-- 实物券菜单：从商城一级移至「商品管理」目录，排在「商品评论」后
-- 日期：2026-07-28
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260728_move_physicalcoupon_under_product_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 评论固定为 30，实物券紧随其后为 35（SKU 仍为 99，靠后）
UPDATE `SYS_RESOURCE`
SET `SORT_CODE` = 30,
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = '1543837863788879871'
WHERE `ID` COLLATE utf8mb4_general_ci = '2066521503403970562'
  AND `DELETE_FLAG` = 'NOT_DELETE';

UPDATE `SYS_RESOURCE`
SET `PARENT_ID` = '2065821373184937986',
    `SORT_CODE` = 35,
    `MODULE` = '2063985852143710210',
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = '1543837863788879871'
WHERE `ID` COLLATE utf8mb4_general_ci = '2067232300000000100'
  AND `DELETE_FLAG` = 'NOT_DELETE';
