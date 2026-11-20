-- Advertising/welfare. MySQL 8. Apply through migration ledger; never drop transaction tables.
CREATE TABLE IF NOT EXISTS advertise_platform (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  name varchar(64),
  is_show int,
  doc_status int,
  access_token text,
  UNIQUE KEY uk_platform_0 (tenant_id),
  KEY ix_platform_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_category (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  category_id bigint NOT NULL,
  name varchar(128),
  sort_code int,
  status varchar(32),
  UNIQUE KEY uk_category_0 (tenant_id,category_id),
  KEY ix_category_page (tenant_id,create_time,id),
  KEY ix_category_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_type (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  type_id bigint NOT NULL,
  name varchar(128),
  code varchar(64) NOT NULL,
  interval_time int,
  day_count int,
  sort_code int,
  status varchar(32),
  UNIQUE KEY uk_type_0 (tenant_id,type_id),
  UNIQUE KEY uk_type_1 (tenant_id,code),
  KEY ix_type_page (tenant_id,create_time,id),
  KEY ix_type_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_device (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  name varchar(64),
  terminal_code varchar(64) NOT NULL,
  status varchar(32),
  sort_code int,
  UNIQUE KEY uk_device_0 (tenant_id,terminal_code),
  KEY ix_device_page (tenant_id,create_time,id),
  KEY ix_device_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_position (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  position_id bigint NOT NULL,
  name varchar(128),
  type_ref_id bigint,
  position_type bigint,
  app_id varchar(128),
  ad_id varchar(128),
  wx_app_id varchar(64),
  description varchar(512),
  is_show int,
  UNIQUE KEY uk_position_0 (tenant_id,position_id),
  KEY ix_position_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_item (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  name varchar(128),
  device_code varchar(64),
  position_ref_id bigint,
  type_ref_id bigint,
  category_ref_id bigint,
  adv_category int,
  factory_adv_id varchar(128),
  secret_key text,
  wxapp_id varchar(64),
  sdk_app_id varchar(128),
  veiw_limit int,
  interval_count int,
  random_limit int,
  priority int,
  sort_code int,
  reward_type int,
  reward_points int,
  coupon_ref_id bigint,
  status varchar(32),
  is_show int,
  config_version int,
  KEY ix_item_page (tenant_id,create_time,id),
  KEY ix_item_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_setting (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  UNIQUE KEY uk_setting_0 (tenant_id),
  KEY ix_setting_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_open_home (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  is_open int,
  config_version int,
  status varchar(32),
  UNIQUE KEY uk_open_home_0 (tenant_id),
  KEY ix_open_home_page (tenant_id,create_time,id),
  KEY ix_open_home_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_task_setting (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  UNIQUE KEY uk_task_setting_0 (tenant_id),
  KEY ix_task_setting_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_task_item (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  setting_id bigint,
  task_code varchar(64) NOT NULL,
  group_code varchar(16),
  event_code varchar(64),
  target_count int,
  cycle_type varchar(16),
  config_version int,
  is_open int,
  status varchar(32),
  UNIQUE KEY uk_task_item_0 (tenant_id,task_code),
  KEY ix_task_item_page (tenant_id,create_time,id),
  KEY ix_task_item_status (tenant_id,status,update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_placement (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  scene_code varchar(64) NOT NULL,
  device_code varchar(64) NOT NULL,
  position_ref_id bigint,
  type_ref_id bigint,
  enabled int,
  max_views_per_visit int,
  UNIQUE KEY uk_placement_0 (tenant_id,scene_code,device_code),
  KEY ix_placement_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_random_jump (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  scope_key varchar(80) NOT NULL,
  UNIQUE KEY uk_random_jump_0 (tenant_id,scope_key),
  KEY ix_random_jump_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS advertise_auto_issue (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  enabled int,
  UNIQUE KEY uk_auto_issue_0 (tenant_id),
  KEY ix_auto_issue_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
