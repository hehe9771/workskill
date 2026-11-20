-- 把测试库多出的表、字段、索引补到正式库。
-- 只做加法：不改正式库已有列的类型和默认值，不删正式库多出的表、字段、索引，不回填历史数据，不加菜单权限。
-- member_first_order_sign.uk_first_sign_order_product_seq_del 未包含：
-- 正式库按 (order_id, product_id, experience_seq, delete_flag) 有 33 组重复，加上这个唯一索引会失败。
-- 正式库原有 uk_first_sign_user_order_product_seq_del 保持不动。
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

DROP PROCEDURE IF EXISTS `ql_add_index_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_index_if_missing`(
    IN p_table VARCHAR(64),
    IN p_index VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND INDEX_NAME = p_index
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- 已有表补字段
CALL ql_add_column_if_missing('auth_third_user', 'UNION_ID',
    "varchar(64) NULL COMMENT '微信开放平台unionid' AFTER `THIRD_ID`");

CALL ql_add_column_if_missing('biz_ladder_plan', 'start_time',
    "datetime NULL COMMENT '方案开始时间'");
CALL ql_add_column_if_missing('biz_ladder_plan', 'end_time',
    "datetime NULL COMMENT '方案结束时间'");
CALL ql_add_column_if_missing('biz_ladder_plan', 'order_scene',
    "varchar(16) NULL COMMENT '订单场景 ALL/FIRST/REPURCHASE'");
CALL ql_add_column_if_missing('biz_ladder_plan', 'settle_cycle',
    "varchar(16) NULL COMMENT '入账方式 IMMEDIATE/DAILY/WEEKLY/MONTHLY/YEARLY'");

CALL ql_add_column_if_missing('biz_performance_product_group', 'identity_stat',
    "char(1) NOT NULL DEFAULT 'N' COMMENT '是否计入身份业绩 Y/N' AFTER `group_name`");

CALL ql_add_column_if_missing('biz_role', 'apply_id_card_back_image',
    "varchar(512) NULL COMMENT '身份证国徽面URL' AFTER `apply_id_card_image`");

CALL ql_add_column_if_missing('delivery_local_order', 'assignment_version',
    "bigint NOT NULL DEFAULT 1");
CALL ql_add_column_if_missing('delivery_local_order', 'assigned_at',
    "datetime NULL");
CALL ql_add_column_if_missing('delivery_local_order', 'buyer_cid',
    "int DEFAULT NULL COMMENT '下单人用户编码' AFTER `user_id`");
CALL ql_add_column_if_missing('delivery_local_order', 'latitude',
    "decimal(10,7) DEFAULT NULL COMMENT '收货纬度' AFTER `delivery_address`");
CALL ql_add_column_if_missing('delivery_local_order', 'longitude',
    "decimal(10,7) DEFAULT NULL COMMENT '收货经度' AFTER `latitude`");

CALL ql_add_column_if_missing('delivery_local_order_transfer', 'status',
    "varchar(24) NOT NULL DEFAULT 'LEGACY_COMPLETED'");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'applicant_user_id',
    "bigint NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'applicant_role_id',
    "bigint NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'applicant_account_domain',
    "varchar(8) NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'expected_assignment_version',
    "bigint NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'decision_user_id',
    "bigint NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'decision_time',
    "datetime NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'reject_reason',
    "varchar(200) NULL");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'version',
    "int NOT NULL DEFAULT 1");
CALL ql_add_column_if_missing('delivery_local_order_transfer', 'pending_order_id',
    "bigint GENERATED ALWAYS AS (CASE WHEN status='PENDING' THEN local_order_id ELSE NULL END) STORED");

CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_stock_qty',
    "int NULL COMMENT '历史结余，快照后不变'");
CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_write_off_qty',
    "int NULL COMMENT '历史累计总核销'");
CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_snapshot_time',
    "datetime NULL COMMENT '历史库存快照时间'");

CALL ql_add_column_if_missing('logistics_purchase_order', 'fulfill_mode',
    "varchar(16) NULL COMMENT 'DELIVERY配送/PICKUP自提'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'pickup_station_id',
    "bigint NULL COMMENT '自提配送站ID'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'pickup_station_name',
    "varchar(128) NULL COMMENT '自提配送站名称'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'legacy_stock_apply',
    "char(1) NOT NULL DEFAULT 'N' COMMENT 'Y历史库存申请'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'legacy_lock_state',
    "varchar(16) NOT NULL DEFAULT 'NONE' COMMENT 'NONE/LOCKED/RELEASED/CONSUMED'");

CALL ql_add_column_if_missing('logistics_purchase_order_item', 'base_barrel_qty',
    "decimal(18,4) NULL COMMENT '一件折合标准桶'");
CALL ql_add_column_if_missing('logistics_purchase_order_item', 'barrel_qty',
    "decimal(18,4) NULL COMMENT '本行标准桶数'");
CALL ql_add_column_if_missing('logistics_purchase_order_item', 'legacy_locked_qty',
    "int NOT NULL DEFAULT 0 COMMENT '尚未消耗也未返还的锁定量'");

CALL ql_add_column_if_missing('logistics_station_replenish', 'notification_ship_version',
    "bigint NOT NULL DEFAULT 0");
CALL ql_add_column_if_missing('logistics_station_replenish', 'station_source',
    "varchar(16) NOT NULL DEFAULT 'UNKNOWN'");
CALL ql_add_column_if_missing('logistics_station_replenish', 'reject_reason',
    "varchar(255) NULL COMMENT '驳回原因'");
CALL ql_add_column_if_missing('logistics_station_replenish', 'reject_time',
    "datetime NULL COMMENT '驳回时间'");

CALL ql_add_column_if_missing('logistics_unit_order_allowance', 'delivery_timeout_minutes',
    "int NOT NULL DEFAULT 30 COMMENT '配送超时预警分钟数' AFTER `station_piece_qty`");

CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_qty',
    "int NULL COMMENT '还可使用的历史结余'");
CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_locked_qty',
    "int NOT NULL DEFAULT 0 COMMENT '历史结余锁定'");
CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_snapshot_time',
    "datetime NULL COMMENT '历史库存快照时间'");

CALL ql_add_column_if_missing('marketing_points_product', 'allow_balance_exchange',
    "char(1) NOT NULL DEFAULT 'Y' COMMENT '是否允许余额兑换 Y/N' AFTER `exchange_amount`");
CALL ql_add_column_if_missing('marketing_points_product', 'max_balance_deduct_ratio',
    "int NULL COMMENT '余额最大抵扣比例%(0-100)，0或空表示不限制' AFTER `allow_balance_exchange`");
CALL ql_add_column_if_missing('marketing_points_product', 'max_recharge_credit_deduct_ratio',
    "int NULL COMMENT '充值金最大抵扣比例%(0-100)，0或空表示不限制' AFTER `max_balance_deduct_ratio`");

CALL ql_add_column_if_missing('member_user_ext', 'performance_amount',
    "decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '身份累计业绩' AFTER `refund_credit_frozen`");
CALL ql_add_column_if_missing('member_user_ext', 'voucher_frozen',
    "decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '复购券在途冻结' AFTER `voucher_balance`");
CALL ql_add_column_if_missing('member_user_ext', 'subsidy_frozen',
    "decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '补贴券在途冻结' AFTER `subsidy_balance`");

CALL ql_add_column_if_missing('pay_order', 'REQUEST_RAW',
    "text NULL COMMENT '发给通道的请求报文' AFTER `THIRD_TRADE_NO`");

CALL ql_add_column_if_missing('shop_order', 'allow_balance_exchange',
    "char(1) NULL COMMENT '积分兑换单余额支付快照 Y/N，空=允许' AFTER `points_amount`");
CALL ql_add_column_if_missing('shop_order', 'cancel_type',
    "varchar(16) NULL COMMENT '取消来源 AUTO超时自动关单' AFTER `cancel_time`");
CALL ql_add_column_if_missing('shop_order', 'remainder_recharge_credit_amount',
    "decimal(18,2) NULL COMMENT '尾款充值金' AFTER `recharge_credit_amount`");

CALL ql_add_column_if_missing('shop_order_product', 'refunded_quantity',
    "int NOT NULL DEFAULT 0 COMMENT '已退款件数'");

CALL ql_add_column_if_missing('shop_order_refund', 'refund_value',
    "decimal(12,2) NULL COMMENT '本次退款总价值（资金+券+货币）'");
CALL ql_add_column_if_missing('shop_order_refund', 'subsidy_refund_amount',
    "decimal(12,2) NULL COMMENT '退回补贴券折合人民币'");
CALL ql_add_column_if_missing('shop_order_refund', 'subsidy_refund_qty',
    "decimal(24,8) NULL COMMENT '退回补贴券数量'");
CALL ql_add_column_if_missing('shop_order_refund', 'voucher_refund_amount',
    "decimal(12,2) NULL COMMENT '退回复购券折合人民币'");
CALL ql_add_column_if_missing('shop_order_refund', 'voucher_refund_qty',
    "decimal(24,8) NULL COMMENT '退回复购券数量'");
CALL ql_add_column_if_missing('shop_order_refund', 'currency_refund_amount',
    "decimal(12,2) NULL COMMENT '退回货币折合人民币'");
CALL ql_add_column_if_missing('shop_order_refund', 'currency_refund_qty',
    "decimal(24,8) NULL COMMENT '退回货币数量'");
CALL ql_add_column_if_missing('shop_order_refund', 'recharge_refund_amount',
    "decimal(12,2) NULL COMMENT '退回充值金'");
CALL ql_add_column_if_missing('shop_order_refund', 'refund_quantity',
    "int NULL COMMENT '体验单按件退款件数，空为整单或按金额'");
CALL ql_add_column_if_missing('shop_order_refund', 'reward_deduct_amount',
    "decimal(12,2) NULL COMMENT '已领签到奖励扣除'");
CALL ql_add_column_if_missing('shop_order_refund', 'return_waybill_no',
    "varchar(64) DEFAULT NULL COMMENT '退货订单号'");
CALL ql_add_column_if_missing('shop_order_refund', 'return_sender',
    "varchar(64) DEFAULT NULL COMMENT '寄件人'");

CALL ql_add_column_if_missing('shop_product', 'max_recharge_credit_deduct_ratio',
    "int NULL COMMENT '充值金最大抵扣比例%(0-100)，0或空表示不限制' AFTER `max_balance_deduct_ratio`");

-- 已有表补测试库多出的索引。签到唯一索引见文件头，这里不加。
CALL ql_add_index_if_missing('auth_third_user', 'idx_auth_third_user_union_id',
    'INDEX `idx_auth_third_user_union_id` (`UNION_ID`)');
CALL ql_add_index_if_missing('delivery_local_order_transfer', 'uk_pending_order',
    'UNIQUE KEY `uk_pending_order` (`tenant_id`, `pending_order_id`)');

-- 测试库多出的业务表。空表，不拷测试数据。
CREATE TABLE IF NOT EXISTS `app_push_device` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `environment` varchar(16) NOT NULL,
  `app_id` varchar(64) NOT NULL,
  `cid` varchar(128) NOT NULL,
  `installation_id` varchar(64) NOT NULL,
  `user_id` varchar(20) NOT NULL,
  `session_hash` varchar(64) NOT NULL,
  `session_started_at` bigint NOT NULL,
  `session_expires_at` datetime NOT NULL,
  `binding_version` varchar(64) NOT NULL,
  `active` tinyint NOT NULL DEFAULT 1,
  `platform` varchar(16) NOT NULL,
  `last_seen_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device` (`environment`, `app_id`, `cid`),
  KEY `idx_user` (`tenant_id`, `user_id`, `active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `app_business_notification` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `event_id` varchar(64) NOT NULL,
  `dedup_key` varchar(255) NOT NULL,
  `event_type` varchar(64) NOT NULL,
  `recipient_user_id` varchar(20) NOT NULL,
  `target_role_id` varchar(20) NOT NULL DEFAULT '',
  `target_entity_type` varchar(32) NOT NULL DEFAULT '',
  `target_entity_id` varchar(20) NOT NULL DEFAULT '',
  `biz_type` varchar(32) NOT NULL,
  `biz_id` bigint NOT NULL,
  `title` varchar(64) NOT NULL,
  `content` varchar(255) NOT NULL,
  `payload_json` text NOT NULL,
  `occurred_at` datetime NOT NULL,
  `read_at` datetime DEFAULT NULL,
  `expires_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event` (`tenant_id`, `dedup_key`),
  KEY `idx_inbox` (`tenant_id`, `recipient_user_id`, `occurred_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `app_push_outbox` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `notification_id` bigint NOT NULL,
  `environment` varchar(16) NOT NULL,
  `app_id` varchar(64) NOT NULL,
  `status` varchar(24) NOT NULL,
  `retry_count` int NOT NULL DEFAULT 0,
  `next_retry_at` datetime NOT NULL,
  `expires_at` datetime NOT NULL,
  `lease_until` datetime DEFAULT NULL,
  `lease_owner` varchar(64) DEFAULT NULL,
  `last_error` varchar(128) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notification` (`notification_id`),
  KEY `idx_work` (`status`, `next_retry_at`, `lease_until`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `app_push_delivery` (
  `id` bigint NOT NULL,
  `notification_id` bigint NOT NULL,
  `device_id` bigint NOT NULL,
  `binding_version` varchar(64) NOT NULL,
  `status` varchar(24) NOT NULL,
  `request_id` varchar(64) NOT NULL,
  `accepted_at` datetime DEFAULT NULL,
  `last_error` varchar(128) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_delivery` (`notification_id`, `device_id`, `binding_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `delivery_order_reminder_plan` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `local_order_id` bigint NOT NULL,
  `station_id` bigint NOT NULL,
  `assignment_version` bigint NOT NULL,
  `assigned_at` datetime NOT NULL,
  `next_due_at` datetime NOT NULL,
  `round_no` bigint NOT NULL DEFAULT 0,
  `active` tinyint NOT NULL DEFAULT 1,
  `last_accepted_at` datetime DEFAULT NULL,
  `send_lease_owner` varchar(64) DEFAULT NULL,
  `send_lease_until` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_assignment` (`tenant_id`, `local_order_id`, `assignment_version`),
  KEY `idx_due` (`active`, `next_due_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `biz_identity_perf_event` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `refund_id` bigint NOT NULL DEFAULT 0 COMMENT '退款单ID，支付为0',
  `event_type` varchar(16) NOT NULL COMMENT 'PAY/REFUND',
  `event_time` datetime NOT NULL COMMENT '支付或退款完成时间',
  `status` varchar(16) NOT NULL COMMENT 'PENDING/WAITING/READY/QUEUED/DONE/DEAD',
  `payload_json` text COMMENT '已解析的快照消息',
  `next_retry_at` datetime DEFAULT NULL COMMENT 'WAITING 下次重试',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT 'QUEUED 释放次数',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_identity_perf_event` (`order_id`, `event_type`, `refund_id`),
  KEY `idx_identity_perf_event_status` (`status`, `next_retry_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份业绩待处理事件';

CREATE TABLE IF NOT EXISTS `biz_identity_perf_entry` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_product_id` bigint NOT NULL COMMENT '订单行ID',
  `event_type` varchar(16) NOT NULL COMMENT 'PAY/REFUND',
  `refund_id` bigint NOT NULL DEFAULT 0 COMMENT '退款单ID，支付为0',
  `performance_product_id` bigint NOT NULL COMMENT '计入时的业绩商品ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `group_id` bigint NOT NULL COMMENT '业绩商品组ID',
  `amount` decimal(18,2) NOT NULL COMMENT '本笔金额，始终为正',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_identity_perf_entry` (`order_product_id`, `event_type`, `refund_id`),
  KEY `idx_identity_perf_entry_order` (`order_id`, `event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份业绩计入明细';

CREATE TABLE IF NOT EXISTS `member_referrer_change` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '申请人用户ID',
  `old_parent_user_id` bigint DEFAULT NULL COMMENT '原推荐人用户ID',
  `new_parent_user_id` bigint NOT NULL COMMENT '更改后推荐人用户ID',
  `status` varchar(16) NOT NULL COMMENT 'PENDING/PASS/REJECT',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '驳回原因',
  `audit_user` varchar(64) DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_member_referrer_change_user` (`user_id`, `status`),
  KEY `idx_member_referrer_change_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员推荐人变更审核';

CREATE TABLE IF NOT EXISTS `pay_order_snapshot` (
  `ID` bigint NOT NULL COMMENT '主键',
  `TENANT_ID` varchar(20) DEFAULT NULL COMMENT '租户id',
  `PAY_ORDER_ID` bigint DEFAULT NULL COMMENT '支付单ID',
  `OUT_TRADE_NO` varchar(255) NOT NULL COMMENT '商户订单号',
  `PAY_PLATFORM` varchar(64) DEFAULT NULL COMMENT '支付平台',
  `CHANNEL_CODE` varchar(64) DEFAULT NULL COMMENT '通道编码',
  `PAY_SOURCE` varchar(32) DEFAULT NULL COMMENT '支付来源',
  `MERCHANT_ID` varchar(64) DEFAULT NULL COMMENT '商户号',
  `PAY_MERCHANT_ID` bigint DEFAULT NULL COMMENT '支付商户ID',
  `FEE_RATE` decimal(10,4) DEFAULT NULL COMMENT '手续费率快照',
  `PAY_AMOUNT` varchar(64) DEFAULT NULL COMMENT '支付金额',
  `PAY_TIME` datetime DEFAULT NULL COMMENT '支付时间',
  `REQUEST_RAW` text COMMENT '发给通道的请求报文',
  `RESPONSE_RAW` text COMMENT '通道返回报文',
  `NOTIFY_RAW` text COMMENT '支付成功回调报文',
  `DELETE_FLAG` varchar(255) DEFAULT NULL COMMENT '删除标志',
  `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
  `CREATE_USER` varchar(20) DEFAULT NULL COMMENT '创建用户',
  `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
  `UPDATE_USER` varchar(20) DEFAULT NULL COMMENT '修改用户',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_pay_order_snapshot_out_trade_no` (`OUT_TRADE_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付成功快照';

CREATE TABLE IF NOT EXISTS `shop_order_pay_biz_gap` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `leg` varchar(32) NOT NULL COMMENT 'COMMISSION/BENEFIT/ACQUISITION',
  `product_id` bigint NOT NULL DEFAULT 0 COMMENT '商品ID，无商品行时为0',
  `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/DONE',
  `last_error` varchar(500) DEFAULT NULL COMMENT '最近失败原因',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `delete_flag` varchar(20) DEFAULT NULL COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_order_pay_biz_gap` (`order_id`, `leg`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付后置被吞异常的待补台账';

CREATE TABLE IF NOT EXISTS `shop_order_refund_unit` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `refund_id` bigint NOT NULL COMMENT '售后单',
  `order_id` bigint NOT NULL,
  `order_product_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `experience_seq` int NOT NULL COMMENT '体验序号',
  `unit_amount` decimal(12,2) NOT NULL COMMENT '单件价值',
  `reward_deduct` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '已领奖励扣除',
  `sign_id` bigint DEFAULT NULL COMMENT '对应签到包',
  `status` varchar(16) NOT NULL COMMENT 'PENDING/DONE/CANCELLED',
  `active_key` varchar(80) DEFAULT NULL COMMENT '进行中或已退时为 订单:商品:序号，驳回后置空',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_unit_active` (`active_key`),
  KEY `idx_refund_unit_refund` (`refund_id`),
  KEY `idx_refund_unit_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='售后按件明细';

CREATE TABLE IF NOT EXISTS `tdengine_outbox` (
  `id` bigint NOT NULL,
  `stable_name` varchar(64) NOT NULL,
  `child_table` varchar(64) NOT NULL,
  `source_table` varchar(64) NOT NULL,
  `source_id` bigint NOT NULL,
  `payload_json` json NOT NULL,
  `status` varchar(16) NOT NULL DEFAULT 'PENDING',
  `retry_count` int NOT NULL DEFAULT 0,
  `next_retry_time` datetime DEFAULT NULL,
  `last_error` varchar(1000) DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tdengine_outbox_source` (`source_table`, `source_id`),
  KEY `idx_tdengine_outbox_pending` (`status`, `next_retry_time`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='涛思写入补送队列';

CREATE TABLE IF NOT EXISTS `logistics_legacy_replenish_rule` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `cutover_time` datetime DEFAULT NULL COMMENT '切换时间',
  `min_barrel` int NOT NULL DEFAULT 500 COMMENT '每批最低桶数',
  `max_barrel` int DEFAULT NULL COMMENT '每批最高桶数，空则禁止历史补货',
  `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 202610 流水月表按正式库自己的总表复制，不从测试库拷数据。
DROP PROCEDURE IF EXISTS `ql_prepare_asset_month_log`;
DELIMITER $$
CREATE PROCEDURE `ql_prepare_asset_month_log`(IN base_name VARCHAR(64), IN month_suffix CHAR(6))
BEGIN
    IF base_name NOT REGEXP '^(member_(balance|subsidy|refund_fund|points)_log|advertise_yuanbao_log)$'
        OR month_suffix NOT REGEXP '^[0-9]{6}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'illegal asset log table';
    END IF;

    SET @month_table = CONCAT(base_name, '_', month_suffix);
    SET @ddl = CONCAT('CREATE TABLE IF NOT EXISTS `', @month_table, '` LIKE `', base_name, '`');
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

    SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND INDEX_NAME = 'idx_user_ctime_id');
    IF @idx = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', @month_table, '` ADD INDEX `idx_user_ctime_id` (`user_id`, `create_time`, `id`)');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;

    SET @has_biz = (SELECT COUNT(*) FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND COLUMN_NAME = 'biz_id');
    SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @month_table AND INDEX_NAME = 'idx_scene_biz_id');
    IF @has_biz > 0 AND @idx = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', @month_table, '` ADD INDEX `idx_scene_biz_id` (`scene`, `biz_id`)');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL `ql_prepare_asset_month_log`('member_balance_log', '202610');
CALL `ql_prepare_asset_month_log`('member_points_log', '202610');
CALL `ql_prepare_asset_month_log`('member_subsidy_log', '202610');
CALL `ql_prepare_asset_month_log`('member_refund_fund_log', '202610');
CALL `ql_prepare_asset_month_log`('advertise_yuanbao_log', '202610');

DROP PROCEDURE IF EXISTS `ql_prepare_asset_month_log`;
DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DROP PROCEDURE IF EXISTS `ql_add_index_if_missing`;
