-- Phase3+: 秒杀订单关联（取消回滚库存）
CREATE TABLE IF NOT EXISTS `marketing_seckill_order` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` varchar(20) NOT NULL COMMENT '商城订单ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '买家用户ID',
    `activity_id` varchar(20) DEFAULT NULL COMMENT '秒杀活动ID',
    `seckill_product_id` varchar(20) DEFAULT NULL COMMENT '秒杀商品ID',
    `seckill_sku_id` varchar(20) DEFAULT NULL COMMENT '秒杀规格ID',
    `shop_sku_id` varchar(20) DEFAULT NULL COMMENT '商城SKU ID',
    `quantity` int DEFAULT 1 COMMENT '购买数量',
    `stock_restored` varchar(8) DEFAULT 'NO' COMMENT '库存是否已回滚 YES/NO',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_seckill_order_order_id` (`order_id`),
    KEY `idx_seckill_order_sku` (`seckill_sku_id`),
    KEY `idx_seckill_order_user_activity` (`user_id`, `activity_id`, `stock_restored`),
    KEY `idx_seckill_order_user_product` (`user_id`, `seckill_product_id`, `stock_restored`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单关联';
