-- 20260721_biz_role_servicer_apply_mysql.sql
-- 服务商自助申请资料字段

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_type');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_type` varchar(20) NULL COMMENT ''申请类型 personal/company'' AFTER `remark`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_phone');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_phone` varchar(32) NULL COMMENT ''申请联系电话'' AFTER `apply_type`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_address');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_address` varchar(255) NULL COMMENT ''申请联系地址'' AFTER `apply_phone`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_id_card');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_id_card` varchar(32) NULL COMMENT ''身份证号'' AFTER `apply_address`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_id_card_image');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_id_card_image` varchar(512) NULL COMMENT ''身份证图片URL'' AFTER `apply_id_card`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_company_name');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_company_name` varchar(128) NULL COMMENT ''企业名称'' AFTER `apply_id_card_image`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_company_code');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_company_code` varchar(64) NULL COMMENT ''统一社会信用代码'' AFTER `apply_company_name`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_legal_person');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_legal_person` varchar(64) NULL COMMENT ''法人代表'' AFTER `apply_company_code`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_license_image');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `apply_license_image` varchar(512) NULL COMMENT ''营业执照图片URL'' AFTER `apply_legal_person`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'package_order_id');
SET @sql = IF(@col = 0,
  'ALTER TABLE `biz_role` ADD COLUMN `package_order_id` varchar(20) NULL COMMENT ''资格套餐商城订单ID'' AFTER `apply_license_image`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
