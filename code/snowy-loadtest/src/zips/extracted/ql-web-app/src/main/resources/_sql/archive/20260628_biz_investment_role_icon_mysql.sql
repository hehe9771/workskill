-- 招商角色菜单图标补全（本地/生产均可重复执行）
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260628_biz_investment_role_icon_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `sys_resource`
SET `icon` = 'user-check-outlined', `update_time` = NOW()
WHERE `id` = '2067200000000000002'
  AND (`icon` IS NULL OR TRIM(`icon`) = '');

UPDATE `biz_role_type`
SET `icon` = CASE `type_code`
  WHEN 'shareholder' THEN 'crown'
  WHEN 'cofounder' THEN 'star'
  WHEN 'branch' THEN 'building-2'
  WHEN 'agent' THEN 'user-check'
  WHEN 'investment' THEN 'briefcase'
  WHEN 'mall' THEN 'shopping-cart'
  WHEN 'logistics' THEN 'truck'
  ELSE `icon`
END
WHERE (`icon` IS NULL OR TRIM(`icon`) = '')
  AND `type_code` IN ('shareholder','cofounder','branch','agent','investment','mall','logistics');
