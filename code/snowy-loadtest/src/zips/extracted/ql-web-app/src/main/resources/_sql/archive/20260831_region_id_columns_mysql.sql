-- ============================================================
-- 地区 ID 列（保留名称列，Task 11 再删/回填）
-- 日期：2026-08-31
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260831_region_id_columns_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- member_user_address: province_id, city_id, district_id
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_address'
      AND COLUMN_NAME = 'province_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `member_user_address` ADD COLUMN `province_id` varchar(20) DEFAULT NULL COMMENT ''省地区ID'' AFTER `receiver_phone`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_address'
      AND COLUMN_NAME = 'city_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `member_user_address` ADD COLUMN `city_id` varchar(20) DEFAULT NULL COMMENT ''市地区ID'' AFTER `province_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_address'
      AND COLUMN_NAME = 'district_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `member_user_address` ADD COLUMN `district_id` varchar(20) DEFAULT NULL COMMENT ''区地区ID'' AFTER `city_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_address'
      AND INDEX_NAME = 'idx_mua_region'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `member_user_address` ADD KEY `idx_mua_region` (`province_id`, `city_id`, `district_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- shop_order_address: province_id, city_id, district_id
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order_address'
      AND COLUMN_NAME = 'province_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_order_address` ADD COLUMN `province_id` varchar(20) DEFAULT NULL COMMENT ''省地区ID'' AFTER `receiver_phone`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order_address'
      AND COLUMN_NAME = 'city_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_order_address` ADD COLUMN `city_id` varchar(20) DEFAULT NULL COMMENT ''市地区ID'' AFTER `province_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order_address'
      AND COLUMN_NAME = 'district_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_order_address` ADD COLUMN `district_id` varchar(20) DEFAULT NULL COMMENT ''区地区ID'' AFTER `city_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_order_address'
      AND INDEX_NAME = 'idx_soa_region'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `shop_order_address` ADD KEY `idx_soa_region` (`province_id`, `city_id`, `district_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- biz_role: province_id, city_id, district_id
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND COLUMN_NAME = 'province_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `biz_role` ADD COLUMN `province_id` varchar(20) DEFAULT NULL COMMENT ''省地区ID'' AFTER `branch_role_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND COLUMN_NAME = 'city_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `biz_role` ADD COLUMN `city_id` varchar(20) DEFAULT NULL COMMENT ''市地区ID'' AFTER `province_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND COLUMN_NAME = 'district_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `biz_role` ADD COLUMN `district_id` varchar(20) DEFAULT NULL COMMENT ''区地区ID'' AFTER `city_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND INDEX_NAME = 'idx_biz_role_region'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `biz_role` ADD KEY `idx_biz_role_region` (`beneficiary_code`, `province_id`, `city_id`, `district_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- delivery_freight_rule: region_id
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'delivery_freight_rule'
      AND COLUMN_NAME = 'region_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `delivery_freight_rule` ADD COLUMN `region_id` varchar(20) DEFAULT NULL COMMENT ''地区ID'' AFTER `template_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- delivery_freight_undeliverable: region_id
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'delivery_freight_undeliverable'
      AND COLUMN_NAME = 'region_id'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `delivery_freight_undeliverable` ADD COLUMN `region_id` varchar(20) DEFAULT NULL COMMENT ''地区ID'' AFTER `template_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
