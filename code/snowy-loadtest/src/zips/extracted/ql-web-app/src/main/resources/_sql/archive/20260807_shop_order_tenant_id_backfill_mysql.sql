-- ============================================================
-- 回填 shop_order.tenant_id，修复盟主配送单列表因租户拦截查不到
-- 根因：TenantLine 给 inSql(shop_order) 追加 tenant_id='-1'，NULL 行被排除
-- 日期：2026-08-07
-- 目标库：ql-cloud-ent
-- ============================================================
SET NAMES utf8mb4;

UPDATE `shop_order`
SET `tenant_id` = '-1'
WHERE `tenant_id` IS NULL
   OR `tenant_id` = '';

SELECT COUNT(*) AS remain_null_tenant
FROM `shop_order`
WHERE `tenant_id` IS NULL
   OR `tenant_id` = '';
