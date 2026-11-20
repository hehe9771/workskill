-- 拓客+实物套餐 redesign：可补流水、转赠分享码
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 拓客购后可补流水（幂等）
CREATE TABLE IF NOT EXISTS finance_acquisition_replenish_log (
  id varchar(20) NOT NULL PRIMARY KEY,
  source_order_id varchar(20) NOT NULL,
  user_id varchar(20) NOT NULL,
  target_type varchar(20) NOT NULL COMMENT 'STATION|WAREHOUSE',
  target_id varchar(20) NOT NULL DEFAULT '0',
  product_id varchar(20) NOT NULL,
  qty int NOT NULL DEFAULT 0,
  status varchar(20) NOT NULL COMMENT 'SUCCESS|SKIPPED|FAIL',
  fail_reason varchar(500) DEFAULT NULL,
  delete_flag varchar(20) DEFAULT 'NOT_DELETE',
  create_time datetime DEFAULT NULL,
  create_user varchar(20) DEFAULT NULL,
  update_time datetime DEFAULT NULL,
  update_user varchar(20) DEFAULT NULL,
  UNIQUE KEY uk_acq_replenish (source_order_id, target_type, target_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拓客购后可补流水';

CREATE TABLE IF NOT EXISTS shop_physical_coupon_transfer_share (
  id varchar(20) NOT NULL PRIMARY KEY,
  share_code varchar(64) NOT NULL,
  from_user_id varchar(20) NOT NULL,
  template_id varchar(20) NOT NULL,
  quantity int NOT NULL,
  issuer_user_id varchar(20) DEFAULT NULL,
  status varchar(20) NOT NULL COMMENT 'ENABLE|USED|CANCELLED|EXPIRED',
  expire_time datetime DEFAULT NULL,
  accepted_user_id varchar(20) DEFAULT NULL,
  transfer_log_id varchar(20) DEFAULT NULL,
  delete_flag varchar(20) DEFAULT 'NOT_DELETE',
  create_time datetime DEFAULT NULL,
  create_user varchar(20) DEFAULT NULL,
  update_time datetime DEFAULT NULL,
  update_user varchar(20) DEFAULT NULL,
  UNIQUE KEY uk_pc_share_code (share_code),
  KEY idx_pc_share_from (from_user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实物券转赠分享码';

-- 历史拓客待填地址：释放名额（按环境调整；示例）
-- UPDATE member_acquisition_claim SET status='CANCELLED', commission_status='CANCELLED'
--   WHERE status='WAIT_ADDRESS';
