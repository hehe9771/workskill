-- ============================================================
-- 招商万桶阶梯：桶指标字段 + 结算幂等日志
-- 日期：2026-07-23（Batch H Task 1，2026-07-22 会议）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE biz_ladder_plan
  ADD COLUMN metric_type varchar(20) NOT NULL DEFAULT 'AMOUNT',
  ADD COLUMN period_months int NULL,
  ADD COLUMN threshold_barrels decimal(18,2) NULL,
  ADD COLUMN below_price decimal(18,4) NULL,
  ADD COLUMN reached_price decimal(18,4) NULL,
  ADD COLUMN top_up_on_reach char(1) NULL;

ALTER TABLE biz_ladder_step
  ADD COLUMN unit_price decimal(18,4) NULL,
  ADD COLUMN settle_mode varchar(20) NULL;

CREATE TABLE biz_ladder_settle_log (
  id varchar(20) PRIMARY KEY,
  role_id varchar(20) NOT NULL,
  plan_id varchar(20) NOT NULL,
  period_key varchar(32) NOT NULL,
  barrels decimal(18,2) NOT NULL,
  amount decimal(18,2) NOT NULL,
  already_paid decimal(18,2) NOT NULL,
  delete_flag varchar(255),
  create_time datetime,
  create_user varchar(20),
  update_time datetime,
  update_user varchar(20),
  UNIQUE KEY uk_role_plan_period (role_id, plan_id, period_key)
);
