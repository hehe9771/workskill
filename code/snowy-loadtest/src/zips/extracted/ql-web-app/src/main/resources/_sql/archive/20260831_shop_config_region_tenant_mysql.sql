-- ============================================================
-- 省市区测试数据补 tenant_id
-- 日期：2026-08-31
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260831_shop_config_region_tenant_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `shop_config_region`
SET `tenant_id` = '-1'
WHERE `tenant_id` IS NULL OR `tenant_id` = '';
