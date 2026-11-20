-- ============================================================
-- 电子面单配置按供应商隔离：增加 supplier_id
-- 日期：2026-08-08
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260808_delivery_label_setting_supplier_id_mysql.sql
-- ============================================================
SET NAMES utf8mb4;

ALTER TABLE `delivery_label_setting`
  ADD COLUMN `supplier_id` varchar(20) NULL COMMENT '供应商ID，空=平台配置' AFTER `tenant_id`;

CREATE INDEX `idx_dls_supplier_status` ON `delivery_label_setting` (`supplier_id`, `status`);
