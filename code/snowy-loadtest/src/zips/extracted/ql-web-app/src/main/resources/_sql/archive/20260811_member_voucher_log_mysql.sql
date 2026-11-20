SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `member_voucher_log` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL DEFAULT '-1' COMMENT '租户ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `cid` int NOT NULL DEFAULT 0 COMMENT '用户编号',
  `scene` varchar(32) NOT NULL COMMENT '场景 ORDER_GRANT/ORDER_PAY/ORDER_REFUND/REFUND_CLAWBACK',
  `amount` decimal(12,2) NOT NULL COMMENT '变动金额，入账正、支出负',
  `after_voucher_balance` decimal(12,2) NOT NULL COMMENT '变动后抵扣券余额',
  `description` varchar(256) DEFAULT NULL COMMENT '描述',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `order_id` varchar(20) DEFAULT NULL COMMENT '订单ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `product_id` varchar(20) DEFAULT NULL COMMENT '商品ID（发券）',
  `refund_id` varchar(20) DEFAULT NULL COMMENT '退款单ID（扣回幂等）',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_mvl_user_ctime` (`user_id`,`create_time`,`id`),
  KEY `idx_mvl_cid_ctime` (`cid`,`create_time`,`id`),
  KEY `idx_mvl_tenant_user_del_ctime` (`tenant_id`,`user_id`,`delete_flag`,`create_time`,`id`),
  KEY `idx_mvl_order` (`order_id`),
  KEY `idx_mvl_refund` (`refund_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员抵扣券流水';
