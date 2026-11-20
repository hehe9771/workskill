-- F5: 商品增强 — 规格组 / 多图 / SKU 规格值关联
-- cmd /c "mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file"

CREATE TABLE IF NOT EXISTS `shop_product_spec` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) NOT NULL COMMENT '商品ID',
    `spec_name` varchar(64) NOT NULL COMMENT '规格组名称',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shop_product_spec_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格组';

CREATE TABLE IF NOT EXISTS `shop_product_spec_value` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `spec_id` varchar(20) NOT NULL COMMENT '规格组ID',
    `spec_value` varchar(128) NOT NULL COMMENT '规格值',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shop_product_spec_value_spec` (`spec_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格值';

CREATE TABLE IF NOT EXISTS `shop_product_spec_rel` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) NOT NULL COMMENT '商品ID',
    `spec_id` varchar(20) NOT NULL COMMENT '规格组ID',
    `spec_value_id` varchar(20) NOT NULL COMMENT '规格值ID',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shop_product_spec_rel_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格关联';

CREATE TABLE IF NOT EXISTS `shop_product_image` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `product_id` varchar(20) NOT NULL COMMENT '商品ID',
    `image_url` varchar(500) NOT NULL COMMENT '图片URL',
    `image_type` varchar(16) NOT NULL DEFAULT 'MAIN' COMMENT 'MAIN/DETAIL',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shop_product_image_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片';

-- SKU 关联规格值 ID 组合（逗号分隔）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_product_sku' AND COLUMN_NAME = 'spec_value_ids');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE `shop_product_sku` ADD COLUMN `spec_value_ids` varchar(255) DEFAULT NULL COMMENT ''规格值ID组合'' AFTER `spec_desc`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
