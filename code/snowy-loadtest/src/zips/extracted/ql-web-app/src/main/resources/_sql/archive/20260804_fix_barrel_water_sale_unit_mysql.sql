-- 青蓝山泉桶装水18.9L：销售单位应为「桶」（历史列默认/回填写成了「件」）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `shop_product_sku`
SET `sale_unit` = '桶'
WHERE CAST(`product_id` AS CHAR) = '2065840100000000001'
  AND (`delete_flag` IS NULL OR `delete_flag` <> 'DELETED')
  AND IFNULL(NULLIF(TRIM(`sale_unit`), ''), '件') = '件';
