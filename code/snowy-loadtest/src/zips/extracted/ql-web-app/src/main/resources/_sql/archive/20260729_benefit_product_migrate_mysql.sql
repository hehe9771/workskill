-- ============================================================
-- 商品旧权益字段迁移：shop_product grant_*/gift_* → ITEM + PRODUCT 绑定
-- 规格：2026-07-29-benefit-catalog-design.md §1.5 / Task 10
-- 日期：2026-07-29
--
-- 说明：
--   对每个 delete_flag=NOT_DELETE 且含旧字段的商品：
--     1. grant_role_type_id + grant_role_level_id → GIFT_IDENTITY 单项
--        mode：服务商类型(2067200100000000006 且非站长层级) → SERVICER_DRAFT，其余 ACTIVE
--     2. gift_promoter_quota>0 → QUOTA_PROMOTER 单项
--     3. gift_station_quota>0  → QUOTA_STATION 单项
--     4. 各单项各自 PRODUCT 绑定，trigger=PAY_SUCCESS（对齐旧支付发放）
--   固定 ID 前缀 20672931*（末 11 位取自 product.id），可重复执行。
--
-- 前置：先执行 20260729_benefit_catalog_mysql.sql 建表。
-- 执行：mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_benefit_product_migrate_mysql.sql
-- ============================================================
-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

-- ---------- 迁移前统计 ----------
SELECT 'SOURCE products with grant_role' AS step, COUNT(*) AS cnt
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`grant_role_type_id`, '') <> ''
  AND IFNULL(p.`grant_role_level_id`, '') <> '';

SELECT 'SOURCE products with gift_promoter_quota>0' AS step, COUNT(*) AS cnt
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_promoter_quota`, 0) > 0;

SELECT 'SOURCE products with gift_station_quota>0' AS step, COUNT(*) AS cnt
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_station_quota`, 0) > 0;

-- ---------- 1. GIFT_IDENTITY 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729311', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-赠身份-', p.`id`) AS name,
    'GIFT_IDENTITY' AS benefit_type,
    CONCAT(
        '{"roleTypeId":"', p.`grant_role_type_id`,
        '","roleLevelId":"', p.`grant_role_level_id`,
        '","mode":"',
        CASE
            WHEN p.`grant_role_type_id` = '2067200100000000006'
                 AND IFNULL(p.`grant_role_level_id`, '') <> '2067200200000000010'
            THEN 'SERVICER_DRAFT'
            ELSE 'ACTIVE'
        END,
        '"}'
    ) AS params,
    'YES' AS enabled,
    CONCAT('自 shop_product.id=', p.`id`, ' grant_role_* 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`grant_role_type_id`, '') <> ''
  AND IFNULL(p.`grant_role_level_id`, '') <> ''
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729311', RIGHT(p.`id`, 11))
  );

-- ---------- 2. QUOTA_PROMOTER 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729312', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-盟主名额-商品-', p.`id`) AS name,
    'QUOTA_PROMOTER' AS benefit_type,
    CONCAT('{"quota":', IFNULL(p.`gift_promoter_quota`, 0), '}') AS params,
    'YES' AS enabled,
    CONCAT('自 shop_product.id=', p.`id`, ' gift_promoter_quota 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_promoter_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729312', RIGHT(p.`id`, 11))
  );

-- ---------- 3. QUOTA_STATION 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729313', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-配送站名额-商品-', p.`id`) AS name,
    'QUOTA_STATION' AS benefit_type,
    CONCAT('{"quota":', IFNULL(p.`gift_station_quota`, 0), '}') AS params,
    'YES' AS enabled,
    CONCAT('自 shop_product.id=', p.`id`, ' gift_station_quota 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_station_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729313', RIGHT(p.`id`, 11))
  );

-- ---------- 4a. PRODUCT 绑定 — GIFT_IDENTITY / PAY_SUCCESS ----------
INSERT INTO `biz_benefit_binding`
    (`id`, `tenant_id`, `subject_type`, `subject_id`, `target_type`, `target_id`,
     `trigger_event`, `condition_json`, `sort_code`, `enabled`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729314', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    'PRODUCT' AS subject_type,
    p.`id` AS subject_id,
    'ITEM' AS target_type,
    CONCAT('206729311', RIGHT(p.`id`, 11)) AS target_id,
    'PAY_SUCCESS' AS trigger_event,
    NULL AS condition_json,
    1 AS sort_code,
    'YES' AS enabled,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`grant_role_type_id`, '') <> ''
  AND IFNULL(p.`grant_role_level_id`, '') <> ''
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`id` = CONCAT('206729314', RIGHT(p.`id`, 11))
  )
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`subject_type` = 'PRODUCT'
        AND b.`subject_id` = p.`id`
        AND b.`target_type` = 'ITEM'
        AND b.`target_id` = CONCAT('206729311', RIGHT(p.`id`, 11))
        AND b.`trigger_event` = 'PAY_SUCCESS'
        AND b.`delete_flag` = 'NOT_DELETE'
  );

-- ---------- 4b. PRODUCT 绑定 — QUOTA_PROMOTER / PAY_SUCCESS ----------
INSERT INTO `biz_benefit_binding`
    (`id`, `tenant_id`, `subject_type`, `subject_id`, `target_type`, `target_id`,
     `trigger_event`, `condition_json`, `sort_code`, `enabled`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729315', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    'PRODUCT' AS subject_type,
    p.`id` AS subject_id,
    'ITEM' AS target_type,
    CONCAT('206729312', RIGHT(p.`id`, 11)) AS target_id,
    'PAY_SUCCESS' AS trigger_event,
    NULL AS condition_json,
    2 AS sort_code,
    'YES' AS enabled,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_promoter_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`id` = CONCAT('206729315', RIGHT(p.`id`, 11))
  )
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`subject_type` = 'PRODUCT'
        AND b.`subject_id` = p.`id`
        AND b.`target_type` = 'ITEM'
        AND b.`target_id` = CONCAT('206729312', RIGHT(p.`id`, 11))
        AND b.`trigger_event` = 'PAY_SUCCESS'
        AND b.`delete_flag` = 'NOT_DELETE'
  );

-- ---------- 4c. PRODUCT 绑定 — QUOTA_STATION / PAY_SUCCESS ----------
INSERT INTO `biz_benefit_binding`
    (`id`, `tenant_id`, `subject_type`, `subject_id`, `target_type`, `target_id`,
     `trigger_event`, `condition_json`, `sort_code`, `enabled`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729316', RIGHT(p.`id`, 11)) AS id,
    IFNULL(p.`tenant_id`, '-1') AS tenant_id,
    'PRODUCT' AS subject_type,
    p.`id` AS subject_id,
    'ITEM' AS target_type,
    CONCAT('206729313', RIGHT(p.`id`, 11)) AS target_id,
    'PAY_SUCCESS' AS trigger_event,
    NULL AS condition_json,
    3 AS sort_code,
    'YES' AS enabled,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `shop_product` p
WHERE IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND IFNULL(p.`gift_station_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`id` = CONCAT('206729316', RIGHT(p.`id`, 11))
  )
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`subject_type` = 'PRODUCT'
        AND b.`subject_id` = p.`id`
        AND b.`target_type` = 'ITEM'
        AND b.`target_id` = CONCAT('206729313', RIGHT(p.`id`, 11))
        AND b.`trigger_event` = 'PAY_SUCCESS'
        AND b.`delete_flag` = 'NOT_DELETE'
  );

-- ---------- 迁移后统计 ----------
SELECT 'MIGRATED gift items (206729311*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_item` WHERE `id` LIKE '206729311%';

SELECT 'MIGRATED promoter items (206729312*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_item` WHERE `id` LIKE '206729312%';

SELECT 'MIGRATED station items (206729313*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_item` WHERE `id` LIKE '206729313%';

SELECT 'MIGRATED PRODUCT bindings (206729314/315/316*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_binding`
WHERE `id` LIKE '206729314%' OR `id` LIKE '206729315%' OR `id` LIKE '206729316%';
