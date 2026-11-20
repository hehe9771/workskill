-- 拓客次数权益：由 PRODUCT/PAY_SUCCESS 权益绑定发放
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS member_acquisition_benefit (
 id varchar(20) NOT NULL, tenant_id varchar(20) DEFAULT '-1', user_id varchar(20) NOT NULL,
 benefit_item_id varchar(20) NOT NULL, source_order_id varchar(20) NOT NULL,
 total_qty int NOT NULL, locked_qty int NOT NULL DEFAULT 0, used_qty int NOT NULL DEFAULT 0,
 params_snapshot text, expire_time datetime DEFAULT NULL, status varchar(20) DEFAULT 'AVAILABLE', version int DEFAULT 0,
 delete_flag varchar(20) DEFAULT 'NOT_DELETE', create_time datetime, create_user varchar(20), update_time datetime, update_user varchar(20),
 PRIMARY KEY(id), UNIQUE KEY uk_acq_benefit_order_item(source_order_id,benefit_item_id), KEY idx_acq_benefit_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拓客次数权益批次';

CREATE TABLE IF NOT EXISTS member_acquisition_share (
 id varchar(20) NOT NULL, tenant_id varchar(20) DEFAULT '-1', share_code varchar(40) NOT NULL,
 sharer_user_id varchar(20) NOT NULL, benefit_id varchar(20) NOT NULL,
 max_claim_qty int NOT NULL, claimed_qty int DEFAULT 0, expire_time datetime DEFAULT NULL, status varchar(20) DEFAULT 'ENABLE',
 delete_flag varchar(20) DEFAULT 'NOT_DELETE', create_time datetime, create_user varchar(20), update_time datetime, update_user varchar(20),
 PRIMARY KEY(id), UNIQUE KEY uk_acq_share_code(share_code), KEY idx_acq_share_user(sharer_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拓客分享码';

CREATE TABLE IF NOT EXISTS member_acquisition_claim (
 id varchar(20) NOT NULL, tenant_id varchar(20) DEFAULT '-1', request_no varchar(64) NOT NULL,
 share_id varchar(20) NOT NULL, sharer_user_id varchar(20) NOT NULL, claimant_user_id varchar(20) NOT NULL,
 benefit_id varchar(20) NOT NULL, benefit_item_id varchar(20) NOT NULL, claim_order_id varchar(20) DEFAULT NULL,
 status varchar(24) DEFAULT 'WAIT_ADDRESS', address_deadline datetime NOT NULL, consumed_time datetime DEFAULT NULL,
 commission_status varchar(20) DEFAULT 'NONE', risk_status varchar(20) DEFAULT 'PASS',
 delete_flag varchar(20) DEFAULT 'NOT_DELETE', create_time datetime, create_user varchar(20), update_time datetime, update_user varchar(20),
 PRIMARY KEY(id), UNIQUE KEY uk_acq_claim_request(request_no),
 UNIQUE KEY uk_acq_claim_user_item(claimant_user_id,benefit_item_id), UNIQUE KEY uk_acq_claim_order(claim_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拓客领取记录';

CREATE TABLE IF NOT EXISTS finance_acquisition_commission (
 id varchar(20) NOT NULL, tenant_id varchar(20) DEFAULT '-1', claim_id varchar(20) NOT NULL,
 order_id varchar(20) NOT NULL, sharer_user_id varchar(20) NOT NULL, claimant_user_id varchar(20) NOT NULL,
 amount decimal(12,2) NOT NULL, status varchar(20) DEFAULT 'SETTLED', settled_time datetime DEFAULT NULL,
 reverse_time datetime DEFAULT NULL, remark varchar(500) DEFAULT NULL,
 delete_flag varchar(20) DEFAULT 'NOT_DELETE', create_time datetime, create_user varchar(20), update_time datetime, update_user varchar(20),
 PRIMARY KEY(id), UNIQUE KEY uk_acq_commission_claim(claim_id), KEY idx_acq_comm_user(sharer_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拓客专项佣金';
