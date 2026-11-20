-- 角色申请资料回填个人/企业认证（幂等：已 approved 不降级）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 企业：先按申请时间、id 确定最新一条 company 申请，再检查资料完整性
UPDATE `CLIENT_USER_EXT` e
INNER JOIN (
  SELECT latest.user_id, latest.apply_company_name, latest.apply_company_code,
         latest.apply_license_image, latest.status, latest.audit_remark,
         COALESCE(latest.update_time, latest.create_time) AS apply_time
  FROM (
    SELECT r.*,
           ROW_NUMBER() OVER (
             PARTITION BY r.user_id
             ORDER BY COALESCE(r.update_time, r.create_time) DESC, r.id DESC
           ) AS row_num
    FROM `biz_role` r
    WHERE r.apply_type = 'company'
      AND IFNULL(r.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
  ) latest
  WHERE latest.row_num = 1
    AND latest.apply_type = 'company'
    AND IFNULL(latest.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
    AND IFNULL(latest.apply_company_name, '') <> ''
    AND IFNULL(latest.apply_company_code, '') <> ''
) s ON s.user_id = e.USER_ID
SET e.ENTERPRISE_JSON = JSON_OBJECT(
  'status', CASE s.status
    WHEN 'pending' THEN 'pending'
    WHEN 'auditing' THEN 'pending'
    WHEN 'approved' THEN 'approved'
    WHEN 'pending_payment' THEN 'approved'
    WHEN 'active' THEN 'approved'
    WHEN 'rejected' THEN 'rejected'
    ELSE NULL END,
  'companyName', s.apply_company_name,
  'creditCode', s.apply_company_code,
  'licenseUrl', s.apply_license_image,
  'rejectReason', IF(s.status = 'rejected', s.audit_remark, NULL),
  'submitTime', DATE_FORMAT(s.apply_time, '%Y-%m-%d %H:%i:%s')
)
WHERE CASE s.status
    WHEN 'pending' THEN 'pending'
    WHEN 'auditing' THEN 'pending'
    WHEN 'approved' THEN 'approved'
    WHEN 'pending_payment' THEN 'approved'
    WHEN 'active' THEN 'approved'
    WHEN 'rejected' THEN 'rejected'
    ELSE NULL END IS NOT NULL
  AND IFNULL(JSON_UNQUOTE(JSON_EXTRACT(e.ENTERPRISE_JSON, '$.status')), '') <> 'approved';

-- 个人：先按申请时间、id 确定最新一条 personal 申请，再检查姓名和身份证完整性
-- ID_CARD_NUMBER 使用 CommonSm4CbcTypeHandler，无法在此 SQL 中安全加密，因此不写入该字段。
UPDATE `CLIENT_USER` u
INNER JOIN `CLIENT_USER_EXT` e
  ON e.USER_ID = u.ID
 AND IFNULL(e.REALNAME_STATUS, '') <> 'approved'
INNER JOIN (
  SELECT latest.user_id, latest.apply_id_card, latest.status,
         COALESCE(NULLIF(latest.user_name, ''), latest.apply_legal_person) AS real_name
  FROM (
    SELECT r.*,
           ROW_NUMBER() OVER (
             PARTITION BY r.user_id
             ORDER BY COALESCE(r.update_time, r.create_time) DESC, r.id DESC
           ) AS row_num
    FROM `biz_role` r
    WHERE r.apply_type = 'personal'
      AND IFNULL(r.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
  ) latest
  WHERE latest.row_num = 1
    AND latest.apply_type = 'personal'
    AND IFNULL(latest.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
    AND IFNULL(COALESCE(NULLIF(latest.user_name, ''), latest.apply_legal_person), '') <> ''
    AND IFNULL(latest.apply_id_card, '') <> ''
) s ON s.user_id = u.ID
SET u.NAME = s.real_name,
    u.ID_CARD_TYPE = '身份证'
WHERE IFNULL(u.DELETE_FLAG, 'NOT_DELETE') = 'NOT_DELETE'
  AND CASE s.status
    WHEN 'pending' THEN 'pending'
    WHEN 'auditing' THEN 'pending'
    WHEN 'approved' THEN 'approved'
    WHEN 'pending_payment' THEN 'approved'
    WHEN 'active' THEN 'approved'
    WHEN 'rejected' THEN 'rejected'
    ELSE NULL END IS NOT NULL;

UPDATE `CLIENT_USER_EXT` e
INNER JOIN (
  SELECT latest.user_id, latest.apply_id_card_image, latest.status, latest.audit_remark,
         COALESCE(latest.update_time, latest.create_time) AS apply_time
  FROM (
    SELECT r.*,
           ROW_NUMBER() OVER (
             PARTITION BY r.user_id
             ORDER BY COALESCE(r.update_time, r.create_time) DESC, r.id DESC
           ) AS row_num
    FROM `biz_role` r
    WHERE r.apply_type = 'personal'
      AND IFNULL(r.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
  ) latest
  WHERE latest.row_num = 1
    AND latest.apply_type = 'personal'
    AND IFNULL(latest.delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
    AND IFNULL(COALESCE(NULLIF(latest.user_name, ''), latest.apply_legal_person), '') <> ''
    AND IFNULL(latest.apply_id_card, '') <> ''
) s ON s.user_id = e.USER_ID
SET e.REALNAME_STATUS = CASE s.status
      WHEN 'pending' THEN 'pending'
      WHEN 'auditing' THEN 'pending'
      WHEN 'approved' THEN 'approved'
      WHEN 'pending_payment' THEN 'approved'
      WHEN 'active' THEN 'approved'
      WHEN 'rejected' THEN 'rejected'
      ELSE e.REALNAME_STATUS END,
    e.ID_CARD_FRONT_URL = IFNULL(s.apply_id_card_image, e.ID_CARD_FRONT_URL),
    e.ID_CARD_BACK_URL = IFNULL(s.apply_id_card_image, e.ID_CARD_BACK_URL),
    e.REALNAME_REJECT_REASON = IF(s.status = 'rejected', s.audit_remark, NULL),
    e.REALNAME_SUBMIT_TIME = IFNULL(e.REALNAME_SUBMIT_TIME, s.apply_time)
WHERE CASE s.status
    WHEN 'pending' THEN 'pending'
    WHEN 'auditing' THEN 'pending'
    WHEN 'approved' THEN 'approved'
    WHEN 'pending_payment' THEN 'approved'
    WHEN 'active' THEN 'approved'
    WHEN 'rejected' THEN 'rejected'
    ELSE NULL END IS NOT NULL
  AND IFNULL(e.REALNAME_STATUS, '') <> 'approved';
