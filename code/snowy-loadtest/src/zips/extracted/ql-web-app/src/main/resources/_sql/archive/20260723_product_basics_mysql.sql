-- ============================================================
-- 商品基础：重量/体积/权益等级/结算价/供应商结算模式
-- 日期：2026-07-23（Batch A Task 1，2026-07-22 会议）
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- shop_product
ALTER TABLE shop_product
  ADD COLUMN weight decimal(18,4) NULL COMMENT '重量kg' AFTER cost_price,
  ADD COLUMN volume decimal(18,4) NULL COMMENT '体积m3' AFTER weight,
  ADD COLUMN min_benefit_level varchar(8) NULL COMMENT '最低权益等级V1-V5' AFTER volume,
  ADD COLUMN banned_pay_methods varchar(255) NULL COMMENT '禁止支付方式CSV' AFTER min_benefit_level,
  ADD COLUMN gift_promoter_quota int NULL COMMENT '赠送盟主名额覆盖' AFTER banned_pay_methods,
  ADD COLUMN gift_station_quota int NULL COMMENT '赠送配送站名额覆盖' AFTER gift_promoter_quota,
  ADD COLUMN proxy_pay_lottery varchar(1) NULL DEFAULT 'N' COMMENT '代付代抽Y/N预留' AFTER gift_station_quota;
-- 注释：cost_price 语义改为结算价
ALTER TABLE shop_product MODIFY COLUMN cost_price decimal(18,2) NULL COMMENT '结算价(供应商结算)';

-- shop_product_sku 同步 weight/volume/cost_price 注释（若表有对应列则加）
ALTER TABLE shop_product_sku
  ADD COLUMN weight decimal(18,4) NULL COMMENT '重量kg',
  ADD COLUMN volume decimal(18,4) NULL COMMENT '体积m3';
ALTER TABLE shop_product_sku MODIFY COLUMN cost_price decimal(18,2) NULL COMMENT '结算价';

-- 订单商品行快照
ALTER TABLE shop_order_product
  ADD COLUMN settle_price decimal(18,2) NULL COMMENT '下单结算价快照';

-- 会员权益等级
ALTER TABLE member_user_ext
  ADD COLUMN benefit_level varchar(8) NULL COMMENT '权益等级V1-V5';

-- 供应商结算模式
ALTER TABLE supplier
  ADD COLUMN settle_mode varchar(20) NOT NULL DEFAULT 'BY_RATE' COMMENT 'BY_RATE/BY_SETTLE_PRICE';
