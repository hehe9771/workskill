-- 配送站 / 服务中心：无货时仍允许下单的数量。0 表示必须有足够实物库存。
ALTER TABLE `logistics_product_threshold`
  ADD COLUMN `station_order_allowance` int NOT NULL DEFAULT 0 COMMENT '配送站无货仍可下单数量' AFTER `alert_threshold`,
  ADD COLUMN `service_center_order_allowance` int NOT NULL DEFAULT 0 COMMENT '服务中心无货仍可下单数量' AFTER `station_order_allowance`;
