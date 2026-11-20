-- 物流水采购履约：草稿拼采、分仓成员、收货凭证、申请绑定订单
-- 可重复执行（列/表存在则跳过需人工；菜单用 UPDATE）

-- 1) 采购订单：驳回原因
ALTER TABLE `logistics_purchase_order`
  ADD COLUMN `reject_reason` varchar(500) DEFAULT NULL COMMENT '驳回/拒绝原因' AFTER `remark`;

-- 2) 明细挂仓储
ALTER TABLE `logistics_purchase_order_item`
  ADD COLUMN `warehouse_id` varchar(20) DEFAULT NULL COMMENT '分仓仓储中心ID' AFTER `order_id`,
  ADD COLUMN `warehouse_name` varchar(100) DEFAULT NULL COMMENT '分仓仓储中心名称' AFTER `warehouse_id`;

-- 3) 申请绑定订单
ALTER TABLE `warehouse_purchase_apply`
  ADD COLUMN `order_id` varchar(20) DEFAULT NULL COMMENT '关联水采购订单ID' AFTER `apply_no`,
  ADD COLUMN `order_no` varchar(64) DEFAULT NULL COMMENT '关联水采购订单号' AFTER `order_id`;

-- 4) 拼采成员
CREATE TABLE IF NOT EXISTS `logistics_purchase_order_member` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `order_id` varchar(20) NOT NULL COMMENT '采购订单ID',
  `warehouse_id` varchar(20) NOT NULL COMMENT '仓储中心ID',
  `warehouse_name` varchar(100) DEFAULT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'invitee' COMMENT 'initiator/invitee',
  `fill_status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/filled/confirmed',
  `receive_status` varchar(20) NOT NULL DEFAULT 'none' COMMENT 'none/received',
  `confirm_time` datetime DEFAULT NULL,
  `receive_time` datetime DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_po_member_wh` (`order_id`,`warehouse_id`),
  KEY `idx_po_member_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水采购订单拼采成员';

-- 5) 分仓收货凭证
CREATE TABLE IF NOT EXISTS `logistics_purchase_receive` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `order_id` varchar(20) NOT NULL,
  `warehouse_id` varchar(20) NOT NULL,
  `warehouse_name` varchar(100) DEFAULT NULL,
  `photo_urls` varchar(2000) NOT NULL COMMENT '到货照片URL，逗号或JSON',
  `driver_id` varchar(20) DEFAULT NULL,
  `driver_name` varchar(64) DEFAULT NULL,
  `receive_time` datetime DEFAULT NULL,
  `operator_id` varchar(20) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_po_receive_wh` (`order_id`,`warehouse_id`),
  KEY `idx_po_receive_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水采购订单分仓收货凭证';

-- 6) 隐藏旧拼车按钮（VISIBLE）
UPDATE SYS_RESOURCE
SET VISIBLE = 'FALSE', UPDATE_TIME = NOW()
WHERE DELETE_FLAG = 'NOT_DELETE'
  AND (
    TITLE LIKE '%拼车%'
    OR NAME LIKE '%groupPurchase%'
    OR PATH LIKE '%groupPurchase%'
    OR COMPONENT LIKE '%groupPurchase%'
  );
