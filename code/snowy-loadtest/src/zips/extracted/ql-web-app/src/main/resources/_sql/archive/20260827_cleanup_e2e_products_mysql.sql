-- ============================================================
-- 清理生产 E2E 冒烟残留商品与分类（名称前缀 E2E水体验）
-- 日期：2026-08-27
-- 先 SELECT 核对行数，再执行 UPDATE。不要在未确认前对生产执行。
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260827_cleanup_e2e_products_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

-- SELECT `ID`,`PRODUCT_NAME`,`STATUS`,`DELETE_FLAG`
-- FROM `shop_product`
-- WHERE `DELETE_FLAG` = 'NOT_DELETE' AND `PRODUCT_NAME` LIKE 'E2E水体验%';

UPDATE `shop_product`
SET `DELETE_FLAG` = 'DELETED',
    `STATUS` = 'OFF',
    `UPDATE_TIME` = NOW()
WHERE `DELETE_FLAG` = 'NOT_DELETE'
  AND `PRODUCT_NAME` LIKE 'E2E水体验%';

-- SELECT `ID`,`CATEGORY_NAME`,`STATUS`,`DELETE_FLAG`
-- FROM `shop_product_category`
-- WHERE `DELETE_FLAG` = 'NOT_DELETE' AND `CATEGORY_NAME` LIKE 'E2E水体验%';

UPDATE `shop_product_category`
SET `DELETE_FLAG` = 'DELETED',
    `STATUS` = 'DISABLE',
    `UPDATE_TIME` = NOW()
WHERE `DELETE_FLAG` = 'NOT_DELETE'
  AND `CATEGORY_NAME` LIKE 'E2E水体验%';
