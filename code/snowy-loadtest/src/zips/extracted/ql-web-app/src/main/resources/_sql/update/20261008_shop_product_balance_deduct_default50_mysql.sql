-- 余额最大抵扣：0 表示不限制。已上架商品补成 50%。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `shop_product`
    MODIFY COLUMN `max_balance_deduct_ratio` int NULL COMMENT '余额最大抵扣比例%(0-100)，0或空表示不限制，默认50';

UPDATE `shop_product`
SET `max_balance_deduct_ratio` = 50
WHERE `delete_flag` = 'NOT_DELETE'
  AND `status` = 'ON'
  AND (`max_balance_deduct_ratio` IS NULL OR `max_balance_deduct_ratio` <> 50);
