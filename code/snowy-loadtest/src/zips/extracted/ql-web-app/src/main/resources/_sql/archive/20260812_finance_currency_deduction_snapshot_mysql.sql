-- 货币兑换扣减数量快照：退款/取消必须按原实扣数量回补，不读取当前汇率
SET NAMES utf8mb4;

ALTER TABLE `shop_order`
  ADD COLUMN `voucher_qty` decimal(24,8) NULL DEFAULT NULL COMMENT '抵扣券实扣数量快照' AFTER `voucher_amount`,
  ADD COLUMN `currency_code` varchar(64) NULL DEFAULT NULL COMMENT '货币抵扣编码快照' AFTER `voucher_refunded`,
  ADD COLUMN `currency_qty` decimal(24,8) NULL DEFAULT NULL COMMENT '货币实扣数量快照' AFTER `currency_code`,
  ADD COLUMN `currency_amount` decimal(18,2) NULL DEFAULT NULL COMMENT '货币抵扣人民币金额快照' AFTER `currency_qty`,
  ADD COLUMN `currency_refunded` char(1) NOT NULL DEFAULT 'N' COMMENT '货币抵扣是否已回补 Y/N' AFTER `currency_amount`;

-- 本功能上线前抵扣券固定按 1:1 使用；为存量未退款订单补齐可回补数量。
UPDATE `shop_order`
SET `voucher_qty` = `voucher_amount`
WHERE `voucher_qty` IS NULL
  AND `voucher_amount` > 0;

ALTER TABLE `pay_order`
  ADD COLUMN `BALANCE_QTY` decimal(24,8) NULL DEFAULT NULL COMMENT '余额支付实际扣减数量' AFTER `PAY_AMOUNT`;

-- 新汇率功能上线前余额为 1:1，存量余额支付可直接以订单金额补齐数量。
UPDATE `pay_order`
SET `BALANCE_QTY` = CAST(`ORDER_AMOUNT` AS DECIMAL(24,8))
WHERE `BALANCE_QTY` IS NULL
  AND UPPER(`PAY_PLATFORM`) = 'BALANCE'
  AND `ORDER_AMOUNT` REGEXP '^[0-9]+(\\.[0-9]+)?$';
