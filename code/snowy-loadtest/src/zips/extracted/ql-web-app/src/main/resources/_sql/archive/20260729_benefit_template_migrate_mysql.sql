-- ============================================================
-- 权益模板迁移：biz_benefit_template → ITEM + PACKAGE + ROLE_OPEN 绑定
-- 规格：2026-07-29-benefit-catalog-design.md §3.6
-- 日期：2026-07-29
--
-- 说明：
--   对每个 enabled=YES 且 delete_flag=NOT_DELETE 的旧模板：
--     1. promoter_quota>0 → QUOTA_PROMOTER 单项
--     2. station_quota>0  → QUOTA_STATION 单项
--     3. 套餐「迁移-{roleTypeId}-{roleLevelId}」含上述行
--     4. 绑定 ROLE_OPEN / subject_id=role_level_id / PACKAGE / ROLE_ACTIVATED
--   固定 ID 前缀 20672929*（末 11 位取自 role_level_id），可重复执行。
--   两名额均为 0 的模板跳过（无迁移内容）。
--
-- 前置：先执行 20260729_benefit_catalog_mysql.sql 建表。
-- 执行：mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_benefit_template_migrate_mysql.sql
-- ============================================================
-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

-- ---------- 迁移前统计（手跑时可对照） ----------
SELECT 'SOURCE enabled templates (quota>0)' AS step,
       COUNT(*) AS cnt
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND (IFNULL(t.`promoter_quota`, 0) > 0 OR IFNULL(t.`station_quota`, 0) > 0);

-- ---------- 1. QUOTA_PROMOTER 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729291', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-盟主名额-', t.`role_level_id`) AS name,
    'QUOTA_PROMOTER' AS benefit_type,
    CONCAT('{"quota":', IFNULL(t.`promoter_quota`, 0), '}') AS params,
    'YES' AS enabled,
    CONCAT('自 biz_benefit_template.id=', t.`id`, ' 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND IFNULL(t.`promoter_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729291', RIGHT(t.`role_level_id`, 11))
  );

-- ---------- 2. QUOTA_STATION 单项 ----------
INSERT INTO `biz_benefit_item`
    (`id`, `tenant_id`, `name`, `benefit_type`, `params`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729292', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-配送站名额-', t.`role_level_id`) AS name,
    'QUOTA_STATION' AS benefit_type,
    CONCAT('{"quota":', IFNULL(t.`station_quota`, 0), '}') AS params,
    'YES' AS enabled,
    CONCAT('自 biz_benefit_template.id=', t.`id`, ' 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND IFNULL(t.`station_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_item` i
      WHERE i.`id` = CONCAT('206729292', RIGHT(t.`role_level_id`, 11))
  );

-- ---------- 3. 权益套餐 ----------
INSERT INTO `biz_benefit_package`
    (`id`, `tenant_id`, `name`, `enabled`, `remark`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729293', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('迁移-', t.`role_type_id`, '-', t.`role_level_id`) AS name,
    'YES' AS enabled,
    CONCAT('自 biz_benefit_template.id=', t.`id`, ' 迁移') AS remark,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND (IFNULL(t.`promoter_quota`, 0) > 0 OR IFNULL(t.`station_quota`, 0) > 0)
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_package` p
      WHERE p.`id` = CONCAT('206729293', RIGHT(t.`role_level_id`, 11))
  );

-- ---------- 4a. 套餐行 — 盟主名额 ----------
INSERT INTO `biz_benefit_package_line`
    (`id`, `tenant_id`, `package_id`, `item_id`, `qty_override`, `sort_code`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729294', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('206729293', RIGHT(t.`role_level_id`, 11)) AS package_id,
    CONCAT('206729291', RIGHT(t.`role_level_id`, 11)) AS item_id,
    NULL AS qty_override,
    1 AS sort_code,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND IFNULL(t.`promoter_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_package_line` l
      WHERE l.`id` = CONCAT('206729294', RIGHT(t.`role_level_id`, 11))
  );

-- ---------- 4b. 套餐行 — 配送站名额 ----------
INSERT INTO `biz_benefit_package_line`
    (`id`, `tenant_id`, `package_id`, `item_id`, `qty_override`, `sort_code`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729295', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    CONCAT('206729293', RIGHT(t.`role_level_id`, 11)) AS package_id,
    CONCAT('206729292', RIGHT(t.`role_level_id`, 11)) AS item_id,
    NULL AS qty_override,
    2 AS sort_code,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND IFNULL(t.`station_quota`, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_package_line` l
      WHERE l.`id` = CONCAT('206729295', RIGHT(t.`role_level_id`, 11))
  );

-- ---------- 5. ROLE_OPEN 绑定 ----------
INSERT INTO `biz_benefit_binding`
    (`id`, `tenant_id`, `subject_type`, `subject_id`, `target_type`, `target_id`,
     `trigger_event`, `condition_json`, `sort_code`, `enabled`,
     `delete_flag`, `create_time`, `create_user`)
SELECT
    CONCAT('206729296', RIGHT(t.`role_level_id`, 11)) AS id,
    IFNULL(t.`tenant_id`, '-1') AS tenant_id,
    'ROLE_OPEN' AS subject_type,
    t.`role_level_id` AS subject_id,
    'PACKAGE' AS target_type,
    CONCAT('206729293', RIGHT(t.`role_level_id`, 11)) AS target_id,
    'ROLE_ACTIVATED' AS trigger_event,
    NULL AS condition_json,
    0 AS sort_code,
    'YES' AS enabled,
    'NOT_DELETE' AS delete_flag,
    NOW() AS create_time,
    'MIGRATE' AS create_user
FROM `biz_benefit_template` t
WHERE t.`enabled` = 'YES'
  AND t.`delete_flag` = 'NOT_DELETE'
  AND (IFNULL(t.`promoter_quota`, 0) > 0 OR IFNULL(t.`station_quota`, 0) > 0)
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`id` = CONCAT('206729296', RIGHT(t.`role_level_id`, 11))
  )
  AND NOT EXISTS (
      SELECT 1 FROM `biz_benefit_binding` b
      WHERE b.`subject_type` = 'ROLE_OPEN'
        AND b.`subject_id` = t.`role_level_id`
        AND b.`target_type` = 'PACKAGE'
        AND b.`target_id` = CONCAT('206729293', RIGHT(t.`role_level_id`, 11))
        AND b.`trigger_event` = 'ROLE_ACTIVATED'
        AND b.`delete_flag` = 'NOT_DELETE'
  );

-- ---------- 迁移后统计 ----------
SELECT 'MIGRATED items (206729291/292*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_item`
WHERE `id` LIKE '206729291%' OR `id` LIKE '206729292%';

SELECT 'MIGRATED packages (206729293*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_package`
WHERE `id` LIKE '206729293%';

SELECT 'MIGRATED package lines (206729294/295*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_package_line`
WHERE `id` LIKE '206729294%' OR `id` LIKE '206729295%';

SELECT 'MIGRATED ROLE_OPEN bindings (206729296*)' AS step, COUNT(*) AS cnt
FROM `biz_benefit_binding`
WHERE `id` LIKE '206729296%';
