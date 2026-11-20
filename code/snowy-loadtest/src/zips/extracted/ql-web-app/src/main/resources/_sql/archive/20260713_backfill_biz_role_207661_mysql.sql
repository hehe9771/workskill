-- 回填：买家-盟主链服务商业务单 2076610849108140033
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @role_id = '2076610849108140033';
SET @order_no = CONCAT('BIZ', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), '1001');
SET @parent_role_id = '2088000300000000003';
SET @parent_user_id = '2088000000000000003';

UPDATE `biz_role` SET `order_no` = @order_no WHERE `id` = @role_id AND (`order_no` IS NULL OR `order_no` = '');
UPDATE `biz_deposit_bet` SET `order_no` = @order_no WHERE `role_id` = @role_id AND (`order_no` IS NULL OR `order_no` = '');

INSERT INTO `biz_role_payment` (`id`, `tenant_id`, `role_id`, `pay_method`, `pay_amount`, `delete_flag`, `create_time`, `create_user`)
SELECT '2076610900000000001', '-1', @role_id,
       IFNULL((SELECT NULLIF(payment_method,'') FROM biz_role WHERE id=@role_id), 'other'),
       (SELECT received_amount FROM biz_role WHERE id=@role_id),
       'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `biz_role_payment` WHERE `role_id` = @role_id AND `delete_flag` = 'NOT_DELETE');

-- 删除误分：investment 6% 错误回落到服务商（1788）
DELETE FROM `biz_earning_record`
WHERE `source_order_no` = CONCAT('BIZ-ALLOC-', @role_id)
  AND `earn_type` = 'biz_order'
  AND `earn_amount` = 1788.0000
  AND `role_id` = @parent_role_id;

UPDATE `biz_earning_record`
SET `status` = 'settled',
    `source_order_no` = @order_no
WHERE `source_order_no` = CONCAT('BIZ-ALLOC-', @role_id)
  AND `earn_type` = 'biz_order'
  AND `role_id` = @parent_role_id
  AND `earn_amount` = 7000.0000;

-- 确保上级服务商有角色账户
INSERT INTO `finance_role_account` (
  `id`, `tenant_id`, `user_id`, `role_id`, `beneficiary_code`, `role_category`,
  `balance`, `frozen_balance`, `total_earned`, `status`, `delete_flag`, `create_time`, `create_user`
)
SELECT '2076610900000000010', '-1', @parent_user_id, @parent_role_id, 'providerB', 'provider',
       0.00, 0.00, 0.00, 'NORMAL', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `finance_role_account` WHERE `role_id` = @parent_role_id);

-- 入账 7000（仅一次）
UPDATE `finance_role_account` a
JOIN `biz_earning_record` e
  ON e.role_id = a.role_id AND e.source_order_no = @order_no AND e.earn_amount = 7000.0000
SET a.balance = a.balance + 7000.00,
    a.total_earned = a.total_earned + 7000.00,
    a.last_trade_time = NOW(),
    a.update_time = NOW()
WHERE a.role_id = @parent_role_id
  AND NOT EXISTS (
      SELECT 1 FROM `finance_role_flow` f
      WHERE f.role_id = @parent_role_id AND f.scene = 'BIZ_ALLOC' AND f.biz_type = 'BIZ_EARNING' AND f.biz_id = e.id
  );

INSERT INTO `finance_role_flow` (
    `id`, `tenant_id`, `account_id`, `user_id`, `role_id`, `amount`,
    `before_balance`, `after_balance`, `scene`, `biz_type`, `biz_id`, `remark`,
    `delete_flag`, `create_time`, `create_user`
)
SELECT
    '2076610900000000002', '-1', a.id, a.user_id, a.role_id, 7000.00,
    a.balance - 7000.00, a.balance, 'BIZ_ALLOC', 'BIZ_EARNING', e.id,
    CONCAT('招商分配入账 ', @order_no), 'NOT_DELETE', NOW(), '1543837863788879871'
FROM `finance_role_account` a
JOIN `biz_earning_record` e ON e.role_id = a.role_id AND e.source_order_no = @order_no AND e.earn_amount = 7000.0000
WHERE a.role_id = @parent_role_id
  AND NOT EXISTS (
      SELECT 1 FROM `finance_role_flow` f
      WHERE f.role_id = @parent_role_id AND f.scene = 'BIZ_ALLOC' AND f.biz_type = 'BIZ_EARNING' AND f.biz_id = e.id
  );

SELECT id, order_no, received_amount, status FROM biz_role WHERE id=@role_id;
SELECT id, pay_method, pay_amount FROM biz_role_payment WHERE role_id=@role_id;
SELECT id, source_order_no, role_id, earn_amount, status FROM biz_earning_record WHERE source_order_no=@order_no OR source_order_no=CONCAT('BIZ-ALLOC-',@role_id);
SELECT role_id, balance, total_earned FROM finance_role_account WHERE role_id=@parent_role_id;
SELECT id, scene, amount, after_balance, remark FROM finance_role_flow WHERE role_id=@parent_role_id;
