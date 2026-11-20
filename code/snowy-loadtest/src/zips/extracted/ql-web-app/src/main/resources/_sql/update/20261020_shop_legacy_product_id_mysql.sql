-- 订单回切用的 2.0 商品号、规格号。线下维护，空值表示尚未对照。
-- 唯一索引允许多行 NULL。不要把雪花主键写进这两列。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @schema_name := DATABASE();

SET @column_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'legacy_product_id'
);
SET @ddl := IF(@column_exists = 0,
    'ALTER TABLE `shop_product` ADD COLUMN `legacy_product_id` int NULL COMMENT ''2.0 jjjshop_product.product_id'' AFTER `ID`',
    'SELECT ''shop_product.legacy_product_id已存在'' AS migration_message');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @index_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'shop_product' AND INDEX_NAME = 'uk_shop_product_legacy'
);
SET @ddl := IF(@index_exists = 0,
    'ALTER TABLE `shop_product` ADD UNIQUE KEY `uk_shop_product_legacy` (`TENANT_ID`, `legacy_product_id`)',
    'SELECT ''uk_shop_product_legacy已存在'' AS migration_message');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @column_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'shop_product_sku' AND COLUMN_NAME = 'legacy_sku_id'
);
SET @ddl := IF(@column_exists = 0,
    'ALTER TABLE `shop_product_sku` ADD COLUMN `legacy_sku_id` int NULL COMMENT ''2.0 规格主键'' AFTER `ID`',
    'SELECT ''shop_product_sku.legacy_sku_id已存在'' AS migration_message');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @index_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'shop_product_sku' AND INDEX_NAME = 'uk_shop_product_sku_legacy'
);
SET @ddl := IF(@index_exists = 0,
    'ALTER TABLE `shop_product_sku` ADD UNIQUE KEY `uk_shop_product_sku_legacy` (`TENANT_ID`, `legacy_sku_id`)',
    'SELECT ''uk_shop_product_sku_legacy已存在'' AS migration_message');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
