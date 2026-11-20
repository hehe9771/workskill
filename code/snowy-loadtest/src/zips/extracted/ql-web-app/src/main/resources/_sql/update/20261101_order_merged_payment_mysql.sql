-- 先迁移数据库再部署。关闭开关仅停止新建，不停止在途查单、退款和补偿。
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS shop_checkout_batch (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(20) NOT NULL DEFAULT '-1',
  delete_flag varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_user varchar(64) NULL,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  update_user varchar(64) NULL,
  user_id bigint NOT NULL,
  client_request_id varchar(128) NOT NULL,
  request_hash varchar(64) NOT NULL,
  pay_group_id bigint NULL,
  UNIQUE KEY uk_checkout_request (tenant_id,user_id,client_request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS shop_order_pay_group (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(20) NOT NULL DEFAULT '-1',
  delete_flag varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_user varchar(64) NULL,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  update_user varchar(64) NULL,
  checkout_batch_id bigint NOT NULL,
  user_id bigint NOT NULL,
  pay_no varchar(64) NOT NULL,
  financial_status varchar(20) NOT NULL,
  sync_status varchar(20) NOT NULL,
  currency varchar(8) NOT NULL DEFAULT 'CNY',
  total_pay_amount decimal(18,2) NOT NULL,
  active_attempt_id bigint NULL,
  version bigint NOT NULL DEFAULT 1,
  expire_time datetime NULL,
  pay_time datetime NULL,
  UNIQUE KEY uk_pay_no (pay_no),
  KEY idx_pay_group_retry (financial_status,sync_status,update_time),
  KEY idx_pay_group_user (tenant_id,user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS shop_order_pay_group_item (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(20) NOT NULL DEFAULT '-1',
  delete_flag varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_user varchar(64) NULL,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  update_user varchar(64) NULL,
  pay_group_id bigint NOT NULL,
  order_id bigint NOT NULL,
  group_key varchar(200) NOT NULL,
  channel_amount decimal(18,2) NOT NULL,
  fee_rate decimal(18,6) NULL,
  pay_fee decimal(18,2) NULL,
  sync_status varchar(20) NOT NULL,
  last_error varchar(500) NULL,
  UNIQUE KEY uk_group_order (pay_group_id,order_id),
  KEY idx_pay_item_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS shop_order_pay_attempt (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(20) NOT NULL DEFAULT '-1',
  delete_flag varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_user varchar(64) NULL,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  update_user varchar(64) NULL,
  pay_group_id bigint NOT NULL,
  out_trade_no varchar(64) NOT NULL,
  status varchar(20) NOT NULL,
  pay_platform varchar(64) NOT NULL,
  pay_merchant_id bigint NULL,
  amount decimal(18,2) NOT NULL,
  request_hash varchar(64) NOT NULL,
  UNIQUE KEY uk_attempt_trade (out_trade_no),
  KEY idx_attempt_group (pay_group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS shop_order_pay_refund (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(20) NOT NULL DEFAULT '-1',
  delete_flag varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_user varchar(64) NULL,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  update_user varchar(64) NULL,
  pay_group_id bigint NOT NULL,
  order_id bigint NOT NULL,
  out_trade_no varchar(64) NOT NULL,
  refund_no varchar(64) NOT NULL,
  amount decimal(18,2) NOT NULL,
  status varchar(20) NOT NULL,
  UNIQUE KEY uk_group_refund_no (refund_no),
  KEY idx_group_refund_order (order_id,status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns
 WHERE table_schema=DATABASE() AND table_name='shop_order' AND column_name='pay_group_id'),
 'SELECT 1', 'ALTER TABLE shop_order ADD COLUMN pay_group_id bigint NULL, ADD INDEX idx_order_pay_group (pay_group_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
