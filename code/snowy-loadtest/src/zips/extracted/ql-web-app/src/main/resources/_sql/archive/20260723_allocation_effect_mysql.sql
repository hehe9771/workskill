-- ============================================================
-- 分配规则：生效时段/继承/time_basis
-- 日期：2026-07-23（Batch D Task 1，2026-07-22 会议）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `biz_allocation_rule`
  ADD COLUMN `effect_type` varchar(20) NOT NULL DEFAULT 'PERMANENT' COMMENT 'PERMANENT/SCHEDULED',
  ADD COLUMN `effect_start` datetime NULL,
  ADD COLUMN `effect_end` datetime NULL,
  ADD COLUMN `successor_rule_id` varchar(20) NULL,
  ADD COLUMN `rule_group_key` varchar(64) NULL,
  ADD COLUMN `time_basis` varchar(20) NOT NULL DEFAULT 'ORDER_CREATE' COMMENT 'ORDER_CREATE/ORDER_COMPLETE';
