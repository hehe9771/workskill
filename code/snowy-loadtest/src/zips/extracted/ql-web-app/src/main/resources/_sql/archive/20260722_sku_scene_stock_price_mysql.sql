-- ============================================================
-- SKU 场景库存/标准价 + 订单明细库存场景快照
-- 日期：2026-07-22
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_column_if_missing('shop_product_sku', 'first_stock',
  "int DEFAULT 0 COMMENT '首单库存' AFTER `stock`");
CALL ql_add_column_if_missing('shop_product_sku', 'repurchase_stock',
  "int DEFAULT 0 COMMENT '复购库存' AFTER `first_stock`");
CALL ql_add_column_if_missing('shop_product_sku', 'standard_stock',
  "int DEFAULT 0 COMMENT '标准库存' AFTER `repurchase_stock`");
CALL ql_add_column_if_missing('shop_product_sku', 'standard_price',
  "decimal(10,2) DEFAULT NULL COMMENT '标准价' AFTER `repurchase_price`");

CALL ql_add_column_if_missing('shop_product', 'standard_price',
  "decimal(10,2) DEFAULT NULL COMMENT '默认标准价' AFTER `repurchase_price`");

CALL ql_add_column_if_missing('shop_order_product', 'stock_scene',
  "varchar(16) DEFAULT NULL COMMENT '库存场景 FIRST/REPURCHASE/STANDARD' AFTER `sku_id`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
