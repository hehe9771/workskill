-- 修复 superAdmin 角色权限：授予所有菜单及其按钮权限
-- 日期: 2026-07-04
--
-- 【重要】旧版脚本误用 DELETE_FLAG='DELETE_FLAG_FALSE'（正确值为 NOT_DELETE），
-- 会先清空 superAdmin 资源授权再插入 0 行，导致超管按钮权限丢失。
--
-- 请改执行：
--   20260704_admin_console_menu_permission_mysql.sql
--
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260704_admin_console_menu_permission_mysql.sql

SELECT '请执行 20260704_admin_console_menu_permission_mysql.sql' AS notice;
