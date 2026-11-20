-- 体验批次合并支付：一次结算拆出的 N 张订单共用一笔通道交易，这张表记批次与通道单号的对应。
-- 回调按 out_trade_no 找到批次，再按 shop_order.experience_batch_no 扇出到各张订单。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_order_pay_batch` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `batch_no` varchar(64) NOT NULL COMMENT '体验批次号，对应 shop_order.experience_batch_no',
  `user_id` bigint NOT NULL,
  `order_count` int NOT NULL DEFAULT '0' COMMENT '批次内订单数',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '批次应付合计',
  `channel_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '通道腿合计',
  `recharge_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '充值金腿合计',
  `balance_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '余额腿合计',
  `out_trade_no` varchar(64) DEFAULT NULL COMMENT '通道商户单号，整批一笔',
  `pay_platform` varchar(32) DEFAULT NULL COMMENT 'WXPAY/ALIPAY/BALANCE/RECHARGE_CREDIT',
  `pay_status` varchar(10) NOT NULL DEFAULT '10' COMMENT '10待支付/20已支付/30已关闭',
  `pay_time` datetime DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_pay_batch_no` (`batch_no`,`delete_flag`),
  KEY `idx_pay_batch_out_trade_no` (`out_trade_no`) USING BTREE,
  KEY `idx_pay_batch_user` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='体验订单批次合并支付';
