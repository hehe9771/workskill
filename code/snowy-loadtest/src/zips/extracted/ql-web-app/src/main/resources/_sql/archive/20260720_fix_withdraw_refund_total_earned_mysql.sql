-- 提现拒绝/打款失败曾用 credit() 入账，导致 total_earned 虚增。
-- 按流水扣回已计入总收入的退回金额（仅修账，不改流水）。
UPDATE finance_role_account a
JOIN (
  SELECT role_id, SUM(amount) inflated
  FROM finance_role_flow
  WHERE biz_type IN ('WITHDRAW_REJECT', 'WITHDRAW_PAY_FAIL')
    AND amount > 0
  GROUP BY role_id
) x ON a.role_id = x.role_id
SET a.total_earned = GREATEST(IFNULL(a.total_earned, 0) - x.inflated, 0),
    a.update_time = NOW()
WHERE IFNULL(x.inflated, 0) > 0;
