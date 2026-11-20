-- ============================================================
-- 实物券模板直绑迁移：product_id + issue_qty → PHYSICAL_COUPON ITEM + PRODUCT 绑定
-- 规格：2026-07-29-benefit-catalog-design.md §3.6 / Task 11
-- 日期：2026-07-29
--
-- 说明：
--   对每个 delete_flag=NOT_DELETE 且 product_id 非空、issue_qty>0 的模板：
--     1. 生成 PHYSICAL_COUPON 单项（params: templateId + quantity + multiplyByLineQty=true）
--     2. 生成 PRODUCT / PAY_SUCCESS 绑定到该商品
--   固定 ID 前缀 20672933*（末 11 位取自 template.id），可重复执行。
--
-- 前置：先执行 20260729_benefit_catalog_mysql.sql 建表。
-- 执行：mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_physical_coupon_benefit_migrate_mysql.sql
-- ============================================================
-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

-- ---------- 迁移前统计 ----------
SELECT 'SOURCE templates with product_id + issue_qty>0' AS step, COUNT(*) AS cnt
FROM `shop_physical_coupon_template` t
WHERE IFNULL(t.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(t.`product_id`, '') <> ''
  AND IFNULL(t.`issue_qty`, 0) > 0;

-- ---------- 1. PHYSICAL_COUPON 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729331', RIGHT(t.`id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-实物券-', IFNULL(t.`coupon_name`, t.`id`)) AS name,
    'PHYSICAL_COUPON' AS benefit_type,
    CONCAT(
        '{"physicalCouponTemplateId":"', t.`id`,
        '","quantity":', IFNULL(t.`issue_qty`, 0),
        ',"multiplyByLineQty":true}'
    ) AS params,
    'YES' AS enabled,
    CONCAT('自 shop_physical_coupon_template.id=', t.`id`, ' product_id/issue_qty 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_physical_coupon_template` t
WHERE IFNULL(t.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(t.`product_id`, '') <> ''
  AND IFNULL(t.`issue_qty`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729331', RIGHT(t.`id`, 11))
  );

-- ---------- 2. PRODUCT 绑定 — PHYSICAL_COUPON / PAY_SUCCESS ----------
INSERT INTO `biz_benefit_binding`
    (`id`, `tenant_id`, `subject_type`, `subject_id`, `target_type`, `target_id`,
     `trigger_event`, `condition_json`, `sort_code`, `enabled`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729332', RIGHT(t.`id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    'PRODUCT' AS subject_type,
    t.`product_id` AS subject_id,
    'ITEM' AS target_type,
    CONCAT('206729331', RIGHT(t.`id`, 11)) AS target_id,
    'PAY_SUCCESS' AS trigger_event,
    NULL AS condition_json,
    40 AS sort_code,
    'YES' AS enabled,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_physical_coupon_template` t
WHERE IFNULL(t.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(t.`product_id`, '') <> ''
  AND IFNULL(t.`issue_qty`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`id` = CONCAT('206729332', RIGHT(t.`id`, 11))
  )
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`subject_type` = 'PRODUCT'
        AND b.`subject_id` = t.`product_id`
        AND b.`target_type` = 'ITEM'
        AND b.`target_id` = CONCAT('206729331', RIGHT(t.`id`, 11))
        AND b.`trigger_event` = 'PAY_SUCCESS'
        AND b.`delete_flag` = 'NOT_DELETE'
  );

-- ---------- 迁移后统计 ----------
SELECT 'RESULT PHYSICAL_COUPON items (migrate prefix)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_item`
WHERE `id` LIKE '206729331%'
  AND `benefit_type` = 'PHYSICAL_COUPON'
  AND IFNULL(`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE';

SELECT 'RESULT PRODUCT bindings for physical coupon' AS step, COUNT(*) AS cnt
FROM `biz_benefit_binding`
WHERE `id` LIKE '206729332%'
  AND IFNULL(`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE';
