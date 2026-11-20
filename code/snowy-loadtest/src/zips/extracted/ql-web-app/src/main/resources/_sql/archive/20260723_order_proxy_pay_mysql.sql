-- ============================================================
-- 订单代付：proxy_payer_id + proxy_pay_token
-- 日期：2026-07-23（Batch F Task 1，2026-07-22 会议）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `shop_order`
  ADD COLUMN `proxy_payer_id` varchar(20) NULL COMMENT '代付人用户ID' AFTER `user_name`,
  ADD COLUMN `proxy_pay_token` varchar(64) NULL COMMENT '代付分享token' AFTER `proxy_payer_id`;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_proxy_pay_token');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD UNIQUE INDEX `idx_shop_order_proxy_pay_token` (`proxy_pay_token`)',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
