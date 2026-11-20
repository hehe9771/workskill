-- 历史补录：已 SETTLED 但缺少 ORDER_ALLOC 角色流水的分佣明细
-- 说明：不要盲目改余额；请用下列候选清单核对后，在「入账管理」对 FAILED 点重试，
-- 或对缺流水的 SETTLED 调用确认入账/补录接口（应用侧 settleDetail 幂等）。
-- 本脚本仅提供排查 SELECT，不自动入账。

-- 1) SETTLED 且无对应角色流水
SELECT d.id, d.order_no, d.beneficiary_user_id, d.role_code, d.alloc_amount, d.settle_status, d.remark
FROM shop_order_alloc_detail d
WHERE d.settle_status = 'SETTLED'
  AND IFNULL(d.alloc_amount, 0) > 0
  AND NOT EXISTS (
      SELECT 1 FROM finance_role_flow f
      WHERE f.biz_type = 'ORDER_ALLOC' AND f.biz_id = d.id AND f.delete_flag = 'NOT_DELETE'
  );

-- 2) 入账失败（未匹配角色等），角色补齐后可在后台重试
SELECT d.id, d.order_no, d.beneficiary_user_id, d.role_code, d.alloc_amount, d.fail_reason, d.retry_count
FROM shop_order_alloc_detail d
WHERE d.settle_status = 'FAILED';
