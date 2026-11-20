-- 20261105 修复：冲正未回减 finance_role_account.total_earned（角色「总收入」虚高）
--
-- 背景：
--   入账 creditBalance 会同时累加 balance 与 total_earned；
--   但退款冲正（ORDER_ALLOC_REVERSAL）原走 debitBalance，只扣 balance 不减 total_earned，
--   导致 H5 角色首页「总收入」高于「可提现」（例如省代理曾高 3.97 = 两笔 REVERSED 3.18 + 0.79）。
--   代码侧已新增冲正专用扣款（reversalDebitBalance / reversalDebitSubsidyGold）同步回减 total_earned，
--   本脚本回填存量脏数据：按角色汇总冲正流水（amount 为负记账），加回负数和即回减。
--
-- 执行前核对（预期受影响角色的 reversed_sum 与其「总收入-可提现」差值一致）：
-- SELECT f.role_id,
--        SUM(f.amount)      AS reversed_sum,
--        a.total_earned,
--        a.balance,
--        a.total_earned + IFNULL(SUM(f.amount), 0) AS total_earned_after_fix
-- FROM finance_role_flow f
-- JOIN finance_role_account a ON a.role_id = f.role_id
-- WHERE f.biz_type = 'ORDER_ALLOC_REVERSAL'
--   AND f.role_id IS NOT NULL
--   AND f.delete_flag = 'NOT_DELETE'
-- GROUP BY f.role_id, a.total_earned, a.balance;

UPDATE finance_role_account a
JOIN (
    SELECT role_id, SUM(amount) AS reversed_sum
    FROM finance_role_flow
    WHERE biz_type = 'ORDER_ALLOC_REVERSAL'
      AND role_id IS NOT NULL
      AND delete_flag = 'NOT_DELETE'
    GROUP BY role_id
) t ON t.role_id = a.role_id
SET a.total_earned = GREATEST(IFNULL(a.total_earned, 0) + t.reversed_sum, 0),
    a.update_time   = NOW()
WHERE t.reversed_sum < 0
  AND a.delete_flag = 'NOT_DELETE';
