-- 方案A：未确认收货订单的已结算分佣明细回退为待结算
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 订单未确认收货(order_status<>40) 且分配明细为 SETTLED → PENDING（排除已确认收货）
UPDATE `shop_order_alloc_detail` d
INNER JOIN `shop_order` o ON o.id = d.order_id AND (o.delete_flag = 'NOT_DELETE' OR o.delete_flag IS NULL)
SET d.settle_status = 'PENDING',
    d.remark = CASE
        WHEN d.remark IS NULL OR d.remark = '' THEN '待收货结算'
        WHEN d.remark LIKE '%条件未达成-待发放%' THEN d.remark
        WHEN d.remark LIKE '%条件未达成-已发放部分%' THEN '待收货结算-条件预发'
        ELSE '待收货结算'
    END
WHERE d.settle_status = 'SETTLED'
  AND IFNULL(o.order_status, '') <> '40';
