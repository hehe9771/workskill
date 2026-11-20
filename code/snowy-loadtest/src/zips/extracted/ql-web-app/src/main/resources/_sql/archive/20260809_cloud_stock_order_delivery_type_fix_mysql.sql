-- 仅 CLOUD_STOCK 商品误落快递单：纠偏为云仓配送（待发货/生产中）
UPDATE shop_order o
SET o.delivery_type = '60'
WHERE o.delete_flag = 'NOT_DELETE'
  AND o.delivery_type = '10'
  AND o.order_status IN ('20', '25', '26')
  AND EXISTS (
    SELECT 1
    FROM shop_order_product p
    JOIN shop_product sp ON sp.id COLLATE utf8mb4_general_ci = p.product_id COLLATE utf8mb4_general_ci
    WHERE p.order_id COLLATE utf8mb4_general_ci = o.id COLLATE utf8mb4_general_ci
      AND sp.delivery_mode = 'CLOUD_STOCK'
  )
  AND NOT EXISTS (
    SELECT 1
    FROM shop_order_product p2
    JOIN shop_product sp2 ON sp2.id COLLATE utf8mb4_general_ci = p2.product_id COLLATE utf8mb4_general_ci
    WHERE p2.order_id COLLATE utf8mb4_general_ci = o.id COLLATE utf8mb4_general_ci
      AND (
        sp2.delivery_mode IS NULL
        OR sp2.delivery_mode = ''
        OR sp2.delivery_mode <> 'CLOUD_STOCK'
      )
  );
