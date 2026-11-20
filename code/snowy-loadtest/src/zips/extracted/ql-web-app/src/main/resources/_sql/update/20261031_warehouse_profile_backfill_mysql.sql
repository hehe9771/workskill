-- 仓储中心基本资料回填：联系人、电话、省市区从领取身份时的开通快照补齐。
-- 只补空白值，已有数据不覆盖；可重复执行。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `logistics_warehouse` w
JOIN `biz_role` r ON r.`id` = w.`role_id`
SET
    w.`contact_person` = COALESCE(
        NULLIF(TRIM(w.`contact_person`), ''),
        NULLIF(NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.`benefit_snapshot`, '$.contactPerson'))), ''), 'null')
    ),
    w.`contact_phone` = COALESCE(
        NULLIF(TRIM(w.`contact_phone`), ''),
        NULLIF(NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.`benefit_snapshot`, '$.contactPhone'))), ''), 'null')
    ),
    w.`province` = COALESCE(
        NULLIF(TRIM(w.`province`), ''),
        NULLIF(NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.`benefit_snapshot`, '$.province'))), ''), 'null')
    ),
    w.`city` = COALESCE(
        NULLIF(TRIM(w.`city`), ''),
        NULLIF(NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.`benefit_snapshot`, '$.city'))), ''), 'null')
    ),
    w.`district` = COALESCE(
        NULLIF(TRIM(w.`district`), ''),
        NULLIF(NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.`benefit_snapshot`, '$.district'))), ''), 'null')
    ),
    w.`update_time` = NOW()
WHERE w.`delete_flag` = 'NOT_DELETE'
  AND r.`delete_flag` = 'NOT_DELETE'
  AND r.`benefit_snapshot` IS NOT NULL
  AND JSON_VALID(r.`benefit_snapshot`)
  AND (
        w.`contact_person` IS NULL OR w.`contact_person` = ''
     OR w.`contact_phone` IS NULL OR w.`contact_phone` = ''
     OR w.`province` IS NULL OR w.`province` = ''
     OR w.`city` IS NULL OR w.`city` = ''
     OR w.`district` IS NULL OR w.`district` = ''
  );
