-- ============================================================
-- 商品首单体验次数 + 放宽用户商品体验记录唯一约束
-- 日期：2026-07-13
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260713_first_experience_times_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 商品：体验次数（仅 first_experience_enabled=Y 时生效，默认 1）
SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_product'
      AND COLUMN_NAME = 'first_experience_times'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_product` ADD COLUMN `first_experience_times` int NOT NULL DEFAULT 1 COMMENT ''首单体验次数（用户+商品维度）'' AFTER `first_experience_enabled`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `shop_product`
SET `first_experience_times` = 1
WHERE `first_experience_times` IS NULL OR `first_experience_times` < 1;

-- 体验记录允许多次：去掉唯一键，保留普通索引
SET @uk_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_user_product_first'
      AND INDEX_NAME = 'uk_user_product_first'
);
SET @sql := IF(@uk_exists > 0,
    'ALTER TABLE `shop_user_product_first` DROP INDEX `uk_user_product_first`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_user_product_first'
      AND INDEX_NAME = 'idx_user_product_first'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `shop_user_product_first` ADD INDEX `idx_user_product_first` (`user_id`, `product_id`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
