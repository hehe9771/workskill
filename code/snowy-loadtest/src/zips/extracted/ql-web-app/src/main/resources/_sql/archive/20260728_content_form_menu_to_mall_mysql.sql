-- ============================================================
-- 隐藏表单菜单：文章/视频表单并入商城·内容中心（修复侧栏归属）
-- 前置：20260711_mall_module_merge_phase2_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @MALL_MODULE = '2063985852143710210';
SET @CONTENT_CATALOG = '2067210100000000006';

-- 添加文章 / 添加内容：挂到商城 · 内容中心
UPDATE `SYS_RESOURCE` SET
    `MODULE` = @MALL_MODULE,
    `PARENT_ID` = @CONTENT_CATALOG,
    `UPDATE_TIME` = NOW()
WHERE `ID` IN ('2067060100000000130', '2067060400000000130')
  AND `DELETE_FLAG` = 'NOT_DELETE';
