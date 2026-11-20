-- ============================================================
-- 积分兑换商品：简易独立模式字段（名称/主图/详情）
-- ============================================================
SET NAMES utf8mb4;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'product_name');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `marketing_points_product` ADD COLUMN `product_name` varchar(128) DEFAULT NULL COMMENT ''商品名称'' AFTER `sku_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'main_image');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `marketing_points_product` ADD COLUMN `main_image` varchar(512) DEFAULT NULL COMMENT ''主图'' AFTER `product_name`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'detail_content');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `marketing_points_product` ADD COLUMN `detail_content` mediumtext COMMENT ''商品详情'' AFTER `main_image`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 简易模式不再强制关联商城商品
SET @col_nullable = (SELECT IS_NULLABLE FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'marketing_points_product' AND COLUMN_NAME = 'product_id');
SET @sql = IF(@col_nullable = 'NO',
    'ALTER TABLE `marketing_points_product` MODIFY COLUMN `product_id` varchar(20) DEFAULT NULL COMMENT ''商城商品ID(兼容可空)''',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 历史关联商城商品：尽量回填名称/主图，便于过渡（collation-safe）
UPDATE `marketing_points_product` p
INNER JOIN `shop_product` s
    ON s.`id` COLLATE utf8mb4_general_ci = p.`product_id` COLLATE utf8mb4_general_ci
SET p.`product_name` = IFNULL(NULLIF(TRIM(p.`product_name`), ''), s.`product_name`),
    p.`main_image` = IFNULL(NULLIF(TRIM(p.`main_image`), ''), s.`main_image`)
WHERE (p.`product_name` IS NULL OR TRIM(p.`product_name`) = '' OR p.`main_image` IS NULL OR TRIM(p.`main_image`) = '')
  AND p.`product_id` IS NOT NULL
  AND TRIM(p.`product_id`) <> '';
