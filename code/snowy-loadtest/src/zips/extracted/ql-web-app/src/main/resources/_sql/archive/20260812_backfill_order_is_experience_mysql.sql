-- 回填近 90 天首单体验商品订单的 is_experience / stock_scene。
-- 管理端「首单」Tab 依赖 is_experience；近期下单未写入该字段导致角标为 0。

DROP TEMPORARY TABLE IF EXISTS tmp_ql_first_order_ids;
CREATE TEMPORARY TABLE tmp_ql_first_order_ids (
    order_id VARCHAR(64) NOT NULL PRIMARY KEY
);

INSERT IGNORE INTO tmp_ql_first_order_ids (order_id)
SELECT o.id
FROM shop_order o
JOIN shop_order_product p
  ON CONVERT(p.order_id USING utf8mb4) = CONVERT(o.id USING utf8mb4)
 AND p.delete_flag = 'NOT_DELETE'
JOIN shop_product pr
  ON CONVERT(pr.id USING utf8mb4) = CONVERT(p.product_id USING utf8mb4)
WHERE o.delete_flag = 'NOT_DELETE'
  AND o.create_time >= DATE_SUB(CURDATE(), INTERVAL 90 DAY)
  AND IFNULL(o.is_experience, 'N') <> 'Y'
  AND CONVERT(IFNULL(pr.participate_commission, 'N') USING utf8mb4) = 'Y'
  AND CONVERT(IFNULL(pr.first_experience_enabled, 'N') USING utf8mb4) = 'Y';

UPDATE shop_order o
JOIN tmp_ql_first_order_ids x ON CONVERT(x.order_id USING utf8mb4) = CONVERT(o.id USING utf8mb4)
SET o.is_experience = 'Y';

UPDATE shop_order_product p
JOIN shop_order o
  ON CONVERT(o.id USING utf8mb4) = CONVERT(p.order_id USING utf8mb4)
 AND o.delete_flag = 'NOT_DELETE'
SET p.stock_scene = 'FIRST'
WHERE p.delete_flag = 'NOT_DELETE'
  AND o.create_time >= DATE_SUB(CURDATE(), INTERVAL 90 DAY)
  AND CONVERT(IFNULL(o.is_experience, 'N') USING utf8mb4) = 'Y'
  AND (p.stock_scene IS NULL OR p.stock_scene = '');

DROP TEMPORARY TABLE IF EXISTS tmp_ql_first_order_ids;
