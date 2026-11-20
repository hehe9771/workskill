-- Advertising yuanbao ledger and sign-in. MySQL 8. Apply through migration ledger; never drop transaction tables.
CREATE TABLE IF NOT EXISTS advertise_yuanbao_account (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  available decimal(18,0) NOT NULL DEFAULT 0,
  UNIQUE KEY uk_yuanbao_account_0 (tenant_id,user_id),
  KEY ix_yuanbao_account_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_yuanbao_log (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  scene varchar(32) NOT NULL,
  amount decimal(18,0) NOT NULL,
  balance_after decimal(18,0) NOT NULL,
  biz_no varchar(128) NOT NULL,
  remark varchar(255),
  UNIQUE KEY uk_yuanbao_log_0 (biz_no),
  KEY ix_yuanbao_log_page (tenant_id,create_time,id),
  KEY ix_yuanbao_log_user (tenant_id,user_id,create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_sign_log (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  biz_date date NOT NULL,
  amount decimal(18,0) NOT NULL,
  streak_days int NOT NULL DEFAULT 1,
  biz_no varchar(128) NOT NULL,
  UNIQUE KEY uk_sign_log_0 (tenant_id,user_id,biz_date),
  UNIQUE KEY uk_sign_log_1 (biz_no),
  KEY ix_sign_log_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
