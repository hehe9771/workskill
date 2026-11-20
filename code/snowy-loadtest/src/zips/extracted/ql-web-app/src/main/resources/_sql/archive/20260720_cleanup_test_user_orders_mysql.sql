-- 清理测试用户订单及首购相关数据（不改余额/积分）
-- user: 2079117721170173954

SET @uid = '2079117721170173954';

DELETE p FROM shop_order_product p INNER JOIN shop_order o ON o.id = p.order_id WHERE o.user_id = @uid;
DELETE a FROM shop_order_address a INNER JOIN shop_order o ON o.id = a.order_id WHERE o.user_id = @uid;
DELETE d FROM shop_order_delivery d INNER JOIN shop_order o ON o.id = d.order_id WHERE o.user_id = @uid;
DELETE l FROM shop_order_log l INNER JOIN shop_order o ON o.id = l.order_id WHERE o.user_id = @uid;
DELETE FROM shop_order_refund WHERE user_id = @uid;
DELETE ad FROM shop_order_alloc_detail ad INNER JOIN shop_order o ON o.id = ad.order_id WHERE o.user_id = @uid;
DELETE FROM delivery_local_order WHERE user_id = @uid;
DELETE FROM shop_user_product_first WHERE user_id = @uid;
DELETE FROM member_first_order_sign WHERE user_id = @uid;
DELETE FROM shop_order WHERE user_id = @uid;
