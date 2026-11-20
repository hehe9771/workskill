-- 购买人群支持多角色码（招商受益角色 beneficiaryCode 逗号分隔）
ALTER TABLE `shop_product`
  MODIFY COLUMN `purchase_eligibility` varchar(512) DEFAULT 'ALL'
  COMMENT 'ALL | SERVICE_ALLIANCE_ONLY(兼容) | beneficiaryCode逗号分隔';
