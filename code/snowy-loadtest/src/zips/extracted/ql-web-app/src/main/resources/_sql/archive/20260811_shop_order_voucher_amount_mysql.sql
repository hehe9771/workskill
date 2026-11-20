SET NAMES utf8mb4;

ALTER TABLE `shop_order`
  ADD COLUMN `voucher_amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '抵扣券实扣金额' AFTER `coupon_amount`,
  ADD COLUMN `voucher_refunded` char(1) NOT NULL DEFAULT 'N' COMMENT '抵扣券是否已回补 Y/N' AFTER `voucher_amount`;
