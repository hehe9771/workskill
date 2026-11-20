-- USE set by mysql CLI (local: ql-cloud-ent / prod: snowy-cloud-ent)
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `biz_benefit_item` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `name` varchar(100) NOT NULL COMMENT '权益项名称',
  `benefit_type` varchar(32) NOT NULL COMMENT 'QUOTA_PROMOTER/QUOTA_STATION/QUOTA_GENERIC/GIFT_IDENTITY/COUPON/PHYSICAL_COUPON',
  `params` text COMMENT 'JSON 参数',
  `enabled` varchar(10) DEFAULT 'YES',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bbi_type` (`benefit_type`),
  KEY `idx_bbi_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益单项';

CREATE TABLE IF NOT EXISTS `biz_benefit_package` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `name` varchar(100) NOT NULL,
  `enabled` varchar(10) DEFAULT 'YES',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益套餐';

CREATE TABLE IF NOT EXISTS `biz_benefit_package_line` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `package_id` varchar(20) NOT NULL,
  `item_id` varchar(20) NOT NULL,
  `qty_override` int DEFAULT NULL COMMENT '覆盖数量，空则用 item.params',
  `sort_code` int DEFAULT 0,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bbpl_pkg` (`package_id`),
  KEY `idx_bbpl_item` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益套餐行';

CREATE TABLE IF NOT EXISTS `biz_benefit_binding` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `subject_type` varchar(20) NOT NULL COMMENT 'PRODUCT/ROLE_OPEN',
  `subject_id` varchar(20) NOT NULL COMMENT '商品ID或roleLevelId',
  `target_type` varchar(20) NOT NULL COMMENT 'ITEM/PACKAGE',
  `target_id` varchar(20) NOT NULL,
  `trigger_event` varchar(32) NOT NULL COMMENT 'PAY_SUCCESS/ORDER_RECEIVE/ORDER_COMPLETE/ROLE_ACTIVATED',
  `condition_json` text COMMENT '资格条件JSON，空=不限',
  `sort_code` int DEFAULT 0,
  `enabled` varchar(10) DEFAULT 'YES',
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bbb_subject` (`subject_type`, `subject_id`, `trigger_event`),
  KEY `idx_bbb_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益绑定';

CREATE TABLE IF NOT EXISTS `biz_benefit_issue_log` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `binding_id` varchar(20) NOT NULL,
  `target_type` varchar(20) DEFAULT NULL,
  `target_id` varchar(20) DEFAULT NULL,
  `item_id` varchar(20) NOT NULL,
  `benefit_type` varchar(32) NOT NULL,
  `subject_type` varchar(20) NOT NULL,
  `subject_id` varchar(20) NOT NULL,
  `order_id` varchar(20) NOT NULL COMMENT '订单ID；ROLE_OPEN时填0',
  `role_id` varchar(20) NOT NULL COMMENT '角色ID；PRODUCT时填0',
  `user_id` varchar(20) DEFAULT NULL,
  `status` varchar(32) NOT NULL COMMENT 'SUCCESS/FAIL/SKIPPED_EXISTS/SKIPPED_CONDITION',
  `fail_reason` varchar(500) DEFAULT NULL,
  `payload_snapshot` text,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  -- 幂等：四元组；PRODUCT 时 role_id='0'，ROLE_OPEN 时 order_id='0'（单 UK，避免双 UK 哨兵碰撞）
  UNIQUE KEY `uk_bbil_issue` (`binding_id`, `item_id`, `order_id`, `role_id`),
  KEY `idx_bbil_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益发放流水';
