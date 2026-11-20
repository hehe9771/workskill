-- 规格库存类型与订单行标准件合计。空类型按标准桶，由业务代码解释。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @sku = 'shop_product_sku';
SET @add_unit = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_product_sku` ADD COLUMN `inventory_unit` varchar(16) DEFAULT NULL COMMENT ''库存类型 PIECE/BARREL，空按标准桶'' AFTER `base_barrel_qty`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @sku AND COLUMN_NAME = 'inventory_unit'
);
PREPARE stmt FROM @add_unit; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_qty = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_product_sku` ADD COLUMN `inventory_qty` int DEFAULT NULL COMMENT ''一件销售单位对应的标准件或标准桶数量'' AFTER `inventory_unit`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @sku AND COLUMN_NAME = 'inventory_qty'
);
PREPARE stmt FROM @add_qty; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @line = 'shop_order_product';
SET @add_piece = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_product` ADD COLUMN `total_piece_qty` decimal(18,2) DEFAULT NULL COMMENT ''订单行标准件数量合计'' AFTER `total_barrel_qty`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @line AND COLUMN_NAME = 'total_piece_qty'
);
PREPARE stmt FROM @add_piece; EXECUTE stmt; DEALLOCATE PREPARE stmt;
