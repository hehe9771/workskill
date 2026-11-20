-- 万桶方案按体验单 / 复购分开报价和计桶。空值视为全部订单。
ALTER TABLE biz_ladder_plan
  ADD COLUMN order_scene varchar(16) NULL COMMENT '订单场景 ALL/FIRST/REPURCHASE';
