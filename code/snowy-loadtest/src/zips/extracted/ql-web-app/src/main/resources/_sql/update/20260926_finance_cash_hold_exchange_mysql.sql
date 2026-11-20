ALTER TABLE `finance_user_cash`
  ADD COLUMN `fee_mode` varchar(16) NULL COMMENT 'INCLUDED/EXTRA' AFTER `debit_amount`,
  ADD COLUMN `fee_rate` decimal(8,4) NULL COMMENT '落单费率百分数' AFTER `fee_mode`,
  ADD COLUMN `fund_hold` varchar(16) NOT NULL DEFAULT 'DEBITED' COMMENT 'DEBITED直扣/FROZEN冻结' AFTER `fee_rate`,
  ADD COLUMN `client_request_id` varchar(64) NULL COMMENT '客户端幂等键' AFTER `fund_hold`,
  ADD UNIQUE INDEX `uk_finance_user_cash_user_request` (`user_id`, `client_request_id`);

ALTER TABLE `member_user_ext`
  ADD COLUMN `balance_frozen` decimal(12,2) NOT NULL DEFAULT 0 COMMENT '余额在途冻结' AFTER `balance`,
  ADD COLUMN `refund_credit_frozen` decimal(12,2) NOT NULL DEFAULT 0 COMMENT '退款金在途冻结' AFTER `refund_credit`;

ALTER TABLE `member_balance_transfer`
  ADD COLUMN `exchange_rate` decimal(20,8) NULL COMMENT '退款金兑换汇率' AFTER `service_fee`,
  ADD COLUMN `exchange_scale` int NULL COMMENT '退款金兑换精度' AFTER `exchange_rate`;
