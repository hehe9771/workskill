CREATE TABLE IF NOT EXISTS `shop_order_pay_biz_gap` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NULL COMMENT '租户ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `leg` varchar(32) NOT NULL COMMENT 'COMMISSION/BENEFIT/ACQUISITION',
  `product_id` bigint NOT NULL DEFAULT 0 COMMENT '商品ID，无商品行时为0',
  `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/DONE',
  `last_error` varchar(500) NULL COMMENT '最近失败原因',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `delete_flag` varchar(20) NULL COMMENT '删除标志',
  `create_time` datetime NULL COMMENT '创建时间',
  `create_user` varchar(20) NULL COMMENT '创建人',
  `update_time` datetime NULL COMMENT '更新时间',
  `update_user` varchar(20) NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_order_pay_biz_gap` (`order_id`, `leg`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付后置被吞异常的待补台账';
