-- 商品编辑会软删旧 SKU 并生成新 ID；购物车/历史脚本若仍引用旧 sku_id 会导致 /shop/sku/detail 查不到
-- 将购物车 sku_id 同步为商品当前 default_sku_id（仅修复指向已删 SKU 的记录）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `member_user_cart` c
INNER JOIN `shop_product` p
    ON p.`id` COLLATE utf8mb4_general_ci = c.`product_id` COLLATE utf8mb4_general_ci
    AND p.`delete_flag` = 'NOT_DELETE'
SET c.`sku_id` = p.`default_sku_id`,
    c.`update_time` = NOW()
WHERE c.`delete_flag` = 'NOT_DELETE'
  AND p.`default_sku_id` IS NOT NULL
  AND p.`default_sku_id` != ''
  AND NOT EXISTS (
      SELECT 1 FROM `shop_product_sku` s
      WHERE s.`id` COLLATE utf8mb4_general_ci = c.`sku_id` COLLATE utf8mb4_general_ci
        AND s.`delete_flag` = 'NOT_DELETE'
  );
