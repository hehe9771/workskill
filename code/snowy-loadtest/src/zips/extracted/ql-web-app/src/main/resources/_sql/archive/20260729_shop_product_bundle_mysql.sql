-- 商品套餐、订单桶数快照与套餐成分快照
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product' AND COLUMN_NAME='product_form'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `product_form` varchar(16) NOT NULL DEFAULT ''SINGLE'' COMMENT ''商品形态：SINGLE普通商品/BUNDLE套餐商品'' AFTER `product_type`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product_sku' AND COLUMN_NAME='bundle_component_enabled'),
    'SELECT 1',
    'ALTER TABLE `shop_product_sku` ADD COLUMN `bundle_component_enabled` varchar(1) NOT NULL DEFAULT ''N'' COMMENT ''允许作为套餐子商品：Y/N'' AFTER `base_barrel_qty`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `shop_product_bundle_item` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `bundle_product_id` varchar(20) NOT NULL,
  `bundle_sku_id` varchar(20) NOT NULL,
  `component_product_id` varchar(20) NOT NULL,
  `component_sku_id` varchar(20) NOT NULL,
  `component_quantity` int NOT NULL,
  `sort_code` int NOT NULL DEFAULT 100,
  `delete_flag` varchar(16) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bundle_component` (`bundle_sku_id`,`component_sku_id`),
  KEY `idx_bundle_product` (`bundle_product_id`),
  KEY `idx_component_sku` (`component_sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品套餐组成明细';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_order_product' AND COLUMN_NAME='product_form_snapshot'),
    'SELECT 1',
    'ALTER TABLE `shop_order_product` ADD COLUMN `product_form_snapshot` varchar(16) NOT NULL DEFAULT ''SINGLE'' COMMENT ''商品形态快照'' AFTER `stock_scene`, ADD COLUMN `base_barrel_qty_snapshot` decimal(12,6) NOT NULL DEFAULT 0 COMMENT ''每销售单位标准桶数快照'' AFTER `product_form_snapshot`, ADD COLUMN `total_barrel_qty` decimal(12,6) NOT NULL DEFAULT 0 COMMENT ''订单行标准桶数合计'' AFTER `base_barrel_qty_snapshot`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `shop_order_product_component` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `order_id` varchar(20) NOT NULL,
  `order_product_id` varchar(20) NOT NULL,
  `bundle_product_id` varchar(20) NOT NULL,
  `bundle_sku_id` varchar(20) NOT NULL,
  `component_product_id` varchar(20) NOT NULL,
  `component_sku_id` varchar(20) NOT NULL,
  `component_product_name` varchar(255) DEFAULT NULL,
  `component_spec_desc` varchar(255) DEFAULT NULL,
  `component_main_image` varchar(500) DEFAULT NULL,
  `quantity_per_bundle` int NOT NULL,
  `bundle_quantity` int NOT NULL,
  `total_component_quantity` int NOT NULL,
  `sale_unit_snapshot` varchar(32) DEFAULT NULL,
  `base_barrel_qty_snapshot` decimal(12,6) NOT NULL DEFAULT 0,
  `total_barrel_qty` decimal(12,6) NOT NULL DEFAULT 0,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_product_id` (`order_product_id`),
  KEY `idx_component_sku` (`component_sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单套餐组成快照';

-- 历史订单桶数快照：仅水商品计桶，避免非水商品沿用旧默认1桶。
UPDATE `shop_order_product` op
JOIN `shop_product` p ON CAST(p.id AS BINARY) = CAST(op.product_id AS BINARY)
LEFT JOIN `shop_product_sku` s ON CAST(s.id AS BINARY) = CAST(op.sku_id AS BINARY)
SET op.product_form_snapshot = IFNULL(p.product_form, 'SINGLE'),
    op.base_barrel_qty_snapshot = CASE WHEN p.product_type = 'WATER' THEN IFNULL(s.base_barrel_qty, IFNULL(p.barrels_per_item, 0)) ELSE 0 END,
    op.total_barrel_qty = CASE WHEN p.product_type = 'WATER' THEN IFNULL(s.base_barrel_qty, IFNULL(p.barrels_per_item, 0)) * IFNULL(op.quantity, 0) ELSE 0 END
WHERE IFNULL(op.total_barrel_qty, 0) = 0;
