-- 支付成功业务流状态（分佣/权益/红包异步 Outbox）
-- 10待处理 / 15处理中 / 20已完成
SET NAMES utf8mb4;

ALTER TABLE `shop_order`
  ADD COLUMN `pay_biz_status` varchar(10) DEFAULT NULL COMMENT '支付后业务流 10待处理/15处理中/20已完成' AFTER `pay_status`;

CREATE INDEX `idx_shop_order_pay_biz` ON `shop_order` (`pay_status`, `pay_biz_status`, `pay_time`);
