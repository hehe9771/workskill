ALTER TABLE `finance_user_cash`
  ADD COLUMN `debit_amount` decimal(12,2) NULL COMMENT '实际扣款' AFTER `actual_money`;

UPDATE `finance_user_cash` SET `debit_amount` = `money` WHERE `debit_amount` IS NULL;
