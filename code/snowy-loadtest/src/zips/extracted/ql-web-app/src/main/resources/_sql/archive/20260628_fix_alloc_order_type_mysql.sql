-- 清理未开启首单体验商品上残留的首单/复购分佣规则（仅应保留 ANY）
-- 修复订单 34/35 类问题：玻尿酸面膜等非体验品同时存在 ANY + REPURCHASE 导致双套分佣
USE ql-cloud-ent;
SET NAMES utf8mb4;

UPDATE shop_product_alloc_rule r
JOIN shop_product p ON p.id = r.product_id COLLATE utf8mb4_general_ci
SET r.delete_flag = 'DELETED', r.update_time = NOW()
WHERE r.delete_flag = 'NOT_DELETE'
  AND IFNULL(p.first_experience_enabled, 'N') = 'N'
  AND r.order_type IN ('FIRST', 'REPURCHASE');

-- 订单 35：删除重复分佣行（保留较高金额的首单体验档，删除 ANY 低档重复）
DELETE d1 FROM shop_order_alloc_detail d1
JOIN shop_order_alloc_detail d2
  ON d1.order_id = d2.order_id
 AND d1.product_id = d2.product_id
 AND d1.role_code = d2.role_code
 AND d1.beneficiary_user_id = d2.beneficiary_user_id
 AND d1.id <> d2.id
 AND d1.delete_flag = 'NOT_DELETE'
 AND d2.delete_flag = 'NOT_DELETE'
WHERE d1.order_id = '35'
  AND d1.alloc_amount < d2.alloc_amount;

-- 订单 34：首单误用复购规则，删除后由 B 端「标记已支付」重跑或手工补录
-- 若需自动按 FIRST 规则重算，请部署新代码后对未发货订单取消重下；以下为仅删除错误明细
DELETE FROM shop_order_alloc_detail
WHERE order_id = '34' AND delete_flag = 'NOT_DELETE'
  AND role_code IN ('DELIVERY_STATION', 'WAREHOUSE')
  AND alloc_amount IN (5.00, 1.50);

SELECT 'STALE_RULES_REMAINING' AS section, COUNT(*) AS cnt
FROM shop_product_alloc_rule r
JOIN shop_product p ON p.id = r.product_id COLLATE utf8mb4_general_ci
WHERE r.delete_flag = 'NOT_DELETE'
  AND IFNULL(p.first_experience_enabled, 'N') = 'N'
  AND r.order_type IN ('FIRST', 'REPURCHASE');

SELECT order_id, role_code, alloc_amount
FROM shop_order_alloc_detail
WHERE order_id IN ('34', '35') AND delete_flag = 'NOT_DELETE'
ORDER BY order_id, role_code;
